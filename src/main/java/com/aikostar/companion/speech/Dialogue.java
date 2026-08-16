package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.ai.SpeechResponse;
import com.aikostar.companion.ai.Tone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import net.minecraft.util.RandomSource;

/**
 * A line the companion just spoke and the answers still on the table for it.
 *
 * <p>The model writes its three options under fixed tone labels and the protocol keeps them in that
 * order; what the player sees is {@link #shown()}, the same options shuffled. The shuffle is the
 * whole reason the options are labelled by tone instead of numbered: otherwise the player learns
 * within an evening that the first line is always the warm one, and the choice stops being a choice.
 *
 * <p>Because the displayed order carries no meaning, the number the player clicks has to be mapped
 * back to a tone somewhere, and that map is this object. It is short-lived and never persisted — a
 * dialogue that survived a restart would be answering a moment that is long gone.
 */
public final class Dialogue {
    /** One answer as it sits in the list: the text the player clicks, and what it counts as. */
    public record Option(Tone tone, String text) {
    }

    /** The event that made the companion speak, kept as context for the reply call. */
    private final SpeechEvent event;

    /** What the companion said, likewise kept as context for the reply call. */
    private final String fala;

    /** The options in display order, so index 1 in the chat is element 0 here. */
    private final List<Option> shown;

    /** Game time the options went up, which is what the deadline counts from. */
    private final long openedAt;

    private Dialogue(SpeechEvent event, String fala, List<Option> shown, long openedAt) {
        this.event = event;
        this.fala = fala;
        this.shown = shown;
        this.openedAt = openedAt;
    }

    /**
     * Opens a dialogue over the options {@code response} came back with, in a fresh random order.
     *
     * <p>Blank options are dropped rather than shown as an empty line, and a response that parsed
     * with fewer than three keeps the ones it has: an incomplete set is still a choice, and the
     * alternative — throwing the whole thing away because the model skipped a label — costs the
     * player a dialogue over a formatting slip. A response with no options at all yields an empty
     * dialogue, which the caller is expected to not open at all.
     *
     * @param now the current game time, from which the deadline runs
     */
    public static Dialogue open(SpeechEvent event, SpeechResponse response, RandomSource random, long now) {
        List<Option> shown = new ArrayList<>(response.options().size());
        for (Map.Entry<Tone, String> option : response.options().entrySet()) {
            if (!option.getValue().isBlank()) {
                shown.add(new Option(option.getKey(), option.getValue()));
            }
        }
        shuffle(shown, random);
        return new Dialogue(event, response.fala(), Collections.unmodifiableList(shown), now);
    }

    /** Fisher-Yates over the level's own random, rather than pulling in a second source of chance. */
    private static void shuffle(List<Option> options, RandomSource random) {
        for (int i = options.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Option swapped = options.get(i);
            options.set(i, options.get(j));
            options.set(j, swapped);
        }
    }

    /**
     * The option behind the number the player clicked, or null when there is nothing behind it.
     *
     * <p>Out of range is not an error worth shouting about: the number reaches here from a command
     * anyone can type, and a stale chat line from an older dialogue looks exactly the same as a
     * typo. Both get the same quiet "that moment has passed" from the caller.
     *
     * @param displayed the 1-based index as it appears in the chat
     */
    public Option option(int displayed) {
        int index = displayed - 1;
        return index >= 0 && index < this.shown.size() ? this.shown.get(index) : null;
    }

    /** The options in the order the player sees them, 1-based in the chat. Never null, may be empty. */
    public List<Option> shown() {
        return this.shown;
    }

    /** The line the companion spoke to open this dialogue. */
    public String fala() {
        return this.fala;
    }

    /** What happened in the world to make it speak. */
    public SpeechEvent event() {
        return this.event;
    }

    public boolean isEmpty() {
        return this.shown.isEmpty();
    }

    /**
     * Whether the deadline has run out on these options.
     *
     * <p>Expiry is silent by design: nothing announces that the moment closed, because a "your time
     * is up" line would advertise a timer the player is better off never thinking about. The options
     * stay in the chat history — there is no taking a sent message back — they just stop answering.
     *
     * <p>A game time earlier than the opening stamp is treated as expired rather than as an
     * indefinite dialogue: it means the clock moved backwards under us (a world restored from a
     * backup), and a dialogue that never dies is the worse of the two failures.
     */
    public boolean isExpired(long now) {
        return now - this.openedAt >= Config.dialogueTimeoutTicks || now < this.openedAt;
    }
}
