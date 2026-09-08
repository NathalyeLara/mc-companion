package com.aikostar.companion.network;

import com.aikostar.companion.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * The player's own state, server to client: the bond, and whether they have already summoned their
 * Jester. The only way the client ever learns either.
 *
 * <p>Both live on the server, but the things that read them are client-side and have to work with
 * the Jester far away, dead or in an unloaded chunk: the bond screen draws the bar, and the Jester
 * Mask's tooltip has to say whether it is still good for anything. A cache filled by this packet is
 * what makes that possible — see {@code client.ClientBond}.
 *
 * <p><b>The bind flag rides along with the bond rather than getting a packet of its own.</b> It is
 * one more bit on a packet that is already sent at exactly the three moments the flag would need —
 * login, dimension change and respawn — so a sibling packet would mean duplicating those three
 * handlers to carry a boolean.
 *
 * <p>The handler reaches the cache through {@code ClientHooks} and {@link DistExecutor}, never by
 * naming a client class here: this class is loaded on both sides, and a dedicated server must not
 * see {@code net.minecraft.client} types in it.
 */
public class BondPacket {
    private final int bond;
    private final boolean jesterBound;

    public BondPacket(int bond, boolean jesterBound) {
        this.bond = bond;
        this.jesterBound = jesterBound;
    }

    public static void encode(BondPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.bond);
        buf.writeBoolean(packet.jesterBound);
    }

    public static BondPacket decode(FriendlyByteBuf buf) {
        return new BondPacket(buf.readVarInt(), buf.readBoolean());
    }

    public static void handle(BondPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ClientHooks.setBond(packet.bond, packet.jesterBound)));
        ctx.setPacketHandled(true);
    }
}
