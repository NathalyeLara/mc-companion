package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.RandomSource;

/**
 * What the companion says when something hits it — two occasions out of one damage event, with
 * opposite rules.
 *
 * <p><b>The owner's blow always speaks</b>, the first time, and then goes quiet for
 * {@link Config#playerAttackCooldownTicks}. No chance roll: the owner swung on purpose, and a
 * companion that takes a hit in silence reads as a bug rather than as stoicism. The cooldown is
 * what turns a beating of twelve blows into one line instead of twelve — chance would have
 * randomly swallowed the single deliberate hit, which is the one that most needs an answer.
 *
 * <p><b>Everything else speaks at {@link Config#mobAttackChance}</b>, at most once every
 * {@link Config#mobAttackCooldownTicks}. Here the chance earns its place: a normal night is dozens
 * of bites that nothing chose, and at 100% the companion would narrate all of it. The two gates do
 * different jobs — the chance keeps it from being a running commentary, the cooldown keeps the
 * volume down — which is why both are here and only one is on the owner's side.
 *
 * <p>A blow from a player who is not the owner goes to the mob pool. The owner-facing lines are
 * written to someone the companion knows ("I was starting to like you"), and it only ever speaks
 * into the owner's chat, so saying them about a stranger's sword would aim them at the wrong
 * person entirely.
 *
 * <p>Neither occasion touches the mood. {@link com.aikostar.companion.memory.MemoryTriggers} already
 * moves it for a blow from the owner, off the same damage event; doing it again here would count one
 * hit twice. The line is a symptom, not a cause.
 *
 * <p>Nothing here persists — a restart is allowed to hand out one free comment.
 *
 * <p>Server thread only.
 */
public class AttackSpeech {
    /** Pool of lines for a blow that came from the owner. */
    private static final String OWNER_POOL = "player_attack";

    /** Pool of lines for a blow from anything else. */
    private static final String MOB_POOL = "mob_attack";

    /** A stamp while nothing has been said yet, so no cooldown applies. */
    private static final long NEVER_SPOKE = SpeechCooldown.NEVER;

    private final CompanionEntity companion;

    /** Game time of the last line of each kind. Their own stamps, separate from the silence floor. */
    private long lastOwnerLine = NEVER_SPOKE;
    private long lastMobLine = NEVER_SPOKE;

    public AttackSpeech(CompanionEntity companion) {
        this.companion = companion;
    }

    /**
     * Reacts to a blow the companion has just taken. Called from the entity's own {@code hurt},
     * beside the memory trigger that reads the same event — damage that was absorbed or cancelled
     * never gets there, and a hit that did not land is not a hit worth answering.
     *
     * <p>Damage with no attacker behind it — fall, fire, drowning — says nothing. There is nobody
     * to say it to, and there are no written lines for the world simply being sharp.
     */
    public void onHurt(DamageSource source) {
        Entity attacker = source.getEntity();
        if (attacker == null || !this.companion.getEventLog().canSpeak()) {
            return;
        }

        if (attacker instanceof Player player && player.getUUID().equals(this.companion.getOwnerUUID())) {
            this.speakOwner();
        } else if (attacker instanceof LivingEntity) {
            this.speakMob();
        }
    }

    /**
     * The owner's blow: no roll, only the cooldown.
     *
     * <p>The blow is also filed as an event, so a line generated later knows the owner has been
     * hitting it. Recorded and not offered: {@link CompanionEventLog#offer} would arm the AI's
     * cooldown and spend a quota token on a call nobody is going to make. The written line itself
     * stays out — the model gets "apanhou do dono", never "I was starting to like you."
     *
     * <p>It rides the same gate as the line, and the cooldown behind it is what makes the log usable:
     * a beating of twelve blows is one entry, not twelve entries that push everything else out.
     */
    private void speakOwner() {
        if (this.isOnCooldown(this.lastOwnerLine, Config.playerAttackCooldownTicks)) {
            return;
        }
        // Only a line that reached the chat arms the cooldown. One swallowed by the silence floor
        // was never heard, and charging thirty seconds of quiet for it would let another speech
        // system mute this one by accident.
        if (LocalSpeech.speak(this.companion, OWNER_POOL)) {
            long now = this.companion.level().getGameTime();
            this.lastOwnerLine = now;
            this.companion.getEventLog().record(SpeechEvent.ownerAttack(now));
        }
    }

    /** Anything else: the cooldown first, because it is the cheaper gate, and then the coin. */
    private void speakMob() {
        if (this.isOnCooldown(this.lastMobLine, Config.mobAttackCooldownTicks)) {
            return;
        }

        RandomSource random = this.companion.level().getRandom();
        if (random.nextFloat() >= Config.mobAttackChance) {
            return;
        }

        if (LocalSpeech.speak(this.companion, MOB_POOL)) {
            this.lastMobLine = this.companion.level().getGameTime();
        }
    }

    /** Ticks left before the owner's blow can be answered again, 0 when clear. Debug readout. */
    public long ownerCooldownRemaining() {
        return SpeechCooldown.remaining(this.lastOwnerLine, this.companion.level().getGameTime(),
                Config.playerAttackCooldownTicks);
    }

    /** Ticks left before a mob's blow can be answered again, 0 when clear. Debug readout. */
    public long mobCooldownRemaining() {
        return SpeechCooldown.remaining(this.lastMobLine, this.companion.level().getGameTime(),
                Config.mobAttackCooldownTicks);
    }

    /** Whether a cooldown is still running. */
    private boolean isOnCooldown(long stamp, int cooldownTicks) {
        return SpeechCooldown.remaining(stamp, this.companion.level().getGameTime(), cooldownTicks) > 0L;
    }
}
