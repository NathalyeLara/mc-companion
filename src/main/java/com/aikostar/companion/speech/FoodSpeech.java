package com.aikostar.companion.speech;

import com.aikostar.companion.Companion;
import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.gift.GiftReaction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The one gift the companion answers out of its own mouth: food.
 *
 * <p>Every other present still goes to the model. The rule the whole local system runs on is
 * <em>is there a written line for this? then use it; otherwise call the AI</em>, and the written
 * lines cover exactly one item out of the dozens {@link com.aikostar.companion.gift.GiftTable}
 * grades. Suppressing the AI any wider than that would leave holes: hand over TNT and hear
 * "Looks tasty."
 *
 * <p>The same reasoning trims the edge of "food". The written lines are all glad to have been fed
 * ("I needed that.", "Finally, food."), so an item the table takes badly — rotten flesh, a
 * pufferfish, a poisonous potato — is not something they fit, and it keeps going to the AI. Saying
 * "I needed that." over a cloud of angry particles is the same failure as the TNT, pointed the
 * other way.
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
    /** Pool of lines for food handed over as a gift. */
    private static final String POOL = "food";

    /**
     * Food the item itself does not admit to being.
     *
     * <p>{@code isEdible()} answers for anything the player can raise to their mouth, modded food
     * included, and that is most of it. What it misses is food you have to put down first: a cake is
     * a {@code BlockItem} with no food properties at all, and handing one over is about as clear an
     * act of feeding someone as exists. The tag is named after the pool for the same reason the
     * weapon ones are — the items that count as food, and the lines said about them, are one idea
     * seen twice — and being a tag means a pack can settle any other oddity without a rebuild.
     */
    private static final TagKey<Item> FOOD = ItemTags.create(new ResourceLocation(Companion.MOD_ID, POOL));

    /** A stamp while nothing has been said yet, so no cooldown applies. */
    private static final long NEVER_SPOKE = Long.MIN_VALUE;

    private final CompanionEntity companion;

    /** Game time of the last time food was answered. Its own stamp, separate from the silence floor. */
    private long lastLine = NEVER_SPOKE;

    public FoodSpeech(CompanionEntity companion) {
        this.companion = companion;
    }

    /**
     * Whether this gift is one the written lines answer, and so one the AI must not be called for.
     *
     * <p>Read <em>before</em> the event is offered to the log: an occasion the local mouth is taking
     * may not arm the AI's cooldown or spend a token out of its quota bag on the way past.
     */
    public static boolean covers(ItemStack stack, GiftReaction reaction) {
        return (stack.getItem().isEdible() || stack.is(FOOD)) && !reaction.isNegative();
    }

    /**
     * Answers a gift {@link #covers} accepted, and files it as something that happened.
     *
     * <p>The event is recorded rather than offered. {@link CompanionEventLog#offer} would arm the
     * AI's cooldown and mark a call in flight for a line that is never going to be called for; what
     * is wanted is only that the model, next time it does speak, knows a cake changed hands — the
     * short label, never the written line, which is telegraphic on purpose and would teach it to
     * answer in "Ew."
     *
     * <p>The cooldown is armed by the occasion and not by the line reaching the chat, unlike
     * {@link AttackSpeech}. Being fed is something the player can do ten times in three seconds, and
     * the thirty seconds are there to make that one moment rather than ten — a helping swallowed by
     * the shared silence floor still happened, and letting it come back the instant the floor lifts
     * would turn a stack of bread into a monologue.
     */
    public void onGift(SpeechEvent event) {
        if (this.isOnCooldown()) {
            return;
        }
        this.lastLine = this.companion.level().getGameTime();
        this.companion.getEventLog().record(event);
        LocalSpeech.speak(this.companion, POOL);
    }

    /**
     * Whether the food cooldown is still running. Tolerates a stamp in the future the way the rest
     * of the speech system does: a world restored from a backup runs the game time backwards, and
     * that must not mute the companion until the clock catches up again.
     */
    private boolean isOnCooldown() {
        if (this.lastLine == NEVER_SPOKE) {
            return false;
        }
        long elapsed = this.companion.level().getGameTime() - this.lastLine;
        return elapsed >= 0 && elapsed < Config.foodCooldownTicks;
    }
}
