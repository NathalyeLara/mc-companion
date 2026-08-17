package com.aikostar.companion.speech;

import com.aikostar.companion.ai.CompanionReply;
import com.aikostar.companion.ai.MoodPrompt;
import com.aikostar.companion.ai.OpenRouterClient;
import com.aikostar.companion.ai.SpeechContext;
import com.aikostar.companion.ai.SpeechLanguage;
import com.aikostar.companion.ai.SpeechResponse;
import com.aikostar.companion.entity.CompanionEntity;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;

import java.util.UUID;

/**
 * The other half of {@link CompanionEventLog#offer}: an event that survived every gate becomes a
 * prompt, a call, and a line in the owner's chat.
 *
 * <p>Nothing here ever reaches the player with a failure. A trigger is not a question anybody
 * asked — the owner walked into a jungle, they did not request a line — so a dead network, a
 * missing key or an answer that comes home to a companion nobody is around to hear all end the
 * same way: a log entry and silence. The chat noise of an automatic system apologising for itself
 * is worse than the companion simply not commenting.
 *
 * <p>The one thing that must happen on every single path is
 * {@link CompanionEventLog#callFinished()}. An in-flight flag left standing mutes the companion
 * for the rest of the session, so it is cleared before anything that could bail out.
 */
public final class CompanionSpeech {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Who the line is attributed to in chat. */
    private static final String SPEAKER = "<Jester> ";

    /** The hidden command a clicked option runs, with the displayed number appended. */
    private static final String REPLY_COMMAND = "/companion reply ";

    /**
     * The user turn of the call. Everything the model needs is in the system prompt; this only
     * has to be a turn that hands it the floor, since the API expects one.
     */
    private static final String CUE = "Say your line now, in the format above.";

    /** The same, for the reaction: the context block already holds what is being reacted to. */
    private static final String REACT_CUE = "React to what they said now, in the format above.";

    private CompanionSpeech() {
    }

    /**
     * Fires the AI call for {@code event} and delivers what comes back to the owner's chat.
     * Only ever called with an event {@link CompanionEventLog#offer} has already accepted — the
     * gates and the quota are its business, not this one's.
     *
     * <p>Server thread only.
     */
    public static void fire(CompanionEntity companion, SpeechEvent event) {
        MinecraftServer server = companion.level().getServer();
        LivingEntity owner = companion.getOwner();
        if (server == null || !(owner instanceof ServerPlayer player)) {
            LOGGER.debug("Dropping companion speech: no server-side owner to speak to");
            companion.getEventLog().callFinished();
            return;
        }

        String context = SpeechContext.build(companion, event);
        if (context == null) {
            LOGGER.debug("Dropping companion speech: owner left between the trigger and the call");
            companion.getEventLog().callFinished();
            return;
        }

        String prompt = MoodPrompt.buildSpeech(companion.getMood(), context,
                SpeechLanguage.of(player), player.getGameProfile().getName());
        LOGGER.debug("Companion speech prompt:\n{}", prompt);

        UUID ownerId = player.getUUID();
        // The answer lands on one of the HttpClient's threads, which must never touch entity
        // state — everything below the send goes back through the server thread.
        OpenRouterClient.speak(prompt, CUE).whenComplete((response, error) ->
                server.execute(() -> deliver(companion, event, ownerId, response, error)));
    }

    /**
     * Fires the second call: the companion reacting to the option its owner just clicked, and the
     * mood moving with it. Called from {@code /companion reply} with the dialogue already taken off
     * the table, so a second click on the same line cannot open a second call.
     *
     * <p>Everything the first call is careful about applies here unchanged — one call in flight per
     * companion, failures only in the log, a late answer dropped — with one addition: this is where
     * the exchange finally reaches the mood. No further options are offered. The exchange ends on
     * the companion's reply and the world moves on; a chain of answers is out of scope, and a
     * dialogue that never closes would keep the companion from ever reacting to the world again.
     *
     * <p>Server thread only.
     */
    public static void react(CompanionEntity companion, ServerPlayer player, Dialogue dialogue,
                             Dialogue.Option option) {
        MinecraftServer server = companion.level().getServer();
        if (server == null) {
            LOGGER.debug("Dropping companion reaction: no server to answer on");
            return;
        }

        String context = SpeechContext.buildReaction(companion, dialogue, option);
        if (context == null) {
            LOGGER.debug("Dropping companion reaction: the owner is no longer near the companion");
            return;
        }

        String prompt = MoodPrompt.buildReaction(companion.getMood(), context, SpeechLanguage.of(player));
        LOGGER.debug("Companion reaction prompt:\n{}", prompt);

        UUID ownerId = player.getUUID();
        companion.getEventLog().callStarted();
        OpenRouterClient.react(prompt, REACT_CUE).whenComplete((reply, error) ->
                server.execute(() -> deliverReaction(companion, ownerId, reply, error)));
    }

