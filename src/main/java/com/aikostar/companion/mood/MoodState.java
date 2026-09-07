package com.aikostar.companion.mood;

import com.aikostar.companion.Config;
import net.minecraft.nbt.CompoundTag;

import java.util.Map;

/**
 * Current value of every {@link MoodAxis} for one companion.
 *
 * <p>Values are clamped to 0-100 and drift linearly back to their baseline on every
 * {@link #tick()}, at the per-axis rate configured in {@link Config}.
 */
public class MoodState {
    public static final float MIN = 0.0F;
    public static final float MAX = 100.0F;

    private final float[] values = new float[MoodAxis.values().length];

    public MoodState() {
        this.reset();
    }

    /** Puts every axis back on its resting baseline. */
    public void reset() {
        for (MoodAxis axis : MoodAxis.values()) {
            this.values[axis.ordinal()] = axis.getBaseline();
        }
    }

    public float get(MoodAxis axis) {
        return this.values[axis.ordinal()];
    }

    /** Sets an axis, clamped to 0-100. */
    public void set(MoodAxis axis, float value) {
        this.values[axis.ordinal()] = clamp(value);
    }

    /** Adds a (possibly negative) delta to an axis, clamped to 0-100. */
    public void add(MoodAxis axis, float delta) {
        this.set(axis, this.get(axis) + delta);
    }

    /**
     * Applies one tick of linear decay: every axis walks towards its baseline by its own
     * rate, never overshooting it.
     */
    public void tick() {
        this.tick(Map.of());
    }

    /**
     * The same, with a floor under the named axes: while a floor holds, decay may not carry that
     * axis below it.
     *
     * <p>A floor is a barrier, never a minimum value. It does not push up an axis already sitting
     * above it, and it does not lift one that is below it for some other reason — it only stops the
     * decay from crossing it on the way down. That distinction is the whole point: the instant
     * version would make irritation jump the moment a floor appeared, which the player would read
     * as a bug rather than as a companion slowly getting cross about being hungry.
     *
     * <p>The floors are passed in rather than kept here. This class must not learn that hunger
     * exists; whoever knows why an axis should not fall is the one who says so.
     */
    public void tick(Map<MoodAxis, Float> floors) {
        for (MoodAxis axis : MoodAxis.values()) {
            float current = this.values[axis.ordinal()];
            float next = current;

            float step = Config.moodDecayPerTick(axis);
            if (step > 0.0F) {
                float baseline = axis.getBaseline();
                float distance = baseline - current;
                if (distance != 0.0F) {
                    next = Math.abs(distance) <= step
                            ? baseline
                            : current + Math.copySign(step, distance);
                }
            }

            Float floor = floors.get(axis);
            if (floor != null && current >= floor && next < floor) {
                next = floor;
            }

            this.values[axis.ordinal()] = next;
        }
    }

    /** Writes every axis into {@code tag}, keyed by {@link MoodAxis#getKey()}. */
    public void save(CompoundTag tag) {
        for (MoodAxis axis : MoodAxis.values()) {
            tag.putFloat(axis.getKey(), this.values[axis.ordinal()]);
        }
    }

    /**
     * Reads every axis back from {@code tag}. Axes missing from the tag (older saves, new
     * axes) fall back to their baseline.
     */
    public void load(CompoundTag tag) {
        for (MoodAxis axis : MoodAxis.values()) {
            this.values[axis.ordinal()] = tag.contains(axis.getKey())
                    ? clamp(tag.getFloat(axis.getKey()))
                    : axis.getBaseline();
        }
    }

    public static float clamp(float value) {
        return Math.max(MIN, Math.min(MAX, value));
    }
}
