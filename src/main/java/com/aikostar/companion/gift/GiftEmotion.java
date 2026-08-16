package com.aikostar.companion.gift;

import com.aikostar.companion.Config;
import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;

/**
 * The emotions the gift table in {@code planos/itens.md} is written in, mapped onto the 12
 * volatile {@link MoodAxis} markers. No gift ever invents an axis of its own — the six emotions
 * the table uses that are not axes (Diversão, Excitação, Ego, Nojo, Desconfiança, Neutralidade)
 * are folded into existing ones here, as decided in {@code especificacao.md}.
 *
 * <p>Table points are on the 1-5 scale of the original document; they are multiplied by
 * {@link Config#memoryGiftMoodScale} to reach the 0-100 scale the axes live on.
 */
public enum GiftEmotion {
    /** Diversão → Felicidade. */
    DIVERSAO("amusement") {
        @Override
        void apply(MoodState mood, float points) {
            mood.add(MoodAxis.FELICIDADE, points);
        }
    },
    /** Excitação → Felicidade + Curiosidade. */
    EXCITACAO("excitement") {
        @Override
        void apply(MoodState mood, float points) {
            mood.add(MoodAxis.FELICIDADE, points);
            mood.add(MoodAxis.CURIOSIDADE, points);
        }
    },
    /** Ego → Confiança (being recognised makes him surer of himself). */
    EGO("pride") {
        @Override
        void apply(MoodState mood, float points) {
            mood.add(MoodAxis.CONFIANCA, points);
        }
    },
    /** Nojo → Irritação. */
    NOJO("disgust") {
        @Override
        void apply(MoodState mood, float points) {
            mood.add(MoodAxis.IRRITACAO, points);
        }
    },
    /** Desconfiança → Ressentimento, and the same amount off Confiança. */
    DESCONFIANCA("distrust") {
        @Override
        void apply(MoodState mood, float points) {
            mood.add(MoodAxis.RESSENTIMENTO, points);
            mood.add(MoodAxis.CONFIANCA, -points);
        }
    },
    /** Neutralidade → nothing at all; the gift only leaves its memory. */
    NEUTRALIDADE("indifference") {
        @Override
        void apply(MoodState mood, float points) {
        }

        @Override
        public boolean movesMood() {
            return false;
        }
    },
    FELICIDADE("happiness", MoodAxis.FELICIDADE),
    CURIOSIDADE("curiosity", MoodAxis.CURIOSIDADE),
    IRRITACAO("irritation", MoodAxis.IRRITACAO),
    TEDIO("boredom", MoodAxis.TEDIO),
    MEDO("fear", MoodAxis.MEDO),
    RAIVA("anger", MoodAxis.RAIVA);

    /** English name, used when describing the emotion to the language model. */
    private final String promptName;
    private final MoodAxis axis;

    GiftEmotion(String promptName) {
        this(promptName, null);
    }

    GiftEmotion(String promptName, MoodAxis axis) {
        this.promptName = promptName;
        this.axis = axis;
    }

    public String getPromptName() {
        return this.promptName;
    }

    /** Whether this emotion actually moves an axis; only Neutralidade does not. */
    public boolean movesMood() {
        return true;
    }

    /** Applies {@code points} table points of this emotion, already scaled to the axis range. */
    void apply(MoodState mood, float points) {
        mood.add(this.axis, points);
    }

    /** Moves every axis this emotion touches by {@code points} table points. */
    public void applyTo(MoodState mood, float points) {
        this.apply(mood, points * Config.memoryGiftMoodScale);
    }
}
