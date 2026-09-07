package com.aikostar.companion.memory;

/**
 * The kinds of memorable event the companion keeps in its {@link MemoryLog}.
 *
 * <p>Each type fades at its own pace: a gift is pleasant but forgettable, being attacked by the
 * owner sticks around far longer.
 */
public enum MemoryType {
    /** Owner handed the companion an item (see the gift table in `planos/itens.md`). */
    PRESENTE("presente", 0.05F, "a gift your owner gave you", "the %s your owner gave you", false),
    /** Companion was defended by its owner, or got hurt fighting at its side. */
    PROTECAO("protecao", 0.02F, "your owner standing up for you in a fight", null, false),
    /** Owner damaged the companion. */
    ATAQUE("ataque", 0.01F, "your owner hurting you", null, true),
    /** Owner stayed away (or offline) for a long stretch while the companion waited. */
    ABANDONO("abandono", 0.02F, "being left on your own for a long stretch", null, false),
    /** Owner spent a long uninterrupted stretch near the companion. */
    CONVIVENCIA("convivencia", 0.05F, "a long stretch of your owner's company", null, false);

    /** Lowercase ASCII id, used as the NBT key. */
    private final String key;
    private final float decayPerMinute;
    private final String promptName;
    private final String subjectPromptName;
    private final boolean heals;

    MemoryType(String key, float decayPerMinute, String promptName, String subjectPromptName,
               boolean heals) {
        this.key = key;
        this.decayPerMinute = decayPerMinute;
        this.promptName = promptName;
        this.subjectPromptName = subjectPromptName;
        this.heals = heals;
    }

    public String getKey() {
        return this.key;
    }

    /** How this kind of memory is described to the model, as a noun phrase in plain English. */
    public String getPromptName() {
        return this.promptName;
    }

    /**
     * The same, naming what the memory was about when it knows: "the apple your owner gave you"
     * rather than "a gift your owner gave you".
     *
     * <p>The type carries the sentence rather than the caller assembling it, the same way
     * {@link com.aikostar.companion.speech.SpeechEventType} carries its label prefix — otherwise
     * whoever reads memories has to keep a parallel table of how each kind is phrased.
     *
     * <p>Only gifts have a mould with a slot in it. The rest keep the sentence they always had:
     * being hurt or being left alone has no noun to name, and inventing one would say less, not more.
     */
    public String getPromptName(String subject) {
        if (subject == null || subject.isEmpty() || this.subjectPromptName == null) {
            return this.promptName;
        }
        return String.format(this.subjectPromptName, subject.toLowerCase(java.util.Locale.ROOT));
    }

    /**
     * Whether the relationship this kind of event moved is given back as the memory fades.
     *
     * <p>{@link com.aikostar.companion.mood.MoodAxis#RELACAO} has no decay of its own — it is the
     * one axis that only the memory log moves — so without this every blow the owner ever landed
     * would still weigh on the relationship long after the companion stopped being able to name a
     * single one of them.
     *
     * <p>Only the attack heals, and that asymmetry is the point: what the owner built stays built,
     * what they broke can be outlived. A gift whose relationship were handed back on expiry would
     * make the whole log a treadmill, and {@link com.aikostar.companion.speech.Acquaintance} — which
     * latches on the relationship crossing a threshold — would never latch at all.
     */
    public boolean heals() {
        return this.heals;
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
