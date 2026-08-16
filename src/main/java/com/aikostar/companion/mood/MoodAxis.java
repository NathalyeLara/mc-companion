package com.aikostar.companion.mood;

/**
 * The 13 mood markers. Twelve volatile axes plus Relationship, which is only moved by
 * memorable events (never by chat replies or tick decay).
 *
 * <p>Every axis lives on a 0-100 scale and rests at its own baseline: bonding axes rest
 * around 50 (neutral), negative ones rest at 0.
 */
public enum MoodAxis {
    AFETO("afeto", "affection", 50.0F, 0.2F, true),
    CONFIANCA("confianca", "trust", 50.0F, 0.1F, true),
    IRRITACAO("irritacao", "irritation", 0.0F, 2.0F, true),
    RAIVA("raiva", "anger", 0.0F, 3.0F, true),
    MEDO("medo", "fear", 0.0F, 2.0F, false),
    TRISTEZA("tristeza", "sadness", 0.0F, 0.5F, true),
    FELICIDADE("felicidade", "happiness", 50.0F, 1.0F, true),
    ANSIEDADE("ansiedade", "anxiety", 0.0F, 1.5F, false),
    TEDIO("tedio", "boredom", 0.0F, 0.5F, false),
    CURIOSIDADE("curiosidade", "curiosity", 0.0F, 1.0F, false),
    FRUSTRACAO("frustracao", "frustration", 0.0F, 1.0F, true),
    RESSENTIMENTO("ressentimento", "resentment", 0.0F, 0.1F, true),
    /** Relationship: high inertia, moved only by the memory log, so it never decays on tick. */
    RELACAO("relacao", "relationship", 0.0F, 0.0F, false);

    /** Lowercase ASCII id, used as the NBT/config key. */
    private final String key;
    /** English name, used when describing the axis to the language model. */
    private final String promptName;
    private final float baseline;
    private final float defaultDecayPerMinute;
    private final boolean social;

    MoodAxis(String key, String promptName, float baseline, float defaultDecayPerMinute, boolean social) {
        this.key = key;
        this.promptName = promptName;
        this.baseline = baseline;
        this.defaultDecayPerMinute = defaultDecayPerMinute;
        this.social = social;
    }

    public String getKey() {
        return this.key;
    }

    public String getPromptName() {
        return this.promptName;
    }

    /**
     * Whether the language model is allowed to move this axis in its reply. The other axes
     * (fear, anxiety, boredom, curiosity, relationship) only move on game triggers — the model
     * never sees enough of the world to justify them.
     */
    public boolean isSocial() {
        return this.social;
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
