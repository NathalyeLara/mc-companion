package com.aikostar.companion.speech;

/**
 * The kinds of world event that may make the companion speak up on its own.
 *
 * <p>Each carries the opening of the short label that goes into the prompt history, so a
 * {@link SpeechEvent} only has to name its subject ({@code "ferro"}, {@code "deserto"}) and the
 * type supplies the verb.
 *
 * <p>Not all of them ever reach the model as something to react to. The last three are occasions the
 * written pools answer out of the companion's own mouth ({@link WeaponSpeech}, {@link DeathSpeech},
 * {@link AttackSpeech}); they are filed straight into {@link CompanionEventLog#record} so that the
 * model, next time it does speak, knows they happened. What it never sees is the written line itself.
 */
public enum SpeechEventType {
    /** Owner handed the companion an item. */
    PRESENTE("presente", "ganhou"),
    /** The companion walked into a biome and stayed there long enough for it to count. */
    BIOMA("bioma", "entrou no"),
    /** The companion is standing inside a world-generated structure. */
    ESTRUTURA("estrutura", "entrou em"),
    /** The owner drew a weapon in front of the companion. */
    ARMA("arma", "viu o dono sacar"),
    /** The owner died where the companion could see it. */
    MORTE("morte", "viu a morte do"),
    /** The owner hit the companion. */
    ATAQUE("ataque", "apanhou do");

    /** Lowercase ASCII id, stable across renames of the constant. */
    private final String key;
    private final String labelPrefix;

    SpeechEventType(String key, String labelPrefix) {
        this.key = key;
        this.labelPrefix = labelPrefix;
    }

    public String getKey() {
        return this.key;
    }

    /** The verb that opens a short label of this type, e.g. {@code "ganhou"} + {@code "ferro"}. */
    public String getLabelPrefix() {
        return this.labelPrefix;
    }

    public static SpeechEventType byKey(String key) {
        for (SpeechEventType type : values()) {
            if (type.key.equals(key)) {
                return type;
            }
        }
        return null;
    }
}
