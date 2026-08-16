package com.aikostar.companion.mood;

import com.aikostar.companion.Config;
import net.minecraft.nbt.CompoundTag;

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
        for (MoodAxis axis : MoodAxis.values()) {
            float step = Config.moodDecayPerTick(axis);
            if (step <= 0.0F) {
                continue;
            }

            float current = this.values[axis.ordinal()];
            float baseline = axis.getBaseline();
            float distance = baseline - current;
            if (distance == 0.0F) {
                continue;
            }

            this.values[axis.ordinal()] = Math.abs(distance) <= step
                    ? baseline
                    : current + Math.copySign(step, distance);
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
