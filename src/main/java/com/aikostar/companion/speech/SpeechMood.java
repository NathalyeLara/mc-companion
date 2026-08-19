package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

/**
 * Picks which pool of written lines the companion's mood calls for.
 *
 * <p>Almost always that means an axis standing out <em>above</em> its baseline. The one exception is the
 * {@link #DISTANT} pool, which trust and relationship reach by falling instead — see {@link #candidate}.
 *
 * <p>An axis counts as standing out when it sits {@link Config#moodThresholdDeviation} points above
 * <em>its own</em> baseline, never above a fixed number: affection, trust and happiness rest at 50
 * and everything else at 0, so a single absolute threshold would report a freshly summoned
 * companion as conspicuously happy and would put fear nearly out of reach. The axis standing out
 * the most wins, a tie is drawn between the tied axes, and nothing standing out falls through to
 * {@link #NEUTRAL}.
 *
 * <p>Neutral gets no protection of its own on purpose. A standing-out mood always wins, so a
 * terrified companion cannot roll "Is my hat crooked?" — and if calibration later shows neutral has
 * vanished entirely, the fix is to demand a <em>larger</em> deviation before an axis may silence it,
 * not a fixed chance that would put absurdity back in the mouth of a frightened Jester.
 *
 * <p>This is the written twin of {@link com.aikostar.companion.sound.IdleSoundMood}, and the two
 * are deliberately not shared: the sounds leave three axes unmapped because no recording says
 * "trusting", while here every axis has words for it. Folding them together would mean one of the
 * two lists lying about the material it actually has.
 */
public final class SpeechMood {
    /** The pool drawn from while no axis stands out. */
    public static final String NEUTRAL = "neutral";

    /** The pool of a companion putting the wall back up. The only one reached by an axis being low. */
    public static final String DISTANT = "mood_distant";

    /**
     * Slack when comparing two deviations for a tie. Mood decays by fractions of a point per tick,
     * so two axes pushed to the same value drift apart by amounts far below this — without the
     * slack, a tie would exist for one tick and then silently stop being one.
     */
    private static final float TIE_EPSILON = 0.01F;

    /**
     * What the mood decided, and why.
     *
     * @param pool      the pool to speak from
     * @param axis      the axis that won, or null when nothing stood out and the pool is neutral
     * @param deviation how far {@code axis} sat from where it should be, negative when it won by
     *                  being low and the pool is {@link #DISTANT}; 0 when neutral
     * @param tied      the axes that tied for the win, or empty when there was no tie
     */
    public record Selection(String pool, MoodAxis axis, float deviation, List<MoodAxis> tied) {
        public boolean isNeutral() {
            return this.axis == null;
        }
    }

    private SpeechMood() {
    }

    /**
     * One axis standing out, and by how much.
     *
     * @param axis      the axis in question
     * @param pool      the pool it speaks through, which is not the same going up as going down
     * @param deviation how far it sits from where it should be, signed: positive above, negative below
     * @param strength  how much it stands out, unsigned, which is what the axes are ranked by
     */
    private record Candidate(MoodAxis axis, String pool, float deviation, float strength) {
    }

    /**
     * The pool the mood calls for right now, with the reasoning attached so the debug command can
     * report a decision instead of only its outcome.
     *
     * @param acquainted whether the two have ever known each other (see {@link Acquaintance}); false
     *                   locks the distant pool away entirely
     */
    public static Selection select(MoodState mood, boolean acquainted, RandomSource random) {
        List<Candidate> best = new ArrayList<>(2);
        float bestStrength = 0.0F;
        for (MoodAxis axis : MoodAxis.values()) {
            Candidate candidate = candidate(mood, axis, acquainted);
            if (candidate == null) {
                continue;
            }

            if (best.isEmpty() || candidate.strength() > bestStrength + TIE_EPSILON) {
                best.clear();
                best.add(candidate);
                bestStrength = candidate.strength();
            } else if (candidate.strength() > bestStrength - TIE_EPSILON) {
                best.add(candidate);
            }
        }

        if (best.isEmpty()) {
            return new Selection(NEUTRAL, null, 0.0F, List.of());
        }

        Candidate winner = best.get(random.nextInt(best.size()));
        List<MoodAxis> tied = List.of();
        if (best.size() > 1) {
            List<MoodAxis> axes = new ArrayList<>(best.size());
            for (Candidate candidate : best) {
                axes.add(candidate.axis());
            }
            tied = List.copyOf(axes);
        }
        return new Selection(winner.pool(), winner.axis(), winner.deviation(), tied);
    }

