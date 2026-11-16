package com.aikostar.companion.qna;

import com.aikostar.companion.Companion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * How far into each question's repetition chain a player currently is.
 *
 * <p>Insisting on the same question is not blocked, it is rewarded with a new line: every click
 * advances that question's index by one, deterministically, and the written escalation comes out in
 * order. Index 0 is the ordinary answer out of the bond tier; everything after it walks the chain
 * and then the generic pool.
 *
 * <p><b>One clock per question, not a global one.</b> Insisting on {@code i_love_you} must not cool
 * down {@code hello}: the player would have no way to understand why the Jester went dry on a
 * question they never asked. There is no global rate limit either, for the same reason — two
 * overlapping cooldowns are impossible to predict from the outside.
 *
 * <p><b>Server side, never persisted.</b> Neither NBT nor {@code persistentData}: "asked too much"
 * is about insisting <em>now</em>, and nobody should carry an irritated Jester through a whole
 * session because they spammed a button three hours ago. Losing the map on restart only brings
 * forward a reset that {@link #RESET_TICKS} was going to do anyway.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class QnaChains {
    /**
     * Five minutes in ticks: silence this long on one question puts its index back to 0.
     *
     * <p>It is also the whole anti-farm story for the {@code +1} bond a question pays at index 0.
     * The sixteen questions that pay at all (the three orders do not) can yield at most 16 bond per
     * five minutes, and that ceiling falls out of this constant for free — no separate global counter exists, or needs to.
     */
    public static final long RESET_TICKS = 5L * 60L * 20L;

    /** Index and last-click tick of one question, for one player. */
    private static final class Chain {
        private int index;
        private long lastClick;
    }

    /** Per player, per question. Plain map: the server thread is the only thread that touches it. */
    private static final Map<UUID, Map<QnaQuestion, Chain>> CHAINS = new HashMap<>();

    private QnaChains() {
    }

    /**
     * The index to answer {@code question} with right now, then advances it by one.
     *
     * <p>The reset is applied <em>before</em> the value is handed back, so a player returning after
     * {@link #RESET_TICKS} of silence gets index 0 — the tier answer — and not the next rung of a
     * chain they left behind.
     *
     * @param now the current game time in ticks
     */
    public static int next(ServerPlayer player, QnaQuestion question, long now) {
        Chain chain = CHAINS
                .computeIfAbsent(player.getUUID(), id -> new EnumMap<>(QnaQuestion.class))
                .computeIfAbsent(question, key -> new Chain());

        if (now - chain.lastClick >= RESET_TICKS) {
            chain.index = 0;
        }
        chain.lastClick = now;
        return chain.index++;
    }

    /** The index {@code question} would answer with, without advancing it. For the debug readout. */
    public static int peek(ServerPlayer player, QnaQuestion question, long now) {
        Map<QnaQuestion, Chain> chains = CHAINS.get(player.getUUID());
        Chain chain = chains == null ? null : chains.get(question);
        if (chain == null || now - chain.lastClick >= RESET_TICKS) {
            return 0;
        }
        return chain.index;
    }

    /**
     * Puts every one of a player's questions back to index 0, as five minutes of silence would.
     *
     * <p>For {@code /companion qna reset}. Without it, checking that the bond actually changes the
     * answer costs a five minute wait per attempt: the tier is only consulted at index 0, so the
     * second ask of a question inside the window walks the chain instead, which is bond-independent
     * by design and looks exactly like a bond that does nothing.
     */
    public static void reset(ServerPlayer player) {
        CHAINS.remove(player.getUUID());
    }

    /**
     * Puts one question back to index 0, so the next ask answers out of the tier again.
     *
     * <p>For the orders whose chain describes a state — <i>"Still sitting."</i>, <i>"I'm already
     * here."</i> — once that state no longer holds: an order that has to be carried out again is a
     * new order, not insistence. See {@link QnaEffects#isInForce}.
     */
    public static void restart(ServerPlayer player, QnaQuestion question) {
        Map<QnaQuestion, Chain> chains = CHAINS.get(player.getUUID());
        if (chains != null) {
            chains.remove(question);
        }
    }

    /**
     * Drops a player's chains when they leave.
     *
     * <p>Nothing here is worth keeping across a session, and a long-running server would otherwise
     * hold one map per player who ever logged in.
     */
    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        CHAINS.remove(event.getEntity().getUUID());
    }
}
