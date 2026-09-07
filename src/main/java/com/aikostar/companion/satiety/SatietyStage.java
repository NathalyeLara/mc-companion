package com.aikostar.companion.satiety;

import com.aikostar.companion.Config;

/**
 * The three bands of the satiety meter, decided by the two thresholds in {@link Config}.
 *
 * <p>Each stage carries the names its consumers need — the one that goes into the model prompt
 * and the written pool it speaks out of — for the same reason
 * {@link com.aikostar.companion.mood.MoodAxis} carries its own prompt name: nobody downstream
 * should have to keep a parallel table in sync with this enum.
 */
public enum SatietyStage {
    /** Full: no prompt block, no hunger lines, food is refused. */
    SACIADO("saciado", null, null),
    COM_FOME("com fome", "getting hungry", "hungry"),
    FAMINTO("faminto", "painfully hungry", "starving");

    private final String label;
    private final String promptName;
    private final String poolName;

    SatietyStage(String label, String promptName, String poolName) {
        this.label = label;
        this.promptName = promptName;
        this.poolName = poolName;
    }

    /** Short name for the debug readout. */
    public String getLabel() {
        return this.label;
    }

    /** How the stage is described to the language model, or null while it is not worth saying. */
    public String getPromptName() {
        return this.promptName;
    }

    /** The written line pool for this stage, or null while there is nothing to complain about. */
    public String getPoolName() {
        return this.poolName;
    }

    /** Whether hunger is worth mentioning at all — false only while full. */
    public boolean isHungry() {
        return this != SACIADO;
    }

    /** The stage a raw 0-100 value falls in, read off the configured thresholds. */
    public static SatietyStage of(float value) {
        if (value < Config.satietyStarvingThreshold) {
            return FAMINTO;
        }
        return value < Config.satietyHungryThreshold ? COM_FOME : SACIADO;
    }
}
