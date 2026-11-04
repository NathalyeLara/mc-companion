package com.aikostar.companion.network;

import com.aikostar.companion.ServerConfig;
import com.aikostar.companion.skin.SkinCollection;
import com.aikostar.companion.skin.SkinImage;
import com.aikostar.companion.skin.SkinStorage;
import com.mojang.logging.LogUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.function.Supplier;

/**
 * Client to server: a png the player picked, to add to their skin collection.
 *
 * <p>The whole file in one packet — a 64×64 png fits under the payload cap with room to spare.
 * The client already checked it, but the server decodes it again from scratch: nothing about the
 * file is trusted, not the size, not the format, not the slim flag (which is never sent at all).
 *
 * <p>Uploading does not dress the Jester. It only adds a card; "Apply" is still a separate
 * {@link SetSkinPacket}.
 */
public class UploadSkinPacket {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_NAME = 128;

    private final byte[] bytes;
    private final String name;

    public UploadSkinPacket(byte[] bytes, String name) {
        this.bytes = bytes;
        this.name = name;
    }

    public static void encode(UploadSkinPacket packet, FriendlyByteBuf buf) {
        buf.writeByteArray(packet.bytes);
        buf.writeUtf(packet.name, MAX_NAME);
    }

    public static UploadSkinPacket decode(FriendlyByteBuf buf) {
        return new UploadSkinPacket(buf.readByteArray(SkinImage.MAX_BYTES), buf.readUtf(MAX_NAME));
    }

    public static void handle(UploadSkinPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                receive(player, packet);
            }
        });
        ctx.setPacketHandled(true);
    }

    private static void receive(ServerPlayer player, UploadSkinPacket packet) {
        if (!ServerConfig.allowCustomSkins()) {
            SkinCollection.reply(player, null, SkinImage.Error.DISABLED);
            return;
        }
        if (!SkinCollection.tryStartUpload(player)) {
            SkinCollection.reply(player, null, SkinImage.Error.COOLDOWN);
            return;
        }

        SkinImage.Check check = SkinImage.check(packet.bytes);
        if (!check.ok()) {
            SkinCollection.reply(player, null, check.error());
            return;
        }

        String hash = SkinImage.sha1(packet.bytes);
        // The same png twice is not a second card: answer as if it had just been stored, so the
        // screen selects the card that already exists.
        if (SkinCollection.find(player, hash).isPresent()) {
            SkinCollection.reply(player, hash, null);
            return;
        }
        if (SkinCollection.get(player).size() >= SkinCollection.MAX) {
            SkinCollection.reply(player, null, SkinImage.Error.FULL);
            return;
        }

        try {
            SkinStorage.write(player.server, player.getUUID(), hash, packet.bytes);
        } catch (IOException e) {
            LOGGER.warn("Could not store skin {} for {}", hash, player.getGameProfile().getName(), e);
            SkinCollection.reply(player, null, SkinImage.Error.FAILED);
            return;
        }
        SkinCollection.add(player, new SkinCollection.Entry(hash, SkinCollection.cleanName(packet.name), check.slim()));
        SkinCollection.reply(player, hash, null);
    }
}
