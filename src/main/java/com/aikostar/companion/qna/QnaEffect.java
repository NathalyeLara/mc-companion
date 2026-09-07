package com.aikostar.companion.qna;

/**
 * The behaviour a Q&amp;A question is meant to trigger on top of its spoken answer.
 *
 * <p><b>Nothing consumes this enum yet.</b> Every one of these moves the goal tree, needs its own
 * NBT and its own sync for the animation, and {@link #SIT} additionally waits on a sitting pose
 * that does not exist — so they are a task of their own, later. Do not spend half an hour looking
 * for the code that reads it: there is none.
 *
 * <p>The field exists now because which questions get behaviour is a design decision already made,
 * and adding it later would mean touching all nineteen constants of {@link QnaQuestion} again.
 */
public enum QnaEffect {
    /** No behaviour: the question only speaks. Fifteen of the nineteen. */
    NONE,
    /** {@code come_to_me} — walk to the owner. */
    COME,
    /** {@code save_me} — enter the aggressive mode and protect the owner. */
    DEFEND_MODE,
    /** {@code sit_down} — stay put and wait instead of following. */
    SIT,
    /** {@code calm_down} — leave the aggressive mode. */
    CALM
}
