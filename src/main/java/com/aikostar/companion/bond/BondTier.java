package com.aikostar.companion.bond;

/**
 * The four bands of the bond meter, decided by fixed thresholds on the 0-{@link Bond#MAX} scale.
 *
 * <p>The tier is the only thing the player feels in practice: it picks which block of written
 * answers the Q&amp;A menu speaks out of, and it is what the bond bar names on screen. The raw
 * number alone says nothing about what changed in the conversation.
 *
 * <p>Each tier carries the names its consumers need, for the same reason
 * {@link com.aikostar.companion.mood.MoodAxis} carries its own prompt name: nobody downstream
 * should keep a parallel table in sync with this enum. In particular {@link #getKey()} is the
 * datapack key of the tier inside {@code data/companion/qna/&lt;id&gt;.json} — the lowercase name —
 * so the loader never has to spell {@code name().toLowerCase()} in the right place by accident.
 */
public enum BondTier {
    /** 0-149. The hostile end: "Why do you care?", "I'm not your pet." */
    LOW(0),
    /** 150-449. */
    MID(150),
    /** 450-849. The cut where the bond-high lines of a chain start being spoken. */
    HIGH(450),
    /** 850-1000. The end of the journey. */
    MAX(850);

    /** Lowest bond value that still falls in this tier. */
    private final int min;

    BondTier(int min) {
        this.min = min;
    }

    /** Lowest bond value in this tier — {@code LOW} starts at 0, {@code MAX} at 850. */
    public int getMin() {
        return this.min;
    }

    /** Datapack key of this tier: the lowercase name, i.e. {@code low}/{@code mid}/{@code high}/{@code max}. */
    public String getKey() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    /** Translation key of the label shown next to the bond bar. */
    public String getTranslationKey() {
        return "gui.companion.bond.tier." + getKey();
    }

    /**
     * Whether this counts as a high bond, which is exactly {@code HIGH} and {@code MAX}.
     *
     * <p>The specification uses this one cut for the bond-high lines at the end of a repetition
     * chain, and it deserves a name instead of an {@code ordinal() >= 2} scattered around.
     */
    public boolean isHighBond() {
        return this == HIGH || this == MAX;
    }

    /** The highest tier whose {@link #getMin() min} the given bond reaches. */
    public static BondTier of(int bond) {
        BondTier tier = LOW;
        for (BondTier candidate : values()) {
            if (bond >= candidate.min) {
                tier = candidate;
            }
        }
        return tier;
    }
}
