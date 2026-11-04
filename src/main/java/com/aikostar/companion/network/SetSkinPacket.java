package com.aikostar.companion.network;

import com.aikostar.companion.ServerConfig;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.skin.JesterSkins;
import com.aikostar.companion.skin.SkinCollection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * "Apply" was pressed on the customize screen: put this skin on this Jester.
 *
 * <p>The client only names the Jester and the skin id. Everything else is decided again here —
 * the entity, the owner, the distance, whether the id exists — and the slim flag comes from the
 * registry (or, for an uploaded skin, from the sender's collection), never from the packet. Any failure is dropped silently: the button was only ever
 * active for a request that would pass, so a failure means a stale or forged packet.
 */
public class SetSkinPacket {
    /** Generous: the screen can stay open while the Jester wanders a bit. */
    private static final double REACH = 16.0D;
    /** Longer than any real id; keeps a forged packet from making the server read a huge string. */
    private static final int MAX_ID_LENGTH = 128;

    private final int entityId;
    private final String skinId;

    public SetSkinPacket(int entityId, String skinId) {
        this.entityId = entityId;
        this.skinId = skinId;
    }

    public static void encode(SetSkinPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.entityId);
        buf.writeUtf(packet.skinId, MAX_ID_LENGTH);
    }

    public static SetSkinPacket decode(FriendlyByteBuf buf) {
        return new SetSkinPacket(buf.readVarInt(), buf.readUtf(MAX_ID_LENGTH));
    }

    public static void handle(SetSkinPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }

            Entity entity = player.level().getEntity(packet.entityId);
            if (!(entity instanceof CompanionEntity companion) || !companion.isAlive()) {
                return;
            }
            if (companion.distanceToSqr(player) > REACH * REACH) {
                return;
            }
            if (!companion.canCustomize(player)) {
                return;
            }

            Optional<JesterSkins.Preset> skin = JesterSkins.find(packet.skinId);
            if (skin.isPresent()) {
                companion.setSkin(skin.get().id(), skin.get().slim());
                return;
            }

            // An uploaded skin has to be in the sender's own collection, and the Jester has to be
            // theirs for real: its owner's folder is where everyone else will fetch the file from,
            // so an ownerless Jester could not be served to anybody.
            Optional<String> hash = JesterSkins.customHash(packet.skinId);
            if (hash.isEmpty() || !ServerConfig.allowCustomSkins()
                    || !player.getUUID().equals(companion.getOwnerUUID())) {
                return;
            }
            SkinCollection.find(player, hash.get())
                    .ifPresent(entry -> companion.setSkin(entry.id(), entry.slim()));
        });
        ctx.setPacketHandled(true);
    }
}
