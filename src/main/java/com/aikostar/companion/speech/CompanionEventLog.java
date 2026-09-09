package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.nbt.CompoundTag;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * The recent world events of one companion, and the single door the AI is called through.
 *
 * <p>Holds the last {@link #MAX_ENTRIES} events, newest first, as short-term context for the
 * prompt: enough for the companion not to repeat itself, little enough that it costs nothing to
 * keep. Deliberately not persisted — "what just happened" makes no sense across a restart.
 *
 * <p>Everything that might make the companion speak comes in through {@link #offer(SpeechEvent)},
 * which runs the gates in the order that spends the least: context, call in flight, open dialogue,
 * global cooldown, and only then the quota bag.
 */
public class CompanionEventLog {
    /** How many events the history keeps before the oldest falls off the end. */
    public static final int MAX_ENTRIES = 8;

    /** {@link #lastSpeechTime} while the companion has never spoken, so no cooldown applies. */
    public static final long NEVER_SPOKE = SpeechCooldown.NEVER;

    private static final String TAG_LAST_SPEECH = "LastSpeech";
    private static final String TAG_QUOTA = "Quota";

    private final CompanionEntity companion;

    /** Newest first, so {@link #recent} is a plain walk from the head. */
    private final Deque<SpeechEvent> entries = new ArrayDeque<>();

    /** The 2-in-5 draw that bioma and estrutura triggers have to win. */
    private final SpeechQuotaBag quota = new SpeechQuotaBag();

    /** Game time of the last accepted trigger, for the global cooldown. */
    private long lastSpeechTime = NEVER_SPOKE;

    /** Game time of the last line actually spoken, local or AI, for the shared silence floor. */
    private long lastLineTime = NEVER_SPOKE;

    /** Game time the current silence hold started, or {@link #NEVER_SPOKE} when none is running. */
    private long holdTime = NEVER_SPOKE;

    /** How long the current silence hold lasts. Meaningless while {@link #holdTime} is unset. */
    private int holdTicks;

    /** True between accepting a trigger and the AI call resolving or failing. */
    private boolean pendingCall;

    public CompanionEventLog(CompanionEntity companion) {
        this.companion = companion;
    }

    /**
     * Runs {@code event} through the gates and, if it survives them all, files it as the newest
     * entry, marks a call as in flight and arms the global cooldown. Firing the call itself is the
     * caller's job, which must then close it with {@link #callFinished()}.
     *
     * <p>The order matters: each early gate saves the work of the ones behind it, and only the
     * last one costs a quota token. A trigger dropped by the context, in-flight or cooldown gates
     * leaves the bag exactly where it was.
     *
     * @return true when the event was accepted and the AI should be called for it
     */
    public boolean offer(SpeechEvent event) {
        if (!this.isReady(event)) {
            return false;
        }

        // The trigger's own filter (fresh biome, dwell time, revisit cooldown) already ran in the
        // caller; what is left is the quota, and only for the triggers that fire on their own.
        if (this.needsQuota(event) && !this.quota.draw(this.companion.level().getRandom())) {
            return false;
        }

        this.record(event);
        this.pendingCall = true;
        this.lastSpeechTime = this.companion.level().getGameTime();
        return true;
    }

    /**
     * Whether {@code event} has to win a quota token. A gift is a deliberate act of the player —
     * handing over a diamond and getting silence back reads as a bug — so it always speaks. Biomes
     * and structures happen by themselves while the player walks, and are rationed.
     */
    private boolean needsQuota(SpeechEvent event) {
        return event.type() != SpeechEventType.PRESENTE;
    }

    /**
     * Whether an event offered right now would get as far as the quota draw: someone to talk to,
     * no call already out, no answer still on the table, nothing just spoken, no cooldown running.
     *
     * <p>Triggers check this <em>before</em> spending the one shot they give a place. All five of
     * these gates are transient — the owner walks back, the call comes home, the dialogue is
     * answered or times out, the silence floor and the cooldown expire — so a trigger stopped by one
     * of them has not been answered, it has been asked to wait. Burning the shot here is what would leave a companion
     * standing in a jungle it never mentions, because the moment it arrived happened to fall inside
     * a cooldown from something else.
     *
     * <p>The open-dialogue gate is why walking into a new biome mid-conversation costs nothing: the
     * event is dropped whole, without a quota token or a cooldown, exactly like one that arrives
     * while a call is in flight. The alternatives were to replace the open dialogue, which pulls the
     * options out from under the player's finger, or to queue the new event, which delivers a
     * comment about somewhere they have already left. What is scarce here is the player's attention,
     * not the API budget.
     */
    public boolean isReady() {
        return this.isReady(null);
    }

    /**
     * The same gates read for one concrete event, because a gift does not wait its turn. Handing
     * over a diamond is the player asking for an answer now, and making them stand in silence
     * because a biome line went out fifteen seconds ago reads as the companion ignoring them. Both
     * gates a gift skips exist for events nobody asked for: the silence floor keeps two systems
     * from talking over each other on their own schedule, and the cooldown holds down the bill for
     * calls the player never requested. A gift is rationed instead by its own budget in
     * {@link GiftPacing}, which is the gate that actually knows what "too many presents" means.
     *
     * <p>What a gift does <em>not</em> skip is {@code pendingCall} and the open dialogue: those two
     * are not about pacing, they are about not talking over an exchange already in progress.
     *
     * <p>The gift still arms {@link #lastSpeechTime} on its way through {@link #offer}, so the next
     * biome comment waits out the full cooldown behind it. The exemption is the gift's own, not a
     * reset of the cooldown for everything else.
     *
     * @param event the event about to be offered, or null to ask about readiness in general
     */
    public boolean isReady(SpeechEvent event) {
        boolean isGift = event != null && event.type() == SpeechEventType.PRESENTE;
        return this.canSpeak()
                && !this.pendingCall
                && !this.companion.hasOpenDialogue()
                && (isGift || !this.isSilenced())
                && (isGift || !this.isOnCooldown());
    }

    /**
     * Whether the shared silence floor is still running — something spoke less than
     * {@link Config#silenceFloorTicks} ago, and it makes no difference which system said it.
     *
     * <p>Not the same gate as {@link #isOnCooldown}, which is longer and the AI's alone, and exists
     * to hold down the API bill. This one is short and knows nothing about cost: a written line and
     * a generated line landing in the same second read as a bug, so whichever got there first wins
     * and the other is dropped.
     *
     * <p>Tolerates a stamp in the future exactly as the cooldown does: a world restored from a
     * backup runs the game time backwards, and that must not mute the companion until it catches up.
     */
    public boolean isSilenced() {
        return this.silenceRemaining() > 0L;
    }

    /**
     * Ticks left on the shared silence floor, 0 when clear. For the debug readout: this is the one
     * gate that can swallow a line every other gate let through, so a trigger that "did nothing"
     * and a floor with four seconds left on it are the same event seen from two sides.
     */
    public long silenceRemaining() {
        long now = this.companion.level().getGameTime();
        return Math.max(
                SpeechCooldown.remaining(this.lastLineTime, now, Config.silenceFloorTicks),
                SpeechCooldown.remaining(this.holdTime, now, this.holdTicks));
    }

    /**
     * Mutes everything automatic for {@code ticks}, on top of the ordinary floor.
     *
     * <p>For a scene that owns the companion's voice for a while and cannot have the ambient side
     * talking across it. The summoning is the one that needs it: the Jester is born standing still
     * in a biome, and five seconds later the dwell timer comes due with a line about the swamp —
     * landing right on top of the two lines the scene exists to deliver.
     *
     * <p>It reads as the silence floor because it <em>is</em> the silence floor, only longer: every
     * automatic path already asks about it, and {@link LocalSpeech#force} already ignores it. So a
     * scene that holds it keeps its own lines and loses nothing but the chatter — which is the whole
     * request. Nothing is spent while it runs: a trigger dropped here is offered again a second
     * later, so the biome he was born in is commented on once the scene is out of the way.
     *
     * <p>Not persisted, like the floor itself. A restart in the middle of a ten-second scene at
     * worst costs one ambient line landing early.
     */
    public void holdSilence(int ticks) {
        this.holdTime = this.companion.level().getGameTime();
        this.holdTicks = ticks;
    }

    /**
     * Whether the global cooldown is still running. Tolerates a last-speech timestamp in the
     * future, which a world restored from a backup can produce: treat it as long past rather than
     * muting the companion until the game time catches up again.
     */
    public boolean isOnCooldown() {
        if (this.lastSpeechTime == NEVER_SPOKE) {
            return false;
        }
        long elapsed = this.companion.level().getGameTime() - this.lastSpeechTime;
        return elapsed >= 0 && elapsed < Config.speechCooldownTicks;
    }

    /** Whether a call is out and its answer has not come back yet. */
    public boolean isPendingCall() {
        return this.pendingCall;
    }

    /**
     * Raises the in-flight flag for a call {@link #offer} did not open: the reaction to a clicked
     * option, which answers a dialogue rather than a world event and so passes through none of the
     * gates. It costs no quota token and arms no cooldown — the trigger it came from already paid
     * for both — but it still has to hold the door shut behind it, or a biome crossed while the
     * reaction is in the air would start a second call.
     */
    public void callStarted() {
        this.pendingCall = true;
    }

    /**
     * Clears the in-flight flag. Must be called on <em>every</em> exit of the call, the failures
     * included — a flag left up after a network error would mute the companion forever.
     */
    public void callFinished() {
        this.pendingCall = false;
    }

    /**
     * Gives back most of the cooldown {@link #offer} armed, for a trigger that ended in silence.
     *
     * <p>The cooldown is armed when a trigger is <em>accepted</em>, before the call goes out, and
     * that is the right moment for it — it has to hold the door shut while the call is in the air.
     * But a call that came back with a provider error said nothing, and charging it the full gap
     * means the next several triggers are dropped without a word in the log, which reads from
     * inside the game as the companion having broken permanently rather than having had one bad
     * minute.
     *
     * <p>Not a full rollback to the previous stamp. A key that is wrong is wrong every time, and a
     * clean rollback would turn a steady failure into one call per trigger for as long as it lasts.
     * {@link Config#speechRetryTicks} is the compromise: short enough that the next gift is tried,
     * long enough that a broken setup is not hammered.
     */
    public void allowRetrySoon() {
        long now = this.companion.level().getGameTime();
        long gap = Math.min(Config.speechRetryTicks, Config.speechCooldownTicks);
        this.lastSpeechTime = now - Config.speechCooldownTicks + gap;
    }

    public SpeechQuotaBag getQuota() {
        return this.quota;
    }

    /**
     * Arms the shared silence floor: from here on, nothing speaks for
     * {@link Config#silenceFloorTicks}, whichever system said the line.
     *
     * <p>Separate from {@link #lastSpeechTime} on purpose. That one is the AI's own long cooldown
     * and exists to hold down the API bill; this one is short and dumb, and exists so the companion
     * does not talk over itself. Every path that puts a line in the owner's chat arms it, and both
     * {@link #isReady} and {@link LocalSpeech} read it — that shared stamp is the only place the two
     * speech systems touch each other.
     */
    public void armSilenceFloor() {
        this.lastLineTime = this.companion.level().getGameTime();
    }

    public long getLastSpeechTime() {
        return this.lastSpeechTime;
    }

    /** Files {@code event} as the newest entry, dropping the oldest once the buffer is full. */
    public void record(SpeechEvent event) {
        this.entries.addFirst(event);
        while (this.entries.size() > MAX_ENTRIES) {
            this.entries.removeLast();
        }
    }

    /** The {@code count} most recent events, newest first. Returns fewer when the log is shorter. */
    public List<SpeechEvent> recent(int count) {
        List<SpeechEvent> recent = new ArrayList<>(Math.min(count, this.entries.size()));
        for (SpeechEvent event : this.entries) {
            if (recent.size() >= count) {
                break;
            }
            recent.add(event);
        }
        return recent;
    }

    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    public int size() {
        return this.entries.size();
    }

    public void clear() {
        this.entries.clear();
    }

    /**
     * Whether the companion is in a position to speak at all: it has an owner, that owner is
     * online, alive, in this same level and close enough to hear it. Nothing is worth an API call
     * when there is nobody there to read the answer.
     */
    public boolean canSpeak() {
        return this.companion.getOwnerUUID() != null && this.companion.isOwnerNear();
    }

    /**
     * Writes the long-term state into the companion's {@code Speech} tag: the global cooldown
     * stamp and the tokens left in the quota bag, in draw order.
     *
     * <p>The event history is deliberately left out — "what just happened" means nothing across a
     * restart — and so is the in-flight flag, which {@link #load} clears instead.
     */
    public void save(CompoundTag tag) {
        if (this.lastSpeechTime != NEVER_SPOKE) {
            tag.putLong(TAG_LAST_SPEECH, this.lastSpeechTime);
        }

        List<Boolean> tokens = this.quota.remaining();
        byte[] saved = new byte[tokens.size()];
        for (int i = 0; i < saved.length; i++) {
            saved[i] = (byte) (tokens.get(i) ? 1 : 0);
        }
        tag.putByteArray(TAG_QUOTA, saved);
    }

    /**
     * Reads that state back. An absent tag — an old world, or a companion that never spoke —
     * leaves the cooldown unarmed and the bag empty, which just means it reshuffles on the next
     * draw.
     *
     * <p>The in-flight flag is forced down here on purpose. A companion saved mid-call would come
     * back with a pending call whose answer is never coming, and stay mute forever.
     */
    public void load(CompoundTag tag) {
        this.lastSpeechTime = tag.contains(TAG_LAST_SPEECH) ? tag.getLong(TAG_LAST_SPEECH) : NEVER_SPOKE;

        byte[] saved = tag.getByteArray(TAG_QUOTA);
        List<Boolean> tokens = new ArrayList<>(saved.length);
        for (byte token : saved) {
            tokens.add(token != 0);
        }
        this.quota.restore(tokens);

        this.entries.clear();
        this.pendingCall = false;
    }

    // No tick(). There is nothing here to advance every twentieth of a second: the cooldowns are
    // game-time stamps compared against the clock when they are read, not countdowns, and the biome
    // dwell timer lives with its own trigger.
}
