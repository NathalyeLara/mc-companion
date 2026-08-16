package com.aikostar.companion.memory;

/**
 * The kinds of memorable event the companion keeps in its {@link MemoryLog}.
 *
 * <p>Each type fades at its own pace: a gift is pleasant but forgettable, being attacked by the
 * owner sticks around far longer.
 */
public enum MemoryType {
    /** Owner handed the companion an item (see the gift table in `planos/itens.md`). */
    PRESENTE("presente", 0.05F),
    /** Companion was defended by its owner, or got hurt fighting at its side. */
    PROTECAO("protecao", 0.02F),
    /** Owner damaged the companion. */
    ATAQUE("ataque", 0.01F),
    /** Owner stayed away (or offline) for a long stretch while the companion waited. */
    ABANDONO("abandono", 0.02F),
    /** Owner spent a long uninterrupted stretch near the companion. */
    CONVIVENCIA("convivencia", 0.05F);

    /** Lowercase ASCII id, used as the NBT key. */
    private final String key;
    private final float decayPerMinute;

    MemoryType(String key, float decayPerMinute) {
        this.key = key;
        this.decayPerMinute = decayPerMinute;
    }

    public String getKey() {
        return this.key;
    }

    /** Weight points this type loses per in-game minute. */
    public float getDecayPerMinute() {
        return this.decayPerMinute;
    }

    /** Weight points lost per tick, i.e. the per-minute rate spread over 1200 ticks. */
    public float getDecayPerTick() {
        return this.decayPerMinute / 1200.0F;
    }

    public static MemoryType byKey(String key) {
        for (MemoryType type : values()) {
            if (type.key.equals(key)) {
                return type;
            }
        }
        return null;
    }
}
