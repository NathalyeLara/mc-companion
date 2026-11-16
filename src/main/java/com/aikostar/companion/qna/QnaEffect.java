package com.aikostar.companion.qna;

/**
 * The behaviour a Q&amp;A question triggers on top of its spoken answer.
 *
 * <p>{@link QnaEffects#apply} is what reads this, and it is the single place any of these turn into
 * something the Jester does. Everything else — the goal tree, the NBT, the synced flags, the
 * animations — hangs off {@link com.aikostar.companion.entity.CompanionEntity}, behind the four
 * setters that class exposes.
 *
 * <p>Two callers, one path: the bond screen, through
 * {@link com.aikostar.companion.network.AskQuestionPacket}, and {@code /companion qna} for testing.
 * Both answer, pay the bond and apply the effect the same way, and the screen is the one a player
 * ever sees.
 *
 * <p>The effect rides <em>alongside</em> the line and never replaces it. Asking <i>"Sit down"</i> a
 * fifth time still walks the chain and still answers <i>"Still sitting."</i>; what changes is that
 * the order was already given and applying it again does nothing. The states are idempotent on
 * purpose — {@link #DEFEND_MODE} being the one that also carries something that is not a state.
 */
public enum QnaEffect {
    /** No behaviour: the question only speaks. Fourteen of the nineteen. */
    NONE,
    /**
     * {@code do_something_cool} — the five-second performance, from {@link
     * com.aikostar.companion.bond.BondTier#MID} up and on the first ask only. The {@code low}
     * answers are refusals, and the chain is the Jester declining an encore.
     */
    PERFORM,
    /** {@code come_to_me} — walk to the owner, standing up first if he was sitting. */
    COME,
    /**
     * {@code save_me} — enter the aggressive mode <em>and</em> throw the special attack: the
     * {@link com.aikostar.companion.entity.HelpStrike} that drops the monsters already on top of
     * whoever asked. The mode is the state that lasts, the strike is the panic button, and this is
     * the one effect that still does something when it is asked for a second time.
     */
    DEFEND_MODE,
    /** {@code sit_down} — stay put and wait instead of following. */
    SIT,
    /** {@code calm_down} — leave the aggressive mode. */
    CALM
}
