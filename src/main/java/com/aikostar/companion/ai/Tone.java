package com.aikostar.companion.ai;

/**
 * The three tones the player can answer a companion's line in.
 *
 * <p>The model labels each option by tone instead of numbering it, and that is the whole point:
 * phase 2 shuffles the order the options are shown in, so the number the player clicks says
 * nothing about which one they picked. The tone travels with the option and survives the shuffle.
 */
public enum Tone {
    POSITIVO("RESPOSTA_POSITIVA", "warm and receptive"),
    NEUTRO("RESPOSTA_NEUTRA", "plain and non-committal"),
    NEGATIVO("RESPOSTA_NEGATIVA", "dismissive or annoyed");

    private final String label;
    private final String promptName;

    Tone(String label, String promptName) {
        this.label = label;
        this.promptName = promptName;
    }

    /** The label the model writes this option under, as spelled out in the prompt. */
    public String getLabel() {
        return this.label;
    }

    /**
     * How the tone is described back to the model on the reaction call. In words, like everything
     * else that reaches the prompt: the model is told the answer was "dismissive or annoyed", never
     * that it was tone number three.
     *
     * <p>It is only ever the label the option was <em>written</em> under. Whether the line actually
     * landed that way is the model's to judge — a warm answer can still be condescending, and
     * letting it say so is the whole reason the deltas are not a fixed table.
     */
    public String getPromptName() {
        return this.promptName;
    }
}
