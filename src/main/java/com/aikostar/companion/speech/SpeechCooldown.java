package com.aikostar.companion.speech;

/**
 * The one shape every cooldown in the local speech system has: a game-time stamp of when something
 * was last said, and a length in ticks it stays quiet for.
 *
 * <p>Written down once because the debug readout needs to ask each occasion how much of its
 * cooldown is left, and a readout computing that itself would be a second copy of the rule that
 * decides whether the companion speaks — the two would drift, and the readout would then lie about
 * the exact thing it exists to show. Every {@code isOnCooldown} in this package is now
 * {@code remaining(...) > 0}, so what the command prints and what the trigger obeys are the same
 * arithmetic.
 */
final class SpeechCooldown {
    /** A stamp meaning nothing has been said yet, so no cooldown applies. */
    static final long NEVER = Long.MIN_VALUE;

    private SpeechCooldown() {
    }

    /**
     * Ticks left before {@code stamp} clears, or 0 when it is already clear.
     *
     * <p>A stamp in the future counts as long past rather than as a cooldown just armed: a world
     * restored from a backup runs the game time backwards, and that must not mute the companion
     * until the clock catches up again.
     */
    static long remaining(long stamp, long now, int cooldownTicks) {
        if (stamp == NEVER) {
            return 0L;
        }
        long elapsed = now - stamp;
        if (elapsed < 0L) {
            return 0L;
        }
        return Math.max(0L, cooldownTicks - elapsed);
    }
}
