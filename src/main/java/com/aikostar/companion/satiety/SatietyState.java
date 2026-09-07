package com.aikostar.companion.satiety;

import com.aikostar.companion.Config;
import net.minecraft.nbt.CompoundTag;

/**
 * How full one companion is, on the same 0-100 scale as the mood axes: 100 is full, 0 is
 * starving. Falls linearly on every {@link #tick()} at the rate configured in {@link Config}
 * and only ever goes back up when he is fed.
 */
public class SatietyState {
    public static final float MIN = 0.0F;
    public static final float MAX = 100.0F;

    /**
     * At or above this he turns food down.
     *
     * <p>Not {@link #MAX} itself, and the margin is the whole point: the meter starts falling again
     * the tick after a meal, so a refusal that asked for a full 100 would last exactly one tick and
     * the player could feed him forever. Five points is a little under ten minutes of decay at the
     * default rate — long enough that being full means something, small enough that the bar still
     * reaches the top.
     */
    private static final float FULL_ENOUGH = MAX - 5.0F;

    private static final String KEY = "satiety";
    private static final String KEY_LAST_MEAL = "lastMeal";

    /** {@link #lastMealTime} for a companion that has never been fed at all. */
    public static final long NEVER_ATE = -1L;

    private float value = MAX;

    /** Game time of the last helping he swallowed, for the body block of the prompt. */
    private long lastMealTime = NEVER_ATE;

    public float get() {
        return this.value;
    }

    /** Sets the meter, clamped to 0-100. */
    public void set(float value) {
        this.value = clamp(value);
    }

    /** Adds a (possibly negative) delta, clamped to 0-100. */
    public void add(float delta) {
        this.set(this.value + delta);
    }

    /** Applies one tick of hunger. Never goes below 0. */
    public void tick() {
        float step = Config.satietyDropPerTick;
        if (step <= 0.0F) {
            return;
        }

        this.value = Math.max(MIN, this.value - step);
    }

    /**
     * Whether the meter is close enough to the top that another helping is refused.
     *
     * <p>This, and not {@link SatietyStage}, is what decides whether food is turned down. The stages
     * are about how he <em>feels</em> — hungry enough to complain, hungry enough to sulk — and
     * tying the refusal to them left the bar stuck just above the hungry threshold, never full.
     */
    public boolean isFull() {
        return this.value >= FULL_ENOUGH;
    }

    /** Which band the meter is in right now. */
    public SatietyStage stage() {
        return SatietyStage.of(this.value);
    }

    /**
     * Stamps a meal. Kept apart from {@link #add} because the meter goes up for one reason and the
     * stamp means something narrower: the last time he actually ate, which is what the prompt says
     * out loud and what the preferences are timed against.
     */
    public void markEaten(long gameTime) {
        this.lastMealTime = gameTime;
    }

    /** Game time of his last meal, or {@link #NEVER_ATE} if he has never had one. */
    public long getLastMealTime() {
        return this.lastMealTime;
    }

    public void save(CompoundTag tag) {
        tag.putFloat(KEY, this.value);
        if (this.lastMealTime != NEVER_ATE) {
            tag.putLong(KEY_LAST_MEAL, this.lastMealTime);
        }
    }

    /**
     * Reads the meter back. A save made before this system existed has no tag at all, and such a
     * companion is born full rather than starving.
     */
    public void load(CompoundTag tag) {
        this.value = tag.contains(KEY) ? clamp(tag.getFloat(KEY)) : MAX;
        this.lastMealTime = tag.contains(KEY_LAST_MEAL) ? tag.getLong(KEY_LAST_MEAL) : NEVER_ATE;
    }

    public static float clamp(float value) {
        return Math.max(MIN, Math.min(MAX, value));
    }
}