    /**
     * Speaks the reaction and moves the mood by whatever the model reported.
     *
     * <p>The deltas are applied before the owner is looked for, and are the one thing here that
     * survives the owner walking off: the mood belongs to the companion, and what its owner said
     * landed on it whether or not there is still somebody in range to hear the answer to it. The
     * spoken line, which is chat, does not survive it.
     *
     * <p>An answer with no deltas — no block at all, or one nothing could be read out of — is
     * spoken and changes nothing. That is the deal the design took when it let the model judge the
     * exchange instead of reading a table off the tone.
     */
    private static void deliverReaction(CompanionEntity companion, UUID ownerId,
                                        CompanionReply reply, Throwable error) {
        companion.getEventLog().callFinished();

        if (error != null) {
            LOGGER.warn("Companion did not react: {}", OpenRouterClient.reason(error));
            return;
        }
        if (reply == null || reply.speech().isBlank()) {
            LOGGER.warn("Companion did not react: the model answered with nothing to say");
            return;
        }
        if (!companion.isAlive() || companion.isRemoved()) {
            LOGGER.debug("Dropping companion reaction: the companion is gone by now");
            return;
        }

        if (reply.deltas().isEmpty()) {
            LOGGER.info("Companion reaction moved no mood axis");
        } else {
            LOGGER.info("Companion reaction deltas: {}", reply.deltas());
            reply.applyTo(companion.getMood());
        }

        LivingEntity owner = companion.getOwner();
        if (!(owner instanceof ServerPlayer player) || !ownerId.equals(player.getUUID())) {
            LOGGER.debug("Dropping companion reaction: the owner is no longer there to read it");
            return;
        }
        player.sendSystemMessage(line(reply.speech()));
        companion.getEventLog().armSilenceFloor();
    }

    /** Puts the line in the owner's chat, or works out why it should be dropped in silence. */
    private static void deliver(CompanionEntity companion, SpeechEvent event, UUID ownerId,
                                SpeechResponse response, Throwable error) {
        companion.getEventLog().callFinished();

        if (error != null) {
            LOGGER.warn("Companion stayed silent: {}", OpenRouterClient.reason(error));
            return;
        }
        if (response == null || response.fala().isBlank()) {
            LOGGER.warn("Companion stayed silent: the model answered with nothing to say");
            return;
        }
        if (!companion.isAlive() || companion.isRemoved()) {
            LOGGER.debug("Dropping companion speech: the companion is gone by now");
            return;
        }

        // Resolved again rather than captured: between the call going out and coming back the
        // owner may have logged off, changed dimension, or died and respawned as a new entity.
        LivingEntity owner = companion.getOwner();
        if (!(owner instanceof ServerPlayer player) || !ownerId.equals(player.getUUID())) {
            LOGGER.debug("Dropping companion speech: the owner is no longer there to read it");
            return;
        }

        player.sendSystemMessage(line(response.fala()));
        // The stamp is armed here, where the line actually lands, and not when the trigger was
        // accepted: a call can sit in the air for seconds, and a floor that started before it went
        // out would already be half spent by the time anybody read the line.
        companion.getEventLog().armSilenceFloor();
        offer(companion, event, player, response);
    }

    /**
     * Puts the answers under the line, each one a click away, and leaves the companion waiting on
     * one of them.
     *
     * <p>A response the parser got no options out of simply ends here: the companion said its piece
     * and the world moves on, which is exactly how every line behaved through phase 1. Anything the
     * parser did recover is offered, even if it is only one or two of the three — a model that
     * skipped a label should cost the player a narrower choice, not the whole exchange.
     *
     * <p>The clock on the dialogue starts here, at the tick the options reach the chat, rather than
     * at the trigger: the player cannot be held to a deadline that was already running while the
     * call was in the air.
     */
    private static void offer(CompanionEntity companion, SpeechEvent event, ServerPlayer player,
                              SpeechResponse response) {
        Dialogue dialogue = Dialogue.open(
                event, response, companion.level().getRandom(), companion.level().getGameTime());
        if (dialogue.isEmpty()) {
            companion.setDialogue(null);
            return;
        }

        companion.setDialogue(dialogue);
        String speaker = player.getGameProfile().getName();
        for (int i = 0; i < dialogue.shown().size(); i++) {
            player.sendSystemMessage(option(i + 1, speaker, dialogue.shown().get(i)));
        }
    }

    /**
     * One answer as a clickable chat line.
     *
     * <p>{@link ClickEvent.Action#RUN_COMMAND} is the whole delivery mechanism: on 1.20.1 it is the
     * one way to get a click back to the server without a client mod or a packet of our own. The
     * number in the command is the number on screen, which after the shuffle says nothing about
     * which tone it stands for — {@link Dialogue} holds that map, and only the server ever sees it.
     *
     * <p>The command runs as whoever clicked, so it is {@code /companion reply} that has to decide
     * whether this player had any business answering. A hover carries the full text, for the
     * occasional option long enough for the chat to cut it off.
     *
     * <p>The owner's own name goes in front of the line, in the same {@code <name>} shape the
     * companion's line uses. Without it the options are just four sentences in a row and read as
     * the companion carrying on talking — answering its own question — which is exactly the
     * confusion the shape is there to kill. The name also needs no translating, unlike a "You:"
     * would.
     */
    private static Component option(int displayed, String speaker, Dialogue.Option option) {
        String text = " [" + displayed + "] <" + speaker + "> " + option.text();
        return Component.literal(text).withStyle(style -> style
                .withColor(ChatFormatting.AQUA)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, REPLY_COMMAND + displayed))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(option.text()))));
    }

    /** One spoken line, as it appears in the owner's chat. */
    public static Component line(String fala) {
        return Component.literal(SPEAKER + fala);
    }

    /**
     * What a click on a dead option gets: an answer in the mod's own voice rather than the red
     * wall of a failed command. A dialogue goes quiet for ordinary reasons — the player read the
     * line, thought about it, and by then the moment had moved on — and that is not an error.
     */
    public static Component expired() {
        return Component.literal("That moment has already passed.").withStyle(ChatFormatting.DARK_GRAY);
    }
}
