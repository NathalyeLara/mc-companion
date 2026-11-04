package com.aikostar.companion.network;

import com.aikostar.companion.client.ClientHooks;
import com.aikostar.companion.skin.SkinImage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server to client: the png behind an uploaded skin's hash, answering a {@link RequestSkinPacket}.
 * Empty bytes mean the file no longer exists.
 *
 * <p>The client checks the file again — format, size and that the bytes really hash to the name —
 * before it touches a texture: it is data off the network like any other.
 */
public class SkinDataPacket {
    private final String hash;
    private final byte[] bytes;

    public SkinDataPacket(String hash, byte[] bytes) {
        this.hash = hash;
        this.bytes = bytes;
    }

    public static void encode(SkinDataPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.hash, 40);
        buf.writeByteArray(packet.bytes);
    }

    public static SkinDataPacket decode(FriendlyByteBuf buf) {
        return new SkinDataPacket(buf.readUtf(40), buf.readByteArray(SkinImage.MAX_BYTES));
    }

    public static void handle(SkinDataPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ClientHooks.receiveSkin(packet.hash, packet.bytes)));
        ctx.setPacketHandled(true);
    }
}
