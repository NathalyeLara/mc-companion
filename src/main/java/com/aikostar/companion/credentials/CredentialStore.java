package com.aikostar.companion.credentials;

import com.aikostar.companion.Companion;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Whose key — and which language, and whether they want the AI at all — the server is holding right
 * now, for as long as they are connected.
 *
 * <p>Memory only, on purpose: a key in the world save would be a third party's secret sitting in
 * every backup and every world download, readable with its owner offline. Nothing needs it with the
 * owner offline — {@code CompanionSpeech.fire} drops the whole line when the owner is not an online
 * {@code ServerPlayer}.
 *
 * <p>Concurrent because the two sides disagree about threads: writes arrive from the packet
 * handler's {@code enqueueWork}, reads happen wherever a call is assembled.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CredentialStore {
    private static final Map<UUID, PlayerSession> BY_PLAYER = new ConcurrentHashMap<>();

    private CredentialStore() {
    }

    /** Records what {@code player} sent. Only ever called with the sender's own uuid. */
    public static void put(UUID player, PlayerSession session) {
        BY_PLAYER.put(player, session);
    }

    /** What {@code player} sent, or {@link PlayerSession#NONE} when they have sent nothing. */
    public static PlayerSession get(UUID player) {
        if (player == null) {
            return PlayerSession.NONE;
        }
        return BY_PLAYER.getOrDefault(player, PlayerSession.NONE);
    }

    /** Forgets {@code player}'s key. */
    public static void remove(UUID player) {
        BY_PLAYER.remove(player);
    }

    /** The secret leaves with its owner — that is the entire storage policy. */
    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        remove(event.getEntity().getUUID());
    }
}
