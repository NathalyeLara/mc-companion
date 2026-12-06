package com.aikostar.companion.speech;

import com.aikostar.companion.ai.BodyPrompt;
import com.aikostar.companion.ai.CompanionReply;
import com.aikostar.companion.ai.MoodPrompt;
import com.aikostar.companion.ai.OpenRouterClient;
import com.aikostar.companion.ai.SpeechContext;
import com.aikostar.companion.bond.Bond;
import com.aikostar.companion.credentials.CredentialStore;
import com.aikostar.companion.entity.CompanionEntity;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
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
 * <p>Both calls write in the language the owner picked in the mod's own settings, which the client
 * hands over at login and {@link CredentialStore} holds for as long as they are connected — not in
 * whatever their Minecraft client happens to be set to. The two are separate on purpose: a player
 * can run the game in one language and want the companion in another.
 *
 * <p>The one thing that must happen on every single path is
 * {@link CompanionEventLog#callFinished()}. An in-flight flag left standing mutes the companion
 * for the rest of the session, so it is cleared before anything that could bail out.
 */
public final class CompanionSpeech {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Who the line is attributed to in chat. */
    private static final String SPEAKER = "<Jester> ";

    /** The nudge under a line that is waiting on an answer. See {@link #open}. */
    private static final Component HINT = Component.translatable("message.companion.speech.hint")
            .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);

    /** Said when the answer arrives with the companion too far off to have heard it. */
    private static final Component TOO_FAR =
            Component.translatable("message.companion.speech.too_far")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);

    /** Said when the model gave nothing anybody could speak. See {@link #deliverReaction}. */
    private static final Component NO_ANSWER =
            Component.translatable("message.companion.speech.no_answer")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);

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
            companion.getEventLog().allowRetrySoon();
            return;
        }

        String context = SpeechContext.build(companion, event);
        if (context == null) {
            LOGGER.debug("Dropping companion speech: owner left between the trigger and the call");
            companion.getEventLog().callFinished();
            companion.getEventLog().allowRetrySoon();
            return;
        }

        UUID ownerId = player.getUUID();
        String prompt = MoodPrompt.buildSpeech(companion.getMood(), companion.getPersonality(),
                Bond.tier(player), BodyPrompt.build(companion),
                context, CredentialStore.get(ownerId).speechLanguage());
        LOGGER.debug("Companion speech prompt:\n{}", prompt);

        // The answer lands on one of the HttpClient's threads, which must never touch entity
        // state — everything below the send goes back through the server thread.
        OpenRouterClient.speak(prompt, CUE, ownerId).whenComplete((fala, error) ->
                server.execute(() -> deliver(companion, event, ownerId, fala, error)));
    }

    /**
     * Fires the second call: the companion reacting to what its owner just typed, and the mood
     * moving with it. Called from {@link DialogueChat} with the dialogue already taken off the
     * table, so a second message cannot open a second call.
     *
     * <p>Everything the first call is careful about applies here unchanged — one call in flight per
     * companion, failures only in the log, a late answer dropped — with one addition: this is where
     * the exchange finally reaches the mood. Nothing is left open afterwards. The exchange ends on
     * the companion's reply and the world moves on; a chain of answers is out of scope, and a
     * dialogue that never closes would keep the companion from ever reacting to the world again.
     *
     * <p>Server thread only.
     *
     * @param answer what the player typed, raw — {@link SpeechContext#buildReaction} is what trims
     *               it down to something safe to put in a prompt
     */
    public static void react(CompanionEntity companion, ServerPlayer player, Dialogue dialogue,
                             String answer) {
        MinecraftServer server = companion.level().getServer();
        if (server == null) {
            LOGGER.debug("Dropping companion reaction: no server to answer on");
            return;
        }

        String context = SpeechContext.buildReaction(companion, dialogue, answer);
        if (context == null) {
            LOGGER.debug("Dropping companion reaction: the owner is no longer near the companion");
            // The one failure here that cannot be silent. The player typed, their message was taken
            // out of the chat and echoed back by us, and the dialogue is already closed: with no
            // line at all they are left looking at their own words and nothing else, which reads as
            // the mod having eaten the message. Everything else this class drops was never asked
            // for by anybody.
            player.sendSystemMessage(TOO_FAR);
            return;
        }

        UUID ownerId = player.getUUID();
        String prompt = MoodPrompt.buildReaction(companion.getMood(), companion.getPersonality(),
                Bond.tier(player), BodyPrompt.build(companion),
                context, CredentialStore.get(ownerId).speechLanguage());
        LOGGER.debug("Companion reaction prompt:\n{}", prompt);

        companion.getEventLog().callStarted();
        OpenRouterClient.react(prompt, REACT_CUE, ownerId).whenComplete((reply, error) ->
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
            tellNobodyAnswered(companion, ownerId);
            return;
        }
        if (reply == null || reply.speech().isBlank()) {
            LOGGER.warn("Companion did not react: the model answered with nothing to say");
            tellNobodyAnswered(companion, ownerId);
            return;
        }
        if (!companion.isAlive() || companion.isRemoved()) {
            LOGGER.debug("Dropping companion reaction: the companion is gone by now");
            return;
        }

        if (reply.deltas().isEmpty()) {
            LOGGER.info("Companion reaction moved no mood axis");
        } else {
            LOGGER.debug("Companion reaction deltas: {}", reply.deltas());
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

    /**
     * Tells the owner their answer went nowhere, for the same reason {@link #TOO_FAR} exists: they
     * typed, the message was taken out of the chat and echoed back by us, and the dialogue is
     * already closed. Silence here reads as the mod having eaten what they wrote.
     *
     * <p>This is the one place in the class where a failed call reaches the player, and it is
     * earned: the reaction is the only call somebody actually asked for. Everything the rest of
     * this class drops was the world talking, not a person.
     *
     * <p>It says nothing about why. A network error, a model that answered with its own scaffolding
     * and a model that answered with nothing at all are the same event from where the player is
     * standing — they said something and got no reply.
     */
    private static void tellNobodyAnswered(CompanionEntity companion, UUID ownerId) {
        LivingEntity owner = companion.getOwner();
        if (owner instanceof ServerPlayer player && ownerId.equals(player.getUUID())) {
            player.sendSystemMessage(NO_ANSWER);
        }
    }

    /** Puts the line in the owner's chat, or works out why it should be dropped in silence. */
    private static void deliver(CompanionEntity companion, SpeechEvent event, UUID ownerId,
                                String fala, Throwable error) {
        companion.getEventLog().callFinished();

        if (error != null) {
            LOGGER.warn("Companion stayed silent: {}", OpenRouterClient.reason(error));
            companion.getEventLog().allowRetrySoon();
            return;
        }
        if (fala == null || fala.isBlank()) {
            LOGGER.warn("Companion stayed silent: the model answered with nothing to say");
            companion.getEventLog().allowRetrySoon();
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
            // Same reasoning as the two failures above, and it was missing here: no line was said,
            // so the long cooldown has nothing to hold down. Without this, an owner who logs off
            // during a call comes back to a companion that owes ninety seconds of silence for a
            // sentence nobody ever heard.
            companion.getEventLog().allowRetrySoon();
            return;
        }

        player.sendSystemMessage(line(fala));
        // The stamp is armed here, where the line actually lands, and not when the trigger was
        // accepted: a call can sit in the air for seconds, and a floor that started before it went
        // out would already be half spent by the time anybody read the line.
        companion.getEventLog().armSilenceFloor();
        open(companion, event, player, fala);
    }

    /**
     * Leaves the companion waiting on an answer, and tells the player once that there is one to
     * give.
     *
     * <p>The hint is the whole interface. Nothing else on screen distinguishes a line that opened a
     * dialogue from a line that was just said, and the mechanic is invisible until the player
     * happens to type into the chat at the right moment — which they will not do, because typing
     * into the chat is normally how you talk to other people. It is deliberately faint and
     * deliberately short: it is a reminder of a rule, shown next to every reactive line, and
     * anything longer would be read once and resented afterwards.
     *
     * <p>The clock starts here, at the tick the line reaches the chat, rather than at the trigger:
     * the player cannot be held to a deadline that was already running while the call was in the
     * air.
     */
    private static void open(CompanionEntity companion, SpeechEvent event, ServerPlayer player,
                             String fala) {
        companion.setDialogue(Dialogue.open(event, fala, companion.level().getGameTime()));
        player.sendSystemMessage(HINT);
    }

    /** One spoken line, as it appears in the owner's chat. */
    public static Component line(String fala) {
        return Component.literal(SPEAKER + fala);
    }

    /** The player's own answer, echoed back in the same shape the companion's line uses. */
    public static Component answer(String speaker, String text) {
        return Component.literal("<" + speaker + "> " + text);
    }
}
