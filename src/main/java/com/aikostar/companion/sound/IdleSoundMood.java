package com.aikostar.companion.sound;

import com.aikostar.companion.Config;
import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

/**
 * Picks which group of idle sounds the companion's mood calls for.
 *
 * <p>An axis counts as standing out when it sits {@link Config#idleSoundMoodThresholdDeviation}
 * points above <em>its own</em> baseline, never above a fixed number: affection, trust and
 * happiness rest at 50 and everything else at 0, so an absolute threshold would report a freshly
 * summoned companion as conspicuously happy and would put fear almost out of reach. The axis
 * standing out the most wins, a tie is drawn between the tied axes, and nothing standing out falls
 * through to the neutral groups.
 *
 * <p>Deciding a group is all this does. The chosen group is still subject to its own cooldown back
 * in {@link IdleSounds}, so a deeply sad companion does not sigh every twenty seconds.
 */
public final class IdleSoundMood {
    /**
     * The groups drawn between while no axis stands out.
     *
     * <p>Breathing used to sit here too and took half of every neutral roll, which is most rolls:
     * it drowned out the groups that only a mood can reach. Breathing is the voice of fear and
     * anxiety, so it now only plays when one of those axes actually stands out, and the bell is
     * what a companion with nothing in particular on its mind sounds like.
     */
    private static final IdleSoundGroup[] NEUTRAL = {IdleSoundGroup.BELL};

    /** The groups drawn between for the happy axes. */
    private static final IdleSoundGroup[] HAPPY = {IdleSoundGroup.WHISTLING, IdleSoundGroup.HUMMING};

    /**
     * Slack when comparing two deviations for a tie. Mood decays by fractions of a point per tick,
     * so two axes pushed to the same value drift apart by amounts far below this — without the
     * slack, a tie would exist for one tick and then silently stop being one.
     */
    private static final float TIE_EPSILON = 0.01F;

    /**
     * What the mood decided, and why.
     *
     * @param group the group to play
     * @param axis  the axis that won, or null when nothing stood out and the group is neutral
     * @param deviation how far {@code axis} sat above its baseline; 0 when neutral
     * @param tied  the axes that tied for the win, or empty when there was no tie
     */
    public record Selection(IdleSoundGroup group, MoodAxis axis, float deviation, List<MoodAxis> tied) {
        public boolean isNeutral() {
            return this.axis == null;
        }
    }

    private IdleSoundMood() {
    }

    /**
     * The group the mood calls for right now, with the reasoning attached so the debug command can
     * report a decision instead of only its outcome.
     */
    public static Selection select(MoodState mood, RandomSource random) {
        float threshold = Config.idleSoundMoodThresholdDeviation;

        List<MoodAxis> best = new ArrayList<>(2);
        float bestDeviation = 0.0F;
        for (MoodAxis axis : MoodAxis.values()) {
            if (groupFor(axis, random) == null) {
                continue;
            }

            float deviation = mood.get(axis) - axis.getBaseline();
            if (deviation < threshold) {
                continue;
            }

            if (best.isEmpty() || deviation > bestDeviation + TIE_EPSILON) {
                best.clear();
                best.add(axis);
                bestDeviation = deviation;
            } else if (deviation > bestDeviation - TIE_EPSILON) {
                best.add(axis);
            }
        }

        if (best.isEmpty()) {
            return new Selection(NEUTRAL[random.nextInt(NEUTRAL.length)], null, 0.0F, List.of());
        }

        MoodAxis winner = best.get(random.nextInt(best.size()));
        List<MoodAxis> tied = best.size() > 1 ? List.copyOf(best) : List.of();
        return new Selection(groupFor(winner, random), winner, mood.get(winner) - winner.getBaseline(), tied);
    }

    /**
     * The group an axis speaks through, or null for the axes that have no voice in this system.
     *
     * <p>Two rows here read as mistakes and are not.
     *
     * <p>Irritation and anger sigh rather than breathe. Ragged breathing would be the obvious
     * reading of anger, but one of the two breathing files is {@code soft_breathing} — mapping
     * anger onto breathing would give a furious companion breathing gently. The huff of
     * {@code big_sigh} carries it better with the material that was actually recorded.
     *
     * <p>Trust, curiosity and relationship map to nothing. No recorded sound says "trusting", and
     * forcing one would have the companion whistle for reasons the player could never connect to
     * anything that happened. Being unmapped means they never move the audio at all — they do not
     * win and then fall through to neutral, which would let a trusted companion's trust suppress
     * the sigh its sadness had earned.
     */
    private static IdleSoundGroup groupFor(MoodAxis axis, RandomSource random) {
        return switch (axis) {
            case TRISTEZA, TEDIO, FRUSTRACAO, RESSENTIMENTO, IRRITACAO, RAIVA -> IdleSoundGroup.SIGH;
            case MEDO, ANSIEDADE -> IdleSoundGroup.BREATHING;
            case FELICIDADE, AFETO -> HAPPY[random.nextInt(HAPPY.length)];
            case CONFIANCA, CURIOSIDADE, RELACAO -> null;
        };
    }
}