    /**
     * The axis nearest to standing out, and how far above its baseline it actually sits.
     *
     * @param axis      the axis in question, never null — some axis is always the highest
     * @param deviation its signed distance from its baseline, which is below the threshold whenever
     *                  {@link #select} answered neutral
     */
    public record NearMiss(MoodAxis axis, float deviation) {
    }

    /**
     * The axis that came closest to picking a block, whether or not it cleared the threshold.
     *
     * <p>Only for the debug readout, and only worth reading when {@link #select} answered neutral:
     * "nothing stood out" and "irritation missed by half a point" are the same outcome in the chat
     * and opposite findings about the threshold. Which is the whole of the calibration question —
     * a neutral that never yields is a threshold set too high, and one that never appears is a
     * threshold set too low, and only the distance tells the two apart.
     *
     * <p>Measures the upward side alone, because that is the side the threshold governs. Falling
     * below a baseline can only reach the distant pool, and a companion that could have reached it
     * would not have been answered neutral in the first place.
     */
    public static NearMiss strongest(MoodState mood) {
        MoodAxis best = null;
        float bestDeviation = 0.0F;
        for (MoodAxis axis : MoodAxis.values()) {
            float deviation = mood.get(axis) - axis.getBaseline();
            if (best == null || deviation > bestDeviation) {
                best = axis;
                bestDeviation = deviation;
            }
        }
        return new NearMiss(best, bestDeviation);
    }

    /**
     * How far one axis stands out, or null when it sits close enough to its baseline to say nothing.
     *
     * <p>Nearly every axis only speaks by being <em>high</em>: low fear is not a mood, it is the
     * absence of one. The exceptions are trust and relationship, the two the distant pool is written
     * about — those say something in both directions, warmth going up and a wall going back up on the
     * way down.
     *
     * <p>The two measure their fall from different marks, because their scales are not the same shape.
     * Trust rests at 50 and falls the same distance it would have to climb. Relationship rests at 0,
     * which is where it is born, so there is no room beneath it to fall at all — its mark is
     * {@link Acquaintance#point()}, the relationship of two people who have met. Dropping back under it
     * is a friendship that came apart, which is the distant pool's whole subject; measuring it from the
     * baseline instead would make the pool unreachable through this axis forever.
     *
     * <p>That leaves relationship the weaker signal of the two — its fall is worth at most half a
     * threshold, so any axis that properly stands out outranks it. That is the right order: a companion
     * this frightened talks about being frightened, not about the friendship.
     */
    private static Candidate candidate(MoodState mood, MoodAxis axis, boolean acquainted) {
        float threshold = Config.moodThresholdDeviation;
        float value = mood.get(axis);
        float deviation = value - axis.getBaseline();
        if (deviation >= threshold) {
            return new Candidate(axis, poolFor(axis), deviation, deviation);
        }

        // Below its baseline an axis only speaks to someone it has something to be distant from.
        if (!acquainted) {
            return null;
        }
        return switch (axis) {
            case CONFIANCA -> deviation <= -threshold
                    ? new Candidate(axis, DISTANT, deviation, -deviation)
                    : null;
            case RELACAO -> {
                float shortfall = Acquaintance.point() - value;
                yield shortfall > 0.0F ? new Candidate(axis, DISTANT, -shortfall, shortfall) : null;
            }
            default -> null;
        };
    }

    /**
     * The pool an axis speaks through.
     *
     * <p>Twelve axes share eight pools, because the differences the mood system tracks are finer
     * than the differences a line can carry. Irritation, anger and frustration all come out as the
     * same clipped remark; sadness and resentment as the same flat one. Splitting them would mean
     * writing three near-identical pools and the player hearing no difference between them.
     *
     * <p>Affection, trust and relationship share the attached pool for the same reason — they move
     * together in practice, and a line that reads as "trusting but not fond" does not exist.
     *
     * <p>The distant pool is not in this table because no axis reaches it by being high. It is the one
     * pool an axis speaks through on the way <em>down</em>, and {@link #candidate} hands it out.
     */
    private static String poolFor(MoodAxis axis) {
        return switch (axis) {
            case MEDO -> "mood_afraid";
            case ANSIEDADE -> "mood_anxious";
            case IRRITACAO, RAIVA, FRUSTRACAO -> "mood_irritated";
            case TRISTEZA, RESSENTIMENTO -> "mood_downcast";
            case FELICIDADE -> "mood_happy";
            case TEDIO -> "mood_bored";
            case CURIOSIDADE -> "mood_curious";
            case AFETO, CONFIANCA, RELACAO -> "mood_attached";
        };
    }
}
