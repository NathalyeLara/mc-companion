package com.aikostar.companion.mood;

/**
 * The 13 mood markers. Twelve volatile axes plus Relationship, which is only moved by
 * memorable events (never by chat replies or tick decay).
 *
 * <p>Every axis lives on a 0-100 scale and rests at its own baseline: bonding axes rest
 * around 50 (neutral), negative ones rest at 0.
 */
public enum MoodAxis {
    AFETO("afeto", 50.0F, 0.2F),
    CONFIANCA("confianca", 50.0F, 0.1F),
    IRRITACAO("irritacao", 0.0F, 2.0F),
    RAIVA("raiva", 0.0F, 3.0F),
    MEDO("medo", 0.0F, 2.0F),
    TRISTEZA("tristeza", 0.0F, 0.5F),
    FELICIDADE("felicidade", 50.0F, 1.0F),
    ANSIEDADE("ansiedade", 0.0F, 1.5F),
    TEDIO("tedio", 0.0F, 0.5F),
    CURIOSIDADE("curiosidade", 0.0F, 1.0F),
    FRUSTRACAO("frustracao", 0.0F, 1.0F),
    RESSENTIMENTO("ressentimento", 0.0F, 0.1F),
    /** Relationship: high inertia, moved only by the memory log, so it never decays on tick. */
    RELACAO("relacao", 0.0F, 0.0F);

    /** Lowercase ASCII id, used as the NBT/config key. */
    private final String key;
    private final float baseline;
    private final float defaultDecayPerMinute;

    MoodAxis(String key, float baseline, float defaultDecayPerMinute) {
        this.key = key;
        this.baseline = baseline;
        this.defaultDecayPerMinute = defaultDecayPerMinute;
    }

    public String getKey() {
        return this.key;
    }

    /** Value this axis drifts back to while nothing pushes it. */
    public float getBaseline() {
        return this.baseline;
    }

    /** Default points moved towards the baseline per in-game minute, overridable in the config. */
    public float getDefaultDecayPerMinute() {
        return this.defaultDecayPerMinute;
    }

    /** Points moved per tick, i.e. the per-minute rate spread over 1200 ticks. */
    public float getDefaultDecayPerTick() {
        return this.defaultDecayPerMinute / 1200.0F;
    }

    public static MoodAxis byKey(String key) {
        for (MoodAxis axis : values()) {
            if (axis.key.equals(key)) {
                return axis;
            }
        }
        return null;
    }
}
