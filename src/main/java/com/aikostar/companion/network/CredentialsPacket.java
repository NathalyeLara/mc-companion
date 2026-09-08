package com.aikostar.companion.network;

import com.aikostar.companion.credentials.CompanionCredentials;
import com.aikostar.companion.credentials.CompanionSettings;
import com.aikostar.companion.credentials.CredentialStore;
import com.aikostar.companion.credentials.PlayerSession;
import com.mojang.logging.LogUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.slf4j.Logger;

import java.util.function.Supplier;

/**
 * A player handing the server the key it should call OpenRouter with on their behalf, along with
 * the language they want to be spoken to in and whether they want the AI called at all. Sent once
 * at login and again whenever the screen saves.
 *
 * <p>Sent even with no key: the language is a preference of a player who may never configure a key,
 * and dropping the packet on an empty key is what used to leave a Portuguese player with no way to
 * say so.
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
    /** Locale codes are {@code en_us}-shaped; nothing legitimate reaches this. */
    private static final int MAX_LANGUAGE_LENGTH = 8;

    private final String apiKey;
    private final String model;
    private final String language;
    private final boolean aiEnabled;

    public CredentialsPacket(CompanionCredentials credentials, CompanionSettings settings) {
        this(credentials.apiKey(), credentials.model(), settings.language(), settings.aiEnabled());
    }

    private CredentialsPacket(String apiKey, String model, String language, boolean aiEnabled) {
        this.apiKey = apiKey;
        this.model = model;
        this.language = language;
        this.aiEnabled = aiEnabled;
    }

    public static void encode(CredentialsPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.apiKey);
        buf.writeUtf(packet.model);
        buf.writeUtf(packet.language);
        buf.writeBoolean(packet.aiEnabled);
    }

    public static CredentialsPacket decode(FriendlyByteBuf buf) {
        // Read generously and judge in the handler: a cap enforced here would throw and drop the
        // connection, when the right answer to an oversized string is to ignore it.
        return new CredentialsPacket(buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readBoolean());
    }

    public static void handle(CredentialsPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }

            if (packet.apiKey.length() > MAX_KEY_LENGTH || packet.model.length() > MAX_MODEL_LENGTH
                    || packet.language.length() > MAX_LANGUAGE_LENGTH) {
                // The uuid, never the strings: whatever this was, it is not going in the log.
                LOGGER.warn("Discarding oversized credentials from {}", player.getUUID());
                return;
            }

            CredentialStore.put(player.getUUID(), new PlayerSession(
                    new CompanionCredentials(packet.apiKey, packet.model),
                    packet.language, packet.aiEnabled));
        });
        ctx.setPacketHandled(true);
    }
}
