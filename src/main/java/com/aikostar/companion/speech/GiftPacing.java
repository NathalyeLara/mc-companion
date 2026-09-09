package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;

/**
 * The budget of gift exchanges one companion has left, and the clock that runs once it is spent.
 *
 * <p>A non-edible gift is the one thing the player can hand over as fast as they can click, and
 * every one of them buys a whole AI exchange: a line, a question, an answer, a reaction. The 2s
 * memory cooldown never stopped that, because it guards the memory log and not the mouth. So the
 * ceiling lives here instead: {@link Config#giftExchangeBudget} complete exchanges, then
 * {@link Config#giftLockoutSeconds} of refusing further gifts before the budget comes back full.
 *
 * <p><b>An exchange is charged when it closes, not when it opens.</b> A call that never reached the
 * chat — a network error, a wrong key — cost the player nothing they did, and taking a slot for it
 * would punish them for a failure that is not theirs. Closing is watched by {@link #tick} rather
 * than reported by whoever finishes: an exchange ends either because the reaction landed or because
 * the player never answered and the dialogue timed out, and both of those are already visible as
 * "no call in flight and no dialogue open". Asking that question every tick is one rule; being told
 * by two callers would be two copies of it, and the timeout copy would duplicate the expiry logic
 * that already lives in {@link Dialogue#isExpired}.
 *
 * <p>Ignoring the question therefore spends the exchange too. That is deliberate: if walking away
 * from a dialogue refunded the slot, walking away would be the way to spam gifts for free.
 *
 * <p>Nothing here persists, like the rest of the short speech state. A restart hands back a full
 * budget and no lockout — nobody reboots a world to skip three minutes.
 *
 * <p>Server thread only.
 */
public class GiftPacing {
    private final CompanionEntity companion;

    /** Complete exchanges still allowed in this window. */
    private int exchangesLeft = Config.giftExchangeBudget;

    /** Game time the lockout was armed at, or {@link SpeechCooldown#NEVER} while none is running. */
    private long lockStart = SpeechCooldown.NEVER;

    /** Whether an exchange is open right now, i.e. started and not yet closed by {@link #tick}. */
    private boolean exchangeOpen;

    public GiftPacing(CompanionEntity companion) {
        this.companion = companion;
    }

    /** Whether the companion is inside the pause that follows a spent budget. */
    public boolean isLocked() {
        return this.lockRemaining() > 0L;
    }

    /**
     * Ticks left on the lockout, 0 when it is clear. For the debug readout, which needs the distance
     * to the gate and not only which side of it the companion is on.
     */
    public long lockRemaining() {
        return SpeechCooldown.remaining(this.lockStart, this.companion.level().getGameTime(),
                this.lockoutTicks());
    }

    /** Complete exchanges still allowed in this window, for the debug readout. */
    public int exchangesLeft() {
        return this.exchangesLeft;
    }

    /**
     * Whether a new gift may be taken up at all.
     *
     * <p>Only the lockout is asked here. An exchange already being open is a different refusal with
     * different manners — silent, so it does not talk over the conversation it would interrupt — and
     * belongs to the caller, not to the budget.
     */
    public boolean canAccept() {
        return !this.isLocked();
    }

    /**
     * Opens an exchange, called once the gift line has actually been fired at the model.
     *
     * <p>The budget is untouched: opening is not spending. {@link #tick} charges it when the
     * exchange closes.
     */
    public void exchangeStarted() {
        this.exchangeOpen = true;
    }

    /**
     * Closes the open exchange the first tick nothing is left of it, and arms the lockout when that
     * was the last one in the budget.
     *
     * <p>The tick that opens an exchange cannot also close it: the call is armed
     * ({@link CompanionEventLog#callStarted}) before it is fired, and the gift is handled inside the
     * same server tick, ahead of the next {@link CompanionEntity#tick}.
     */
    public void tick() {
        if (!this.exchangeOpen) {
            return;
        }
        if (this.companion.getEventLog().isPendingCall() || this.companion.hasOpenDialogue()) {
            return;
        }

        this.exchangeOpen = false;
        this.exchangesLeft--;
        if (this.exchangesLeft <= 0) {
            this.exchangesLeft = Config.giftExchangeBudget;
            this.lockStart = this.companion.level().getGameTime();
        }
    }

    /** The lockout in ticks, read fresh so a config change lands without a restart. */
    private int lockoutTicks() {
        return Config.giftLockoutSeconds * 20;
    }
}
