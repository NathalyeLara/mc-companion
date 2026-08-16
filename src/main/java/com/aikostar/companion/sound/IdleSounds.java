package com.aikostar.companion.sound;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.util.RandomSource;

/**
 * The cadence of one companion's idle body sounds: the coin that decides <em>whether</em> a sound
 * comes out, and the per-group cooldown that decides whether that group still has the right to.
 *
 * <p>Every {@link Config#idleSoundCheckTicks} a single coin is flipped at {@link
 * Config#idleSoundChance}. Heads picks a group; a group still inside its own cooldown swallows the
 * sound in silence rather than falling through to another one. Falling through is what would turn
 * the rarity of the expensive groups into a lie: the whistle is rare because it is on a four minute
 * cooldown, and a bell that stands in for it whenever it is due would make the bell cooldown
 * meaningless too.
 *
 * <p>Which group comes out is not decided here: {@link IdleSoundMood} reads the mood for that. The
 * cooldown still has the last word, and a group that is due to stay quiet swallows the sound.
 *
 * <p>Nothing in here persists. A restart is allowed to hand out a free sound.
 *
 * <p>This system does not look at, and does not arm, the silence floor the speech systems share.
 * Sound and text are different senses and do not compete for the player's attention the way two
 * written lines do — a sigh right after a line is expressive for free.
 *
 * <p>Server thread only.
 */
public class IdleSounds {
    /** {@link #lastPlayed} entry of a group that has not played yet, so no cooldown applies. */
    private static final long NEVER_PLAYED = Long.MIN_VALUE;

    private final CompanionEntity companion;

    /** Game time each group last played at, by ordinal. In memory only. */
    private final long[] lastPlayed = new long[IdleSoundGroup.values().length];

    /** Ticks since the last coin, counted here rather than off the entity's own tick count. */
    private int sinceLastRoll;

    public IdleSounds(CompanionEntity companion) {
        this.companion = companion;
        for (int i = 0; i < this.lastPlayed.length; i++) {
            this.lastPlayed[i] = NEVER_PLAYED;
        }
    }

    /** Advances the roll timer and flips the coin when one is due. Server side only. */
    public void tick() {
        if (!Config.enableIdleSounds) {
            return;
        }

        if (++this.sinceLastRoll < Config.idleSoundCheckTicks) {
            return;
        }
        this.sinceLastRoll = 0;

        // Nobody in earshot, nothing to play for. An idle sound with no audience is a cooldown
        // burned on an empty field, and the same proximity check the event log speaks by is the
        // right one: it is the owner being near that makes a noise worth making.
        if (!this.companion.getEventLog().canSpeak()) {
            return;
        }

        RandomSource random = this.companion.level().getRandom();
        if (random.nextFloat() >= Config.idleSoundChance) {
            return;
        }

        IdleSoundGroup group = this.pick(random);
        if (this.isOnCooldown(group)) {
            return;
        }

        group.playAt(this.companion);
        this.lastPlayed[group.ordinal()] = this.companion.level().getGameTime();
    }

    /** The group this sound comes from: whichever one the companion's mood calls for. */
    private IdleSoundGroup pick(RandomSource random) {
        return IdleSoundMood.select(this.companion.getMood(), random).group();
    }

    /**
     * Whether {@code group} is still inside its own cooldown. Tolerates a stamp in the future the
     * way the speech cooldowns do: a world restored from a backup runs the game time backwards, and
     * that must not mute a group until the clock catches up again.
     */
    private boolean isOnCooldown(IdleSoundGroup group) {
        long last = this.lastPlayed[group.ordinal()];
        if (last == NEVER_PLAYED) {
            return false;
        }
        long elapsed = this.companion.level().getGameTime() - last;
        return elapsed >= 0 && elapsed < group.getCooldownTicks();
    }
}
