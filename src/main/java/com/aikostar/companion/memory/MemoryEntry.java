package com.aikostar.companion.memory;

import com.aikostar.companion.Config;
import net.minecraft.nbt.CompoundTag;

/**
 * One memorable event: what happened, when, and how much it still weighs on the companion.
 *
 * <p>Weight is signed on a -5 to +5 scale — positive for events the companion liked, negative
 * for the ones it did not — and fades towards zero at the rate of its {@link MemoryType}. An
 * event that landed at full strength ({@code |weight| >= 5}) is considered unforgettable and
 * never fades.
 *
 * <p>An entry of a {@linkplain MemoryType#heals healing} type also carries the relationship it
 * charged when it was recorded, and hands it back in step with its own fading — see
 * {@link #fade}. That is the only way {@link com.aikostar.companion.mood.MoodAxis#RELACAO} ever
 * moves back towards where it was, since it has no decay of its own.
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
    private static final String TAG_SUBJECT = "Subject";
    private static final String TAG_RELATION_DEBT = "RelationDebt";
    private static final String TAG_HEALED = "Healed";

    private final MemoryType type;
    /** Level game time (in ticks) at which the event happened. */
    private final long timestamp;
    private final float initialWeight;
    /** What the event was about, or "" when the kind of event has no noun to name. */
    private final String subject;
    /**
     * The relationship this event actually charged, signed the same way its weight is. Set by
     * {@link #takeDebt} right after the charge lands and stored from then on: recomputing it later
     * would hand back what a config edit — or the axis running into its own floor — meant the blow
     * never took in the first place.
     */
    private float relationDebt;
    private float weight;
    /** How much of {@link #relationDebt} has already been handed back. Never exceeds it. */
    private float healed;

    public MemoryEntry(MemoryType type, long timestamp, float initialWeight) {
        this(type, timestamp, initialWeight, "");
    }

    public MemoryEntry(MemoryType type, long timestamp, float initialWeight, String subject) {
        // Born owing nothing: the relationship has not been charged yet at this point, and how much
        // of the charge lands is not knowable from here. See takeDebt.
        this(type, timestamp, clamp(initialWeight), clamp(initialWeight), subject, 0.0F, 0.0F);
    }

    private MemoryEntry(MemoryType type, long timestamp, float initialWeight, float weight,
                        String subject, float relationDebt, float healed) {
        this.type = type;
        this.timestamp = timestamp;
        this.initialWeight = initialWeight;
        this.weight = weight;
        this.subject = subject == null ? "" : subject;
        this.relationDebt = relationDebt;
        this.healed = healed;
    }

    /**
     * Records what the relationship charge for this event <em>actually</em> came to, which is what
     * {@link MemoryTriggers#record} reads off the axis rather than what it asked for.
     *
     * <p>The difference is the whole reason this is not just recomputed on demand. Relationship is
     * clamped to 0-100 and starts at 0, so a blow landed on a companion already at the floor costs
     * it nothing — and forgiving that blow must therefore give nothing back. Handing over the
     * nominal amount would make being hit while at rock bottom a way to <em>gain</em> relationship
     * an hour later.
     *
     * <p>Only healing types keep a debt, so nothing else can ever hand anything back by accident.
     */
    void takeDebt(float applied) {
        this.relationDebt = this.type.heals() ? applied : 0.0F;
    }

    /**
     * The nominal charge for an event of this type and weight, used only to give the memories in a
     * world saved before debts were tracked something to forgive. A live entry is told what it
     * really cost; see {@link #takeDebt}.
     */
    private static float debtFor(MemoryType type, float weight) {
        return type.heals() ? weight * Config.memoryRelationPerWeight : 0.0F;
    }

    public MemoryType getType() {
        return this.type;
    }

    /**
     * What this memory is about — the name of the item for a gift — or "" when there is nothing to
     * name. A save written before subjects existed reads back as "" and the memory is described
     * exactly as it always was.
     */
    public String getSubject() {
        return this.subject;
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

    /**
     * Fades the weight one tick towards zero, unless this memory is permanent.
     *
     * @return relationship points to give back for what faded this tick, 0 for everything that
     *         does not heal
     */
    public float tick() {
        return this.fade(this.type.getDecayPerTick());
    }

    /**
     * Wears {@code amount} off the weight, whatever brought it — the clock in {@link #tick()}, or
     * an act of repair that bought some of it off early.
     *
     * <p>The relationship comes back in step with the weight rather than in one lump at the end.
     * Handing it all back on expiry would mean nothing changes for three hours and then the
     * relationship jumps a whole point on some arbitrary tick; fading it together with the memory is
     * what makes it read as a scar closing rather than a switch flipping.
     *
     * @return relationship points to give back, signed so the caller can add them to the axis
     *         directly: a debt of -1.0 gives back +1.0 over the life of the entry
     */
    public float fade(float amount) {
        if (this.isPermanent() || this.weight == 0.0F || amount <= 0.0F) {
            return 0.0F;
        }

        float before = Math.abs(this.weight);
        float worn = Math.min(before, amount);
        this.weight = worn >= before ? 0.0F : this.weight - Math.copySign(worn, this.weight);

        return this.healFor(worn);
    }

    /**
     * The slice of the debt that {@code worn} points of weight have just bought off.
     *
     * <p>An expired entry settles whatever is left rather than its own fraction: the running total
     * is what must come out exact, and float arithmetic spread over thousands of ticks will not
     * land on it by itself.
     */
    private float healFor(float worn) {
        if (this.relationDebt == 0.0F) {
            return 0.0F;
        }

        float owed = this.relationDebt - this.healed;
        float slice = this.isExpired()
                ? owed
                : this.relationDebt * (worn / Math.abs(this.initialWeight));

        // Only ever towards zero, and never past it: a repaired-then-decayed entry must not end up
        // paying back more relationship than the blow itself cost.
        slice = Math.copySign(Math.min(Math.abs(slice), Math.abs(owed)), this.relationDebt);
        this.healed += slice;
        return -slice;
    }

    /** The relationship this event charged, signed like its weight. 0 when its type never heals. */
    public float getRelationDebt() {
        return this.relationDebt;
    }

    /** How much of {@link #getRelationDebt()} the companion has already let go of. */
    public float getHealed() {
        return this.healed;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString(TAG_TYPE, this.type.getKey());
        tag.putLong(TAG_TIMESTAMP, this.timestamp);
        tag.putFloat(TAG_INITIAL_WEIGHT, this.initialWeight);
        tag.putFloat(TAG_WEIGHT, this.weight);
        if (!this.subject.isEmpty()) {
            tag.putString(TAG_SUBJECT, this.subject);
        }
        if (this.relationDebt != 0.0F) {
            tag.putFloat(TAG_RELATION_DEBT, this.relationDebt);
            tag.putFloat(TAG_HEALED, this.healed);
        }
        return tag;
    }

    /** Reads back an entry, or null when the tag names a type this version no longer knows. */
    public static MemoryEntry load(CompoundTag tag) {
        MemoryType type = MemoryType.byKey(tag.getString(TAG_TYPE));
        if (type == null) {
            return null;
        }

        float initialWeight = clamp(tag.getFloat(TAG_INITIAL_WEIGHT));
        // An old save has no Subject key at all, and getString answers "" for one that is missing.
        return new MemoryEntry(type, tag.getLong(TAG_TIMESTAMP), initialWeight,
                clamp(tag.getFloat(TAG_WEIGHT)), tag.getString(TAG_SUBJECT),
                loadDebt(tag, type, initialWeight), tag.getFloat(TAG_HEALED));
    }

    /**
     * The debt of a saved entry. A save written before this existed carries no key, and the debt is
     * worked out from the weight instead — so the scars already standing in a world from before the
     * update heal too, rather than being the one generation of blows that never wears off.
     */
    private static float loadDebt(CompoundTag tag, MemoryType type, float initialWeight) {
        return tag.contains(TAG_RELATION_DEBT)
                ? tag.getFloat(TAG_RELATION_DEBT)
                : debtFor(type, initialWeight);
    }

    public static float clamp(float weight) {
        return Math.max(MIN_WEIGHT, Math.min(MAX_WEIGHT, weight));
    }
}
