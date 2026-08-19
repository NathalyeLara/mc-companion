package com.aikostar.companion.speech;

import com.aikostar.companion.Config;

/**
 * A line the companion just spoke and is now waiting to be answered.
 *
 * <p>The answer is whatever the player types into the chat — there is nothing to pick from and
 * nothing to map back, so all this has to hold is what the second call needs as context: the line
 * itself and the event behind it.
 *
 * <p>It is short-lived and never persisted. A dialogue that survived a restart would be waiting on
 * an answer to a moment that is long gone.
 */
public final class Dialogue {
    /** The event that made the companion speak, kept as context for the reply call. */
    private final SpeechEvent event;

    /** What the companion said, likewise kept as context for the reply call. */
    private final String fala;

    /** Game time the line landed, which is what the deadline counts from. */
    private final long openedAt;

    private Dialogue(SpeechEvent event, String fala, long openedAt) {
        this.event = event;
        this.fala = fala;
        this.openedAt = openedAt;
    }

    /**
     * Opens a dialogue over the line the companion just spoke.
     *
     * @param now the current game time, from which the deadline runs
     */
    public static Dialogue open(SpeechEvent event, String fala, long now) {
        return new Dialogue(event, fala, now);
    }

    /** The line the companion spoke to open this dialogue. */
    public String fala() {
        return this.fala;
    }

    /** What happened in the world to make it speak. */
    public SpeechEvent event() {
        return this.event;
    }

    /**
     * Whether the deadline has run out on this dialogue.
     *
     * <p>A game time earlier than the opening stamp is treated as expired rather than as an
     * indefinite dialogue: it means the clock moved backwards under us (a world restored from a
     * backup), and a dialogue that never dies is the worse of the two failures.
     */
    public boolean isExpired(long now) {
        return now - this.openedAt >= Config.dialogueTimeoutTicks || now < this.openedAt;
    }
}
