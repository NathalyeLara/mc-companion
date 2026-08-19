package com.aikostar.companion.speech;

import com.aikostar.companion.Companion;
import com.aikostar.companion.entity.CompanionEntity;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.util.Comparator;
import java.util.List;

/**
 * The player's half of a conversation: whatever they type into the chat while their companion is
 * waiting on an answer.
 *
 * <p>The chat is the input rather than a command or a menu because the companion opens with a line
 * of speech, and the natural thing to do with a line of speech is answer it in words. A command
 * would make the player translate an answer into syntax first, and a menu of prepared replies —
 * which is what this replaced — makes the model write both sides of the conversation, so the player
 * never actually says anything.
 *
 * <p>Capturing a chat message means <em>taking</em> it: the message is cancelled, so it never
 * reaches the other players on a server. That is only ever done under two conditions together —
 * this player's own companion, and a dialogue of its own still open — which between them bound the
 * theft to the seconds right after the companion spoke to that one player. Anything else passes
 * straight through untouched.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DialogueChat {
    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * How far the answering companion may be. The same range the commands search, and the same
     * reasoning: the companion follows its owner around, and one that has drifted further than that
     * has taken the moment with it.
     */
    private static final double SEARCH_RANGE = 16.0D;

    private DialogueChat() {
    }

    /**
     * Turns a chat message into the answer to an open dialogue, when there is one to answer.
     *
     * <p>The dialogue comes off the table before the call goes out, so a player hammering the chat
     * cannot open a second one — the second message finds nothing waiting and goes out as ordinary
     * chat, which is the right outcome: by then the conversation is with the model, not with the
     * pending line.
     *
     * <p>Fires on the server thread, which is what makes it safe to read entities here.
     */
    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        CompanionEntity companion = findAnswering(player);
        if (companion == null) {
            return;
        }

        Dialogue dialogue = companion.getDialogue();
        if (dialogue == null) {
            return;
        }

        String answer = event.getRawText().trim();
        if (answer.isEmpty()) {
            return;
        }

        event.setCanceled(true);
        companion.setDialogue(null);

        LOGGER.info("Companion dialogue answered by {}: {}",
                player.getGameProfile().getName(), answer);
        // Echoed back by us because the event was cancelled, and in the companion's own shape: the
        // exchange should read as two people talking, not as a message that vanished.
        player.sendSystemMessage(CompanionSpeech.answer(player.getGameProfile().getName(), answer));
        CompanionSpeech.react(companion, player, dialogue, answer);
    }

    /**
     * The companion whose open dialogue this player is answering: their own, nearest first, or null
     * when none of them is waiting on anything.
     *
     * <p>Ownership is part of the search rather than a check afterwards, so another player's line is
     * never something this message could accidentally answer. A dialogue past its deadline counts as
     * no dialogue at all — {@link CompanionEntity#hasOpenDialogue} settles that — which is what lets
     * a message typed a minute too late go out as ordinary chat instead of disappearing into an
     * exchange that is over.
     */
    private static CompanionEntity findAnswering(ServerPlayer player) {
        List<CompanionEntity> candidates = player.level().getEntitiesOfClass(
                CompanionEntity.class, player.getBoundingBox().inflate(SEARCH_RANGE),
                companion -> companion.hasOpenDialogue()
                        && player.getUUID().equals(companion.getOwnerUUID()));

        return candidates.stream()
                .min(Comparator.comparingDouble(player::distanceToSqr))
                .orElse(null);
    }
}
