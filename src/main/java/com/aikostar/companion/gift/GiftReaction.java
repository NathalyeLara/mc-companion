package com.aikostar.companion.gift;

import com.aikostar.companion.mood.MoodState;

import java.util.List;

/**
 * How the companion takes one gift: the weight of the memory it leaves (-5 to +5) and the
 * emotions it stirs, straight out of the table in {@code planos/itens.md}.
 */
public record GiftReaction(float weight, List<Feeling> feelings) {
    /** One line of the "Emoção afetada" column: an emotion and its 1-5 intensity. */
    public record Feeling(GiftEmotion emotion, float points) {
    }

    /** A gift that lands with a weight but no particular emotion. */
    public static GiftReaction of(float weight) {
        return new GiftReaction(weight, List.of());
    }

    public static GiftReaction of(float weight, GiftEmotion emotion, float points) {
        return new GiftReaction(weight, List.of(new Feeling(emotion, points)));
    }

    /** A gift that pulls in two directions at once, like the wither rose (fear and irritation). */
    public static GiftReaction of(float weight, GiftEmotion first, float firstPoints,
                                  GiftEmotion second, float secondPoints) {
        return new GiftReaction(weight,
                List.of(new Feeling(first, firstPoints), new Feeling(second, secondPoints)));
    }

    /** Whether this is a gift the companion enjoyed receiving. */
    public boolean isPositive() {
        return this.weight > 0.0F;
    }

    /** Whether this is a gift the companion took badly. */
    public boolean isNegative() {
        return this.weight < 0.0F;
    }

    /** Moves every axis this reaction touches. */
    public void applyTo(MoodState mood) {
        for (Feeling feeling : this.feelings) {
            feeling.emotion().applyTo(mood, feeling.points());
        }
    }
}
