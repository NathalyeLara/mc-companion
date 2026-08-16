package com.aikostar.companion.memory;

import net.minecraft.nbt.CompoundTag;

/**
 * One memorable event: what happened, when, and how much it still weighs on the companion.
 *
 * <p>Weight is signed on a -5 to +5 scale — positive for events the companion liked, negative
 * for the ones it did not — and fades towards zero at the rate of its {@link MemoryType}. An
 * event that landed at full strength ({@code |weight| >= 5}) is considered unforgettable and
 * never fades.
 */
public class MemoryEntry {
    public static final float MIN_WEIGHT = -5.0F;
    public static final float MAX_WEIGHT = 5.0F;
    /** Initial weight at or above which (in absolute value) a memory stops decaying. */
    public static final float PERMANENT_WEIGHT = 5.0F;

    private static final String TAG_TYPE = "Type";
    private static final String TAG_TIMESTAMP = "Timestamp";
    private static final String TAG_INITIAL_WEIGHT = "InitialWeight";
    private static final String TAG_WEIGHT = "Weight";

    private final MemoryType type;
    /** Level game time (in ticks) at which the event happened. */
    private final long timestamp;
    private final float initialWeight;
    private float weight;

    public MemoryEntry(MemoryType type, long timestamp, float initialWeight) {
        this(type, timestamp, clamp(initialWeight), clamp(initialWeight));
    }

    private MemoryEntry(MemoryType type, long timestamp, float initialWeight, float weight) {
        this.type = type;
        this.timestamp = timestamp;
        this.initialWeight = initialWeight;
        this.weight = weight;
    }

    public MemoryType getType() {
        return this.type;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public float getInitialWeight() {
        return this.initialWeight;
    }

    /** Weight left after decay; keeps the sign of the initial weight. */
    public float getWeight() {
        return this.weight;
    }

    /** Whether this event landed hard enough that the companion never lets it go. */
    public boolean isPermanent() {
        return Math.abs(this.initialWeight) >= PERMANENT_WEIGHT;
    }

    /** Whether decay has worn this memory down to nothing, so the log may drop it. */
    public boolean isExpired() {
        return this.weight == 0.0F;
    }

    /** Fades the weight one tick towards zero, unless this memory is permanent. */
    public void tick() {
        if (this.isPermanent() || this.weight == 0.0F) {
            return;
        }

        float step = this.type.getDecayPerTick();
        this.weight = Math.abs(this.weight) <= step
                ? 0.0F
                : this.weight - Math.copySign(step, this.weight);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString(TAG_TYPE, this.type.getKey());
        tag.putLong(TAG_TIMESTAMP, this.timestamp);
        tag.putFloat(TAG_INITIAL_WEIGHT, this.initialWeight);
        tag.putFloat(TAG_WEIGHT, this.weight);
        return tag;
    }

    /** Reads back an entry, or null when the tag names a type this version no longer knows. */
    public static MemoryEntry load(CompoundTag tag) {
        MemoryType type = MemoryType.byKey(tag.getString(TAG_TYPE));
        if (type == null) {
            return null;
        }

        float initialWeight = clamp(tag.getFloat(TAG_INITIAL_WEIGHT));
        return new MemoryEntry(type, tag.getLong(TAG_TIMESTAMP), initialWeight,
                clamp(tag.getFloat(TAG_WEIGHT)));
    }

    public static float clamp(float weight) {
        return Math.max(MIN_WEIGHT, Math.min(MAX_WEIGHT, weight));
    }
}
