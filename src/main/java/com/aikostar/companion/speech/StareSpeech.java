package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * The line for a player who has been holding their crosshair on the companion.
 *
 * <p>The most ambiguous occasion in the whole local system, and the only one where the companion
 * comments on something the player may not have done at all: a crosshair is not attention, it is
 * just where the mouse happens to point. Three gates in a row are what make it read as noticing
 * rather than as surveillance.
 *
 * <p><b>{@link Config#stareTicks} of unbroken aim</b>, inside {@link Config#stareRange}. The timer
 * resets the instant the aim leaves, so a mouse sweeping past the companion on the way to something
 * else never gets anywhere near four seconds. Without that, every turn of the camera would trip it.
 *
 * <p><b>{@link Config#stareChance} once the time is up</b>, held short of certainty. A companion
 * that always answers a stare is a companion that is always watching the player back; the odd
 * silent stare is what keeps the answer feeling like it was noticed rather than triggered. The
 * looking back is not on this roll — {@code StareBackGoal} meets the owner's eyes every time, and
 * only the line is a coin.
 *
 * <p><b>{@link Config#stareCooldownTicks} afterwards, won or lost.</b> The cooldown is armed by the
 * roll and not by the line, because otherwise a player who keeps staring hands the companion a fresh
 * coin every four seconds until one finally lands — the low chance would turn into a short delay.
 *
 * <p>Aim is a ray against the companion's box, not an angle to it: an angle wide enough to survive
 * the companion being partly behind a block is also wide enough to catch a player aiming at the
 * block just past its shoulder, and mistaking that for a stare is the failure the chance cannot
 * cover for. The same ray is then re-clipped against the world, so a companion the owner cannot
 * actually see is not being stared at either.
 *
 * <p>Nothing reaches {@link CompanionEventLog}: no event happened in the world, and "the player
 * looked at me" is not context the AI can use. Nothing here persists — a restart is allowed to hand
 * out one free comment.
 *
 * <p>Server thread only.
 */
public class StareSpeech {
    /** The pool the lines live in, under {@code data/companion/speech}. */
    private static final String POOL = "stared_at";

    /** A stamp while nothing has been said yet, so no cooldown applies. */
    private static final long NEVER_SPOKE = SpeechCooldown.NEVER;

    /**
     * How far the companion's box is grown for the aim test. Enough that a crosshair resting on its
     * silhouette still counts while the model sways, and small enough that the block behind it does
     * not.
     */
    private static final double AIM_TOLERANCE = 0.15D;

    private final CompanionEntity companion;

    /** Game time of the last roll, won or lost. Its own stamp, separate from the silence floor. */
    private long lastRoll = NEVER_SPOKE;

    /** Consecutive ticks the owner has been aiming at the companion, counted whatever else is true. */
    private int aimStreak;

    /** Consecutive ticks of aim that count towards a line, cleared by the gates below. */
    private int aimedTicks;

    /**
     * Whether to print what the aim test sees to the owner's action bar, off {@code /companion debug
     * stare}.
     *
     * <p>This occasion is the only one that cannot be inspected with a command, because reading the
     * answer means looking at the chat, which is exactly the thing that stops the stare being
     * measured. The action bar is the one surface that can be read while still aiming.
     */
    private boolean debug;

    /** Why the aim test last said no, for that readout. */
    private String aimNote = "no aim";

    public StareSpeech(CompanionEntity companion) {
        this.companion = companion;
    }

    /** Turns the action bar readout on or off. Returns the state it landed on. */
    public boolean toggleDebug() {
        this.debug = !this.debug;
        return this.debug;
    }

    /** Advances the stare timer and rolls when it fills up. Server side only. */
    public void tick() {
        // The aim is measured on every tick and not only on the ticks that could still produce a
        // line, because looking back is driven off the same streak: a companion that dropped the
        // player's gaze the moment the ninety-second speech cooldown started would be answering the
        // config file rather than the player. Two counters rather than one — the speech timer below
        // is cleared by gates that the gaze has no business obeying.
        boolean canSpeak = this.companion.getEventLog().canSpeak();
        boolean aiming = canSpeak && this.isOwnerAiming();
        this.aimStreak = aiming ? this.aimStreak + 1 : 0;

        // When the ninety seconds are up the player owes four fresh seconds, rather than firing on
        // the first tick because they never looked away.
        if (this.isOnCooldown()) {
            this.aimedTicks = 0;
            this.report("cooldown " + this.cooldownSecondsLeft() + "s, aim " + this.aimStreak);
            return;
        }

        if (!canSpeak) {
            this.aimedTicks = 0;
            this.report("owner not near / no owner");
            return;
        }

        if (!aiming) {
            this.aimedTicks = 0;
            this.report(this.aimNote);
            return;
        }

        if (++this.aimedTicks < Config.stareTicks) {
            this.report("aim " + this.aimedTicks + "/" + Config.stareTicks);
            return;
        }

        // The coin is held back rather than spent while another line is still landing. Rolling here
        // would burn the one chance this stare gets on a line the silence floor was going to throw
        // away, and then charge ninety seconds of quiet for it.
        if (this.companion.getEventLog().isSilenced()) {
            this.report("held: something else just spoke");
            return;
        }

        this.aimedTicks = 0;
        this.lastRoll = this.companion.level().getGameTime();

        RandomSource random = this.companion.level().getRandom();
        boolean won = random.nextFloat() < Config.stareChance;
        if (won) {
            LocalSpeech.speak(this.companion, POOL);
        }
        this.report(won ? "roll: spoke" : "roll: missed");
    }

    /**
     * Consecutive ticks the owner has been aiming at the companion, ignoring every gate that only
     * concerns speaking. Read by {@code StareBackGoal}, which turns the head and says nothing.
     */
    public int getAimStreak() {
        return this.aimStreak;
    }

    /**
     * Whether the owner's crosshair is on the companion right now, from close enough and with
     * nothing solid in the way.
     *
     * <p>Writes {@link #aimNote} on the way out with why it said no, which is the whole content of
     * the debug readout: "not looking at it" and "looking at it through a wall" fail identically
     * from the outside and are fixed by opposite things.
     */
    private boolean isOwnerAiming() {
        LivingEntity owner = this.companion.getOwner();
        // canSpeak already vouched for the owner being alive, near and in this level; this only
        // guards the null that a logout between the two checks would leave behind.
        if (owner == null) {
            this.aimNote = "no owner online";
            return false;
        }

        double range = Config.stareRange;
        Vec3 eye = owner.getEyePosition();
        Vec3 end = eye.add(owner.getViewVector(1.0F).scale(range));

        // The ray is cut to the stare range, so its own length is what enforces the eight blocks:
        // a companion further away is simply not on the segment.
        Optional<Vec3> aim = this.companion.getBoundingBox().inflate(AIM_TOLERANCE).clip(eye, end);
        if (aim.isEmpty()) {
            this.aimNote = String.format("no aim (%.1f blocks away, range %.1f)",
                    Math.sqrt(this.companion.distanceToSqr(owner)), range);
            return false;
        }

        // Same ray again, this time up to where it met the companion, asking what it would have hit
        // first. Anything at all means the owner is looking at a wall that happens to have the
        // companion behind it.
        ClipContext context = new ClipContext(eye, aim.get(), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, owner);
        BlockHitResult blocked = this.companion.level().clip(context);
        if (blocked.getType() != HitResult.Type.MISS) {
            this.aimNote = "aim blocked by " + this.companion.level()
                    .getBlockState(blocked.getBlockPos()).getBlock().getName().getString();
            return false;
        }
        return true;
    }

    /**
     * Puts one line on the owner's action bar while the debug readout is on, and costs nothing at
     * all while it is off — which is the state it ships in.
     */
    private void report(String note) {
        if (!this.debug) {
            return;
        }
        if (this.companion.getOwner() instanceof ServerPlayer player) {
            player.displayClientMessage(Component.literal("[stare] " + note), true);
        }
    }

    /**
     * Ticks left on the stare cooldown, 0 when clear. Armed by the roll and not by the line, so a
     * chat readout showing this next to a silent companion is the answer to "did it roll and miss".
     */
    public long cooldownRemaining() {
        return SpeechCooldown.remaining(this.lastRoll, this.companion.level().getGameTime(),
                Config.stareCooldownTicks);
    }

    /**
     * Ticks of aim banked towards the next roll. Zero most of the time by design — reading it in
     * the chat means looking away, which clears it — but not always: the action bar readout is for
     * watching it fill, and this is for catching it stuck at zero while the crosshair is on the
     * companion, which is a different fault entirely.
     */
    public int getAimedTicks() {
        return this.aimedTicks;
    }

    /** Seconds left on the stare cooldown, for the action bar readout. */
    private long cooldownSecondsLeft() {
        return this.cooldownRemaining() / 20L;
    }

    /** Whether the stare cooldown is still running. */
    private boolean isOnCooldown() {
        return this.cooldownRemaining() > 0L;
    }
}
