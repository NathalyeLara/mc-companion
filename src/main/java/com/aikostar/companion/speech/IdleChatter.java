package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.preference.PreferenceLog;
import com.aikostar.companion.satiety.SatietyStage;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;

import java.util.Map;

/**
 * The cadence of one companion talking to itself: the coin that decides <em>whether</em> an idle
 * line comes out, and the cooldown that decides how far apart two of them may land.
 *
 * <p>Every {@link Config#idleCheckTicks} a single coin is flipped at {@link Config#idleChance}, and
 * two idle lines are never less than {@link Config#idleCooldownTicks} apart. That is the whole
 * system: chance for the texture, cooldown for the ceiling.
 *
 * <p>Which pool the line comes from is {@link SpeechMood}'s decision, not this class's: the cadence
 * asks "should something be said now" and the mood answers "then say it like this". Keeping the two
 * apart is what lets the rhythm be calibrated by ear with no mood in the way, which is the only way
 * to tell a rhythm that feels alive from one that feels like a timer.
 *
 * <p>Idle chatter costs the AI nothing and is invisible to it: no quota token, no AI cooldown, and
 * no entry in {@link CompanionEventLog}. It answers nothing that happened in the world, so filing it
 * as context would spend the eight entries the prompt gets on the companion's own small talk.
 *
 * <p>It does respect the shared silence floor, because {@link LocalSpeech#speak} does — the
 * companion does not chatter over a line it just said, whichever system said it.
 *
 * <p>Nothing here persists. A restart is allowed to hand out a free line.
 *
 * <p>Server thread only.
 */
public class IdleChatter {
    /** {@link #lastSpoken} while no idle line has been said yet, so no cooldown applies. */
    private static final long NEVER_SPOKE = SpeechCooldown.NEVER;

    /** The pool that names the food he has not been brought in a while. */
    public static final String FAVOURITE_MISSING = "favourite_missing";

    private final CompanionEntity companion;

    /**
     * The item {@link #FAVOURITE_MISSING} is about, set by {@link #selectPool} and read one line
     * later. Only ever meaningful between those two points.
     */
    private Item missing;

    /** Game time of the last idle line. Its own stamp, not the silence floor's and not the AI's. */
    private long lastSpoken = NEVER_SPOKE;

    /** Ticks since the last coin, counted here rather than off the entity's own tick count. */
    private int sinceLastRoll;

    public IdleChatter(CompanionEntity companion) {
        this.companion = companion;
    }

    /** Advances the roll timer and flips the coin when one is due. Server side only. */
    public void tick() {
        if (++this.sinceLastRoll < Config.idleCheckTicks) {
            return;
        }
        this.sinceLastRoll = 0;

        // Nobody to talk to, nothing to say. Idle chatter into an empty field is a four minute
        // cooldown spent on no audience at all, and the owner being near is exactly the condition
        // the event log already speaks by.
        if (!this.companion.getEventLog().canSpeak() || this.isOnCooldown()) {
            return;
        }

        RandomSource random = this.companion.level().getRandom();
        if (random.nextFloat() >= Config.idleChance) {
            return;
        }

        // The mood is read at the moment of speaking, not at the moment of the roll: the roll only
        // decided that something gets said, and a companion frightened in the meantime should say
        // the frightened thing.
        String pool = this.selectPool(random);
        Map<String, String> placeholders = this.missing == null
                ? Map.of()
                : Map.of("item", this.missing.getDescription().getString());

        // Only a line that actually reached the chat arms the cooldown. One swallowed by the
        // silence floor was never heard, and charging four minutes of quiet for it would let the
        // other speech systems mute this one by accident.
        if (LocalSpeech.speak(this.companion, pool, placeholders)) {
            this.lastSpoken = this.companion.level().getGameTime();
        }
    }

    /**
     * Which pool this idle line comes out of: hunger, or the mood as before.
     *
     * <p>Hunger gets no channel of its own. He spends roughly 36 minutes of every hour hungry, and a
     * trigger with its own coin and cooldown would very nearly double how much the mod talks — while
     * the whole system is tuned in the other direction. So a hunger line <em>takes the idle line's
     * slot</em> instead: same coin, same cooldown, same silence floor, different words.
     *
     * <p>A draw rather than outright preemption, for the same reason. Winning every time would mute
     * the 108 mood lines for over half the play time and turn the persona into a stomach; and the
     * mood block that does come out is tinted with irritation anyway, because the floor in
     * {@link com.aikostar.companion.entity.CompanionEntity} is already holding it up.
     */
    private String selectPool(RandomSource random) {
        this.missing = null;

        SatietyStage stage = this.companion.getSatiety().stage();
        if (stage.isHungry()) {
            float chance = stage == SatietyStage.FAMINTO
                    ? Config.satietyStarvingLineChance
                    : Config.satietyHungryLineChance;
            if (random.nextFloat() < chance) {
                return this.hungerPool(stage);
            }
        }

        return SpeechMood.select(this.companion.getMood(),
                this.companion.getAcquaintance().hasMet(), random).pool();
    }

    /**
     * The hunger line itself: missing one particular food, or plain hunger.
     *
     * <p>Missing the favourite takes the hunger line's slot the same way hunger takes the idle
     * line's, so it costs nothing again — and being hungry is the natural moment to miss a
     * particular food, which is why this is where that line lives instead of in a trigger of its own.
     */
    private String hungerPool(SatietyStage stage) {
        PreferenceLog preferences = this.companion.getPreferences();
        Item favourite = preferences.favourite();

        // Below the threshold it never fires: the line claims a history, and the history has to
        // have happened.
        if (favourite != null && preferences.isFavourite(favourite)) {
            long lastEaten = preferences.lastEaten(favourite);
            long since = this.companion.level().getGameTime() - lastEaten;
            if (lastEaten == PreferenceLog.NEVER_EATEN || since >= Config.preferenceMissingAfterTicks) {
                this.missing = favourite;
                return FAVOURITE_MISSING;
            }
        }

        return stage.getPoolName();
    }

    /**
     * How long two idle lines must stay apart — halved while starving.
     *
     * <p>Not a config of its own: two numbers that have to be kept consistent by hand is one number
     * too many. Insisting is the right behaviour in exactly this one state, and it is finite,
     * because it ends the moment the player feeds him.
     */
    private int cooldownTicks() {
        return this.companion.getSatiety().stage() == SatietyStage.FAMINTO
                ? Config.idleCooldownTicks / 2
                : Config.idleCooldownTicks;
    }

    /**
     * Ticks left on the idle cooldown, 0 when it is clear. For the debug readout, which needs the
     * distance to the gate and not only which side of it the companion is on.
     */
    public long cooldownRemaining() {
        return SpeechCooldown.remaining(this.lastSpoken, this.companion.level().getGameTime(),
                this.cooldownTicks());
    }

    /** The cooldown in force right now, for the debug readout that prints the fraction left. */
    public int currentCooldownTicks() {
        return this.cooldownTicks();
    }

    /**
     * Ticks until the next coin is flipped. The other half of the cadence, and the half that
     * explains a companion sitting on a clear cooldown and still saying nothing for another
     * nineteen seconds.
     */
    public int ticksToNextRoll() {
        return Math.max(0, Config.idleCheckTicks - this.sinceLastRoll);
    }

    /** Whether the idle cooldown is still running. */
    private boolean isOnCooldown() {
        return this.cooldownRemaining() > 0L;
    }
}
