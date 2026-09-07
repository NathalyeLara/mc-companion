package com.aikostar.companion.network;

import com.aikostar.companion.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * The player's bond, server to client: one int, and the only way the client ever learns it.
 *
 * <p>The bond lives on the server, but the screen that draws it is client-side and has to open with
 * the Jester far away, dead or in an unloaded chunk. A cache filled by this packet is what makes
 * that possible — see {@code client.ClientBond}.
 *
 * <p>The handler reaches the cache through {@code ClientHooks} and {@link DistExecutor}, never by
 * naming a client class here: this class is loaded on both sides, and a dedicated server must not
 * see {@code net.minecraft.client} types in it.
 */
public class BondPacket {
    private final int bond;

    public BondPacket(int bond) {
        this.bond = bond;
    }

    public static void encode(BondPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.bond);
    }

    public static BondPacket decode(FriendlyByteBuf buf) {
        return new BondPacket(buf.readVarInt());
    }

    public static void handle(BondPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ClientHooks.setBond(packet.bond)));
        ctx.setPacketHandled(true);
    }
}
