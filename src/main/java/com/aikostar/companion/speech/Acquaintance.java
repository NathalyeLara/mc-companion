package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;
import net.minecraft.nbt.CompoundTag;

/**
 * Whether this companion and its owner have ever actually known each other.
 *
 * <p>It exists for one pool: the distant lines only mean anything once there was a before. "Interesting.
 * You stayed." and "I remember less than I should." read as a wall going back up, and a wall can only go
 * back up somewhere it once came down.
 *
 * <p>Which is why a low relationship is not enough on its own. {@link MoodAxis#RELACAO} is born at 0 and
 * only the memory log ever moves it, so without this flag a companion summoned a minute ago would be
 * permanently distant and a new player would spend their first hours hearing "Have we met before?"
 * instead of the neutral lines the companion actually opens with.
 *
 * <p>The flag latches: it is set the first time the relationship reaches {@link #point()} and never
 * cleared. Falling back below that point is exactly the situation the distant pool is for, so unsetting
 * it would delete the only state that makes the pool reachable, and there is no such thing as
 * un-meeting someone.
 *
 * <p>Persisted, unlike the rest of the local speech state. Cooldowns and recent lines are allowed to
 * forget themselves on restart because a repeated line costs nothing; forgetting this one would silence
 * a pool for good on a companion that has already earned it.
 *
 * <p>Server thread only.
 */
public class Acquaintance {
    private static final String TAG_MET = "Met";

    /**
     * Fraction of {@link Config#moodThresholdDeviation} the relationship must reach to count as having
     * met. Half of it: the point has to sit low enough that ordinary early play crosses it — otherwise
     * the distant pool would need a full friendship first and would never be heard — and high enough
     * that a single lucky gift does not count as knowing someone.
     */
    private static final float POINT_FRACTION = 0.5F;

    private boolean met;

    /**
     * The relationship at which the two count as having met.
     *
     * <p>Read off the config rather than frozen, so raising the mood threshold moves this with it: the
     * point is "halfway to standing out", not a number that happens to be 17.5 today.
     */
    public static float point() {
        return MoodAxis.RELACAO.getBaseline() + Config.moodThresholdDeviation * POINT_FRACTION;
    }

    /** Whether the relationship has ever reached {@link #point()}. */
    public boolean hasMet() {
        return this.met;
    }

    /**
     * Latches the flag once the relationship is high enough. Called every server tick; once set, it is
     * a single boolean read from then on.
     */
    public void tick(MoodState mood) {
        if (!this.met && mood.get(MoodAxis.RELACAO) >= point()) {
            this.met = true;
        }
    }

    /** Written only when set, so a companion that has met nobody adds nothing to the save. */
    public void save(CompoundTag tag) {
        if (this.met) {
            tag.putBoolean(TAG_MET, true);
        }
    }

    /** A save from before this flag existed reads as "never met", which is where every companion starts. */
    public void load(CompoundTag tag) {
        this.met = tag.getBoolean(TAG_MET);
    }
}
