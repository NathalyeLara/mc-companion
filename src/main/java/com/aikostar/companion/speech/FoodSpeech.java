package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

/**
 * The one gift the companion answers out of its own mouth: food.
 *
 * <p>Every other present still goes to the model. The rule the whole local system runs on is
 * <em>is there a written line for this? then use it; otherwise call the AI</em>, and the written
 * lines cover exactly one item out of the dozens {@link com.aikostar.companion.gift.GiftTable}
 * grades. Suppressing the AI any wider than that would leave holes: hand over TNT and hear
 * "Looks tasty."
 *
 * <p>The edge of "food" is {@code isEdible()} and nothing else. It answers for anything the player
 * can raise to their mouth, modded food included, which is the whole of what the satiety meter
 * knows how to be fed by — and every one of the three ways a helping can end has written lines of
 * its own, so no edible item has any reason left to reach the model.
 *
 * <p>The mood is not touched here. {@link com.aikostar.companion.memory.MemoryTriggers} already
 * moved it off this very gift, before the line was ever chosen; what changed in this class is which
 * mouth speaks, not what the present did to the companion.
 *
 * <p>Nothing here persists — a restart is allowed to hand out one free comment.
 *
 * <p>Server thread only.
 */
public class FoodSpeech {
    /** Food he takes and eats. */
    private static final String POOL_EATEN = "food";

    /** The same, when what he just ate is the one he has grown to prefer. */
    private static final String POOL_FAVOURITE = "favourite_eaten";

    /** Food he likes and turns down anyway, because he is full. */
    private static final String POOL_FULL = "food_full";

    /** Food he refuses outright. Being hungry does not change the answer. */
    private static final String POOL_BAD = "food_bad";

    /** A stamp while nothing has been said yet, so no cooldown applies. */
    private static final long NEVER_SPOKE = SpeechCooldown.NEVER;

    private final CompanionEntity companion;

    /** Game time of the last time food was answered. Its own stamp, separate from the silence floor. */
    private long lastLine = NEVER_SPOKE;

    /**
     * Game time of the last helping turned down for being full, so the next one can tell whether
     * the player is offering or insisting. Its own stamp rather than {@link #lastLine}: that one is
     * armed by meals too, and a helping swallowed one second before he filled up would make the
     * first refusal read as the second.
     */
    private long lastRefusedFull = NEVER_SPOKE;

    public FoodSpeech(CompanionEntity companion) {
        this.companion = companion;
    }

    /**
     * Whether this gift is one the written lines answer, and so one the AI must not be called for.
     *
     * <p>Read <em>before</em> the event is offered to the log: an occasion the local mouth is taking
     * may not arm the AI's cooldown or spend a token out of its quota bag on the way past.
     */
    public static boolean covers(ItemStack stack) {
        return stack.getItem().isEdible();
    }

    /**
     * A helping he swallowed, and the line that goes with it.
     *
     * <p>The event is recorded rather than offered. {@link CompanionEventLog#offer} would arm the
     * AI's cooldown and mark a call in flight for a line that is never going to be called for; what
     * is wanted is only that the model, next time it does speak, knows an apple changed hands — the
     * short label, never the written line, which is telegraphic on purpose and would teach it to
     * answer in "Ew."
     *
     * <p>The cooldown is armed by the occasion and not by the line reaching the chat, unlike
     * {@link AttackSpeech}. Being fed is something the player can do ten times in three seconds, and
     * the thirty seconds are there to make that one moment rather than ten.
     *
     * <p>And they are the <em>only</em> thing making it one moment: the line is forced, like the
     * other two here. See {@link #onRefusedFull} for why — every helping is an act the player asked
     * for by hand, and once refusals fire past the floor, obeying it here would mean handing over
     * bread right after being turned down and hearing nothing at all.
     *
     * @param favourite whether this is the item he has grown to prefer, past the threshold; it only
     *                  changes which pool answers, never the cadence
     */
    public void onEaten(SpeechEvent event, boolean favourite) {
        if (this.isOnCooldown()) {
            return;
        }
        this.arm();
        this.companion.getEventLog().record(event);
        LocalSpeech.force(this.companion, favourite ? POOL_FAVOURITE : POOL_EATEN,
                Map.of("item", event.subject()));
    }

    /**
     * Food he refuses because he finds it disgusting. Filed like a meal is: something really did
     * happen here — the item left the player's hand and it cost him mood — so the model gets to
     * know about it next time it speaks.
     *
     * <p>Forced like a meal too, and this is the branch that most needs it: the item he detests is
     * the one the player reaches for straight after being turned down, and the refusal that just
     * fired armed the floor on its way out. Obeying it here would mean rotten flesh answered by an
     * angry puff and nothing else — the mood dropping in silence, which is the one thing the
     * written pools exist to prevent.
     */
    public void onRefusedDisgust(SpeechEvent event) {
        if (this.isOnCooldown()) {
            return;
        }
        this.arm();
        this.companion.getEventLog().record(event);
        LocalSpeech.force(this.companion, POOL_BAD);
    }

    /**
     * Food he turns down because he is full.
     *
     * <p>Nothing is filed for this one. A refusal is not an event in the world, it is the absence of
     * one, and spending one of the eight context entries on "my owner offered me food and I said no"
     * is expensive for what it says.
     *
     * <p><b>Every offer is answered, past all three gates.</b> The other two branches here are
     * things the companion did, and letting a cooldown swallow them costs nothing: the helping was
     * still eaten, the meter still moved, the player watched it happen. A refusal is the opposite —
     * the item stays in the hand and the world is left exactly as it was found, so if the line is
     * swallowed too then pressing the button did nothing whatsoever, which reads as a broken button
     * rather than as a companion who is full. It is the same trade {@link LocalSpeech#force} is
     * already made for the gift lockout, one step further: the silence floor, the mid-exchange
     * check and the thirty seconds all give way, because the player asked for this one by hand.
     *
     * <p>The shared cooldown is not armed either, and that is not an oversight. A stamp a refusal
     * neither reads nor respects has no business being written by one: arming it would mean an
     * offer he turned away muted the next thirty seconds of everything he actually <em>does</em>
     * with food — the helping he swallows once he is hungry again, the rotten flesh handed over
     * one second later. The window that tells an offer from insistence is {@link #lastRefusedFull},
     * which is this branch's own.
     *
     * @return whether the player is insisting, i.e. this is not the first helping turned away
     *         inside one window. Only the particle changes on it — the caller raises smoke instead
     *         of the usual puff — because ten identical stars read as nothing happening.
     */
    public boolean onRefusedFull() {
        long now = this.companion.level().getGameTime();
        boolean insisting = SpeechCooldown.remaining(this.lastRefusedFull, now,
                Config.foodCooldownTicks) > 0L;

        this.lastRefusedFull = now;
        LocalSpeech.force(this.companion, POOL_FULL);
        return insisting;
    }

    /** Starts the shared cooldown. Armed by the occasion, not by the line reaching the chat. */
    private void arm() {
        this.lastLine = this.companion.level().getGameTime();
    }

    /** Ticks left before another helping can be answered, 0 when clear. Debug readout. */
    public long cooldownRemaining() {
        return SpeechCooldown.remaining(this.lastLine, this.companion.level().getGameTime(),
                Config.foodCooldownTicks);
    }

    /** Whether the food cooldown is still running. */
    private boolean isOnCooldown() {
        return this.cooldownRemaining() > 0L;
    }
}
