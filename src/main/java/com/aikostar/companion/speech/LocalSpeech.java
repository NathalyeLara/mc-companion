package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.credentials.CredentialStore;
import com.aikostar.companion.entity.CompanionEntity;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The written half of the companion's voice: a line picked out of a pool and put in the owner's
 * chat, with no API call and nothing to pay for.
 *
 * <p>Every local line in the mod goes through {@link #speak}, so the triggers that come later —
 * idle chatter, being stared at, being hit — only have to decide <em>which</em> pool and when. What
 * a line costs on the way out (anti-repetition, the silence floor, the sound hook) is settled here,
 * once.
 *
 * <p>The delivery is byte for byte the AI's: {@link CompanionSpeech#line} builds it, so the same
 * {@code <Jester> } prefix reaches the same single player. That is the point of the whole system —
 * the player must never learn to tell a written line from a generated one, because the moment they
 * can, the written ones read as filler.
 *
 * <p>Server thread only.
 */
public final class LocalSpeech {
    private static final Logger LOGGER = LogUtils.getLogger();

    private LocalSpeech() {
    }

    /**
     * Says one line from {@code pool} to the companion's owner.
     *
     * <p>Silence is a normal outcome, not a failure: an empty or unknown pool, or an owner who is
     * not around to read the line, all end here quietly with a line in the log. A companion that
     * announces its own broken configuration in the player's chat is worse than one that says
     * nothing.
     *
     * <p>Mid-exchange is one of those quiet outcomes: while an AI call is in flight or a dialogue
     * is waiting on an answer, the automatic side stays out of the way rather than talking over
     * the exchange the player is already in. Same rule {@link CompanionEventLog#isReady} applies
     * to the AI side; {@link #force} and {@link #say} skip it, being asked for by hand.
     *
     * @return true when a line actually reached the chat
     */
    public static boolean speak(CompanionEntity companion, String pool) {
        return speak(companion, pool, Map.of());
    }

    /**
     * The same, with {@code placeholders} filled into the line after it is picked — {@code {item}}
     * and the like. See {@link #deliver} for why the substitution happens after the draw rather
     * than before it.
     */
    public static boolean speak(CompanionEntity companion, String pool, Map<String, String> placeholders) {
        if (companion.getEventLog().isSilenced()) {
            LOGGER.debug("Dropping local line from '{}': the silence floor is still running", pool);
            return false;
        }
        if (companion.getEventLog().isPendingCall() || companion.hasOpenDialogue()) {
            LOGGER.debug("Dropping local line from '{}': the companion is mid-exchange", pool);
            return false;
        }
        return force(companion, pool, placeholders);
    }

    /**
     * The same, said to a player named outright rather than looked up.
     *
     * <p>For the one occasion whose line does not come out while the owner is standing there:
     * {@link DeathSpeech} waits for the respawn, and a respawn builds a <em>new</em>
     * {@link ServerPlayer} that may well be in another dimension than the companion that watched
     * the death. {@link CompanionEntity#getOwner()} searches the companion's own level, so it
     * would answer null exactly when the line is due.
     *
     * <p>The caller is responsible for the player being the companion's owner. Nothing else about
     * a line changes: same floor, same anti-repetition, same delivery.
     */
    public static boolean speak(CompanionEntity companion, String pool, ServerPlayer player) {
        if (companion.getEventLog().isSilenced()) {
            LOGGER.debug("Dropping local line from '{}': the silence floor is still running", pool);
            return false;
        }
        if (companion.getEventLog().isPendingCall() || companion.hasOpenDialogue()) {
            LOGGER.debug("Dropping local line from '{}': the companion is mid-exchange", pool);
            return false;
        }
        return deliver(companion, pool, player, Map.of());
    }

    /**
     * The same, without the silence floor. For {@code /companion say}, which exists precisely to
     * hear a pool on demand — a debug command that answered "not yet" would be useless for the one
     * job it has, and an operator typing it is not the companion talking over itself.
     *
     * <p>It still <em>arms</em> the floor on the way out, so a forced line is not something the
     * automatic side can land on top of.
     */
    public static boolean force(CompanionEntity companion, String pool) {
        return force(companion, pool, Map.of());
    }

    /**
     * The same, said to a player named outright.
     *
     * <p>The two exceptions meeting in one call, and the death of the Jester himself is what needs
     * it. The player is named because he may be a dimension away — the whole point of the line is
     * that it arrives when the owner cannot see what happened. And the floor is skipped because
     * this is the loudest thing that happens in the mod: swallowing the line because he made a joke
     * two seconds before would leave a minute of silence that reads as "I lost him for good", which
     * is exactly what the line exists to prevent.
     */
    public static boolean force(CompanionEntity companion, String pool, ServerPlayer player) {
        return deliver(companion, pool, player, Map.of());
    }

    /** The same, with the placeholders of {@link #speak(CompanionEntity, String, Map)}. */
    public static boolean force(CompanionEntity companion, String pool, Map<String, String> placeholders) {
        LivingEntity owner = companion.getOwner();
        if (!(owner instanceof ServerPlayer player)) {
            LOGGER.debug("Dropping local line from '{}': no server-side owner to say it to", pool);
            return false;
        }
        return deliver(companion, pool, player, placeholders);
    }

    /**
     * Says a line that is already chosen, rather than one drawn from a pool.
     *
     * <p>For the Q&amp;A menu, where {@link com.aikostar.companion.qna.QnaResponse} has already
     * decided which line comes out — the tier draw and the chain position are its rule, not a pool
     * draw. Everything after the choice is shared with {@link #deliver}: same {@code <Jester>}
     * prefix, same single recipient, same sound hook, same arming of the silence floor. The player
     * must not be able to tell a menu answer from any other local line — that is the premise of the
     * speech system as a whole.
     *
     * <p><b>It arms the silence floor without respecting it</b>, the same trade
     * {@link #force} makes: the click is an explicit player action, and a menu that sometimes
     * answers nothing reads as a bug. Arming still means the automatic side will not talk over it.
     *
     * <p>Anti-repetition is not applied here — with the line already picked there is nothing left
     * to avoid, and the caller that did the picking is the one that knows what it was choosing
     * between.
     *
     * @return true when the line actually reached the chat
     */
    public static boolean say(CompanionEntity companion, String line) {
        LivingEntity owner = companion.getOwner();
        if (!(owner instanceof ServerPlayer player)) {
            LOGGER.debug("Dropping a ready-made local line: no server-side owner to say it to");
            return false;
        }
        return say(companion, line, player);
    }

    /** The same, said to a player named outright — see {@link #speak(CompanionEntity, String, ServerPlayer)}. */
    public static boolean say(CompanionEntity companion, String line, ServerPlayer player) {
        player.sendSystemMessage(CompanionSpeech.line(line));
        companion.getEventLog().armSilenceFloor();
        playSound(companion);
        return true;
    }

    /**
     * Picks the line and puts it in {@code player}'s chat, past every gate.
     *
     * <p>The placeholders are filled in <em>after</em> the draw, and the raw line out of the JSON is
     * what {@link RecentLines} is told about. Recording the filled-in line instead would make
     * "No apple today?" and "No bread today?" count as two different lines, and the same mould would
     * come back around twice in a row.
     *
     * <p>The language is the recipient's own, taken from the session they sent at login: the line
     * is going into one player's chat and nobody else's, so there is nothing to average out
     * between two players who chose differently. A pool with no file in that language answers in
     * English rather than falling silent, and a personality missing a pool borrows the Debochado's —
     * {@link SpeechPools#lines(com.aikostar.companion.personality.Personality, String, String)}
     * decides that, and nothing here has to know whether a fallback happened.
     */
    private static boolean deliver(CompanionEntity companion, String pool, ServerPlayer player,
                                   Map<String, String> placeholders) {
        List<String> lines = SpeechPools.lines(companion.getPersonality(),
                CredentialStore.get(player.getUUID()).language(), pool);
        if (lines.isEmpty()) {
            LOGGER.warn("No local speech pool named '{}' — staying silent", pool);
            return false;
        }

        String line = pick(companion, pool, lines);
        player.sendSystemMessage(CompanionSpeech.line(fill(line, placeholders)));

        companion.getRecentLines().record(pool, line);
        // Local and AI lines arm the same stamp: whatever just spoke, nothing speaks over it.
        companion.getEventLog().armSilenceFloor();
        playSound(companion);
        return true;
    }

    /**
     * Fills {@code {name}} placeholders into a line.
     *
     * <p>A placeholder the line does not carry is not an error: not every line of a pool needs to
     * name the item, and mixing the two forms inside one pool is the intended shape.
     */
    private static String fill(String line, Map<String, String> placeholders) {
        if (placeholders.isEmpty()) {
            return line;
        }

        String filled = line;
        for (Map.Entry<String, String> placeholder : placeholders.entrySet()) {
            filled = filled.replace("{" + placeholder.getKey() + "}", placeholder.getValue());
        }
        return filled;
    }

    /**
     * One line out of {@code lines}, avoiding the last few said from this pool.
     *
     * <p>Filtering the pool and drawing once, rather than drawing and re-rolling, keeps this
     * bounded: a pool whose whole window is somehow blocked would loop forever under re-rolling,
     * and here it simply falls back to the full list. The window is at most a third of the pool
     * (see {@link RecentLines}), so the fallback is unreachable in practice — it is there so that a
     * hand-edited datapack full of duplicate lines cannot hang the server thread.
     */
    private static String pick(CompanionEntity companion, String pool, List<String> lines) {
        RecentLines recent = companion.getRecentLines();
        List<String> candidates = new ArrayList<>(lines.size());
        for (String line : lines) {
            if (!recent.isRecent(pool, line, lines.size())) {
                candidates.add(line);
            }
        }
        if (candidates.isEmpty()) {
            candidates = lines;
        }

        RandomSource random = companion.level().getRandom();
        return candidates.get(random.nextInt(candidates.size()));
    }

    /**
     * The sound that goes with a line — written, wired to its config flag, and off.
     *
     * <p>{@code ModSounds} holds no sound events yet, so there is nothing to pass to
     * {@code playSound} and the flag defaults to false. When a file exists, registering it there and
     * playing it here is the whole change; keeping the call site written down is what makes that
     * true.
     */
    private static void playSound(CompanionEntity companion) {
        if (!Config.speechSoundEnabled) {
            return;
        }
        // companion.level().playSound(null, companion.blockPosition(), ModSounds.COMPANION_SPEAK.get(),
        //         SoundSource.NEUTRAL, 1.0F, 1.0F);
        LOGGER.debug("Local speech sound is on, but no sound event is registered yet");
    }

    /** The pools that can be asked for by name right now. For the debug command's suggestions. */
    public static Set<String> pools() {
        return SpeechPools.names();
    }
}
