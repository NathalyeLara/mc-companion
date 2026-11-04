package com.aikostar.companion.network;

import com.aikostar.companion.client.ClientHooks;
import com.aikostar.companion.skin.SkinCollection;
import com.aikostar.companion.skin.SkinImage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Server to client: the player's own uploaded skins, and — when it answers an upload — how that
 * upload went.
 *
 * <p>Sent at login, dimension change and respawn (the moments the client cache dies, same as the
 * bond) and after every change. Only ever to the collection's owner: nobody else sees it.
 */
public class SkinCollectionPacket {
    private static final int MAX_NAME = 64;

    private final List<SkinCollection.Entry> entries;
    /** Hash the last upload was stored under, or null. */
    private final String uploaded;
    /** Why the last upload was refused, or null. */
    private final SkinImage.Error error;

    public SkinCollectionPacket(List<SkinCollection.Entry> entries, String uploaded, SkinImage.Error error) {
        this.entries = entries;
        this.uploaded = uploaded;
        this.error = error;
    }

    public static void encode(SkinCollectionPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.entries.size());
        for (SkinCollection.Entry entry : packet.entries) {
            buf.writeUtf(entry.hash(), 40);
            buf.writeUtf(entry.name(), MAX_NAME);
            buf.writeBoolean(entry.slim());
        }
        buf.writeUtf(packet.uploaded == null ? "" : packet.uploaded, 40);
        buf.writeBoolean(packet.error != null);
        if (packet.error != null) {
            buf.writeEnum(packet.error);
        }
    }

    public static SkinCollectionPacket decode(FriendlyByteBuf buf) {
        int size = Math.min(buf.readVarInt(), SkinCollection.MAX);
        List<SkinCollection.Entry> entries = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            entries.add(new SkinCollection.Entry(buf.readUtf(40), buf.readUtf(MAX_NAME), buf.readBoolean()));
        }
        String uploaded = buf.readUtf(40);
        SkinImage.Error error = buf.readBoolean() ? buf.readEnum(SkinImage.Error.class) : null;
        return new SkinCollectionPacket(entries, uploaded.isEmpty() ? null : uploaded, error);
    }

    public static void handle(SkinCollectionPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ClientHooks.setSkinCollection(packet.entries, packet.uploaded, packet.error)));
        ctx.setPacketHandled(true);
    }
}
