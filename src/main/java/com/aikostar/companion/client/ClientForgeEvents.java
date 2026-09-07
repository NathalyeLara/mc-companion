package com.aikostar.companion.client;

import com.aikostar.companion.Companion;
import com.aikostar.companion.client.config.CredentialsFile;
import com.aikostar.companion.client.screen.CompanionBondScreen;
import com.aikostar.companion.credentials.CompanionCredentials;
import com.aikostar.companion.network.CredentialsPacket;
import com.aikostar.companion.network.ModNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge bus, client only. */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientForgeEvents {
    /**
     * How long after joining the warning is put in the chat.
     *
     * <p>Not sent from the login event itself: at that point the world is still loading and the
     * line lands behind the loading screen, where nobody reads it. Two seconds in, the player is
     * looking at the game.
     */
    private static final int WARN_DELAY_TICKS = 40;

    /** Ticks left before the no-key warning, or 0 when there is none pending. Client thread only. */
    private static int warnIn;

    private ClientForgeEvents() {
    }

    /**
     * Hands the server the key on the way in, every single time.
     *
     * <p>This is what makes the file the source of truth: the server keeps nothing between
     * sessions, so the client re-sending on login is the whole reason the player types their key
     * once in their life rather than once per world.
     *
     * <p>No key means no packet — one carrying nothing would only put an empty entry in the store —
     * and instead the warning below, which is the whole reason a player ever finds out they have
     * not configured one.
     *
     * <p>The channel check is for the server that does not have the mod at all: this is a
     * client-side screen writing a client-side file, so joining vanilla servers with it configured
     * is ordinary, and sending a packet nothing over there is registered to read is how a client
     * gets itself disconnected.
     */
    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        CompanionCredentials credentials = CredentialsFile.load();
        if (!credentials.hasKey()) {
            warnIn = WARN_DELAY_TICKS;
            return;
        }
        warnIn = 0;

        if (event.getConnection() == null
                || !ModNetwork.CHANNEL.isRemotePresent(event.getConnection())) {
            return;
        }
        ModNetwork.CHANNEL.sendToServer(new CredentialsPacket(credentials));
    }

    /** A join that ended before the warning came due takes the warning with it. */
    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        warnIn = 0;
    }

    /**
     * Says once, per join, that there is no key — and says nothing at all to the player who has
     * one.
     *
     * <p>Every join rather than once per session on purpose: whoever is set up correctly never sees
     * this line in their life, and whoever is not cannot forget about it. It does not ask the
     * server whether a companion exists — that would take a packet, and the answer would be wrong
     * for a companion sitting in an unloaded chunk.
     */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || warnIn == 0) {
            return;
        }
        if (--warnIn > 0) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(Component.translatable("message.companion.no_api_key")
                    .withStyle(ChatFormatting.YELLOW), false);
        }
    }

    /**
     * Opens the bond screen on the key.
     *
     * <p>End of the tick with no screen open, which is the Forge pattern: reading a binding while
     * a menu is up would fire it from inside the chat box or the inventory.
     *
     * <p>It opens with no questions asked — no distance check, no companion lookup, no packet. The
     * bond it draws is the client's own cache, so there is nothing to wait for.
     */
    @SubscribeEvent
    public static void onClientTickKeys(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || minecraft.screen != null
                || minecraft.player == null) {
            return;
        }

        boolean pressed = false;
        while (CompanionKeys.BOND_SCREEN.consumeClick()) {
            pressed = true;
        }
        if (pressed) {
            CompanionBondScreen.open();
        }
    }
}
