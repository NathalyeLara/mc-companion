package com.aikostar.companion.network;

import com.aikostar.companion.ServerConfig;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.skin.JesterSkins;
import com.aikostar.companion.skin.SkinCollection;
import com.aikostar.companion.skin.SkinStorage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Client to server: "I have to draw this uploaded skin and don't have the image".
 *
 * <p>Two ways to name it. With an entity id, it is the skin a Jester in view is wearing, read out of
 * <em>that Jester's owner's</em> folder — which is how a friend, or someone who joins later, gets a
 * skin they never uploaded. With {@link #OWN_COLLECTION}, it is one of the sender's own uploads, for
 * the customize screen on a machine whose local cache does not have it.
 *
 * <p>A file that is gone answers "does not exist", and puts the thing that pointed at it right: the
 * Jester back to the default skin, or the entry out of the collection.
 */
public class RequestSkinPacket {
    /** Entity id meaning "one of my own uploads". */
    public static final int OWN_COLLECTION = -1;

    private final int entityId;
    private final String hash;

    public RequestSkinPacket(int entityId, String hash) {
        this.entityId = entityId;
        this.hash = hash;
    }

    public static void encode(RequestSkinPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.entityId);
        buf.writeUtf(packet.hash, 40);
    }

    public static RequestSkinPacket decode(FriendlyByteBuf buf) {
        return new RequestSkinPacket(buf.readVarInt(), buf.readUtf(40));
    }

    public static void handle(RequestSkinPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null || !ServerConfig.allowCustomSkins() || !JesterSkins.isValidHash(packet.hash)
                    || !SkinCollection.tryRequest(player)) {
                return;
            }
            if (packet.entityId == OWN_COLLECTION) {
                fromCollection(player, packet.hash);
            } else {
                fromEntity(player, packet.entityId, packet.hash);
            }
        });
        ctx.setPacketHandled(true);
    }

    private static void fromCollection(ServerPlayer player, String hash) {
        if (SkinCollection.find(player, hash).isEmpty()) {
            return;
        }
        Optional<byte[]> bytes = SkinStorage.read(player.server, player.getUUID(), hash);
        send(player, hash, bytes.orElse(new byte[0]));
        if (bytes.isEmpty()) {
            SkinCollection.remove(player, hash);
            SkinCollection.sync(player);
        }
    }

    private static void fromEntity(ServerPlayer player, int entityId, String hash) {
        Entity entity = player.level().getEntity(entityId);
        if (!(entity instanceof CompanionEntity companion)) {
            return;
        }
        // The Jester changed skin since the client looked: an answer for the old one would be noise.
        if (!JesterSkins.customHash(companion.getSkinId()).map(hash::equals).orElse(false)) {
            return;
        }

        UUID owner = companion.getOwnerUUID();
        Optional<byte[]> bytes = owner == null
                ? Optional.empty()
                : SkinStorage.read(player.server, owner, hash);
        send(player, hash, bytes.orElse(new byte[0]));
        if (bytes.isEmpty()) {
            companion.setSkin(JesterSkins.DEFAULT_ID, JesterSkins.DEFAULT.slim());
        }
    }

    private static void send(ServerPlayer player, String hash, byte[] bytes) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SkinDataPacket(hash, bytes));
    }
}
