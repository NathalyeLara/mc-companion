package com.aikostar.companion.network;

import com.aikostar.companion.credentials.CompanionCredentials;
import com.aikostar.companion.credentials.CredentialStore;
import com.mojang.logging.LogUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.slf4j.Logger;

import java.util.function.Supplier;

/**
 * A player handing the server the key it should call OpenRouter with on their behalf. Sent once at
 * login and again whenever the screen saves.
 *
 * <p>The uuid is never in the body. The handler writes to {@code getSender()} and nothing else, so
 * there is no shape of this packet that lets one client configure another player.
 */
public class CredentialsPacket {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Real OpenRouter keys are far under this; anything longer is not a key. */
    private static final int MAX_KEY_LENGTH = 256;
    /** Likewise for a model slug — the longest in the catalogue is nowhere near it. */
    private static final int MAX_MODEL_LENGTH = 128;

    private final String apiKey;
    private final String model;

    public CredentialsPacket(CompanionCredentials credentials) {
        this(credentials.apiKey(), credentials.model());
    }

    private CredentialsPacket(String apiKey, String model) {
        this.apiKey = apiKey;
        this.model = model;
    }

    public static void encode(CredentialsPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.apiKey);
        buf.writeUtf(packet.model);
    }

    public static CredentialsPacket decode(FriendlyByteBuf buf) {
        // Read generously and judge in the handler: a cap enforced here would throw and drop the
        // connection, when the right answer to an oversized string is to ignore it.
        return new CredentialsPacket(buf.readUtf(), buf.readUtf());
    }

    public static void handle(CredentialsPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }

            if (packet.apiKey.length() > MAX_KEY_LENGTH || packet.model.length() > MAX_MODEL_LENGTH) {
                // The uuid, never the strings: whatever this was, it is not going in the log.
                LOGGER.warn("Discarding oversized credentials from {}", player.getUUID());
                return;
            }

            CredentialStore.put(player.getUUID(),
                    new CompanionCredentials(packet.apiKey, packet.model));
        });
        ctx.setPacketHandled(true);
    }
}
