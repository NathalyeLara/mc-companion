package com.aikostar.companion.network;

import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.skin.JesterSkins;
import com.aikostar.companion.skin.SkinCollection;
import com.aikostar.companion.skin.SkinStorage;
import com.mojang.logging.LogUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Client to server: the trash can on an uploaded skin's card. Deletes the file and the entry.
 *
 * <p>Refused while a loaded Jester of this player wears the skin — the screen already greys the
 * trash out in that case, this is the server not taking its word for it. A Jester in an unloaded
 * chunk can slip past; it then finds its file missing the next time someone asks for it, and goes
 * back to the default skin (see {@link RequestSkinPacket}).
 */
public class DeleteSkinPacket {
    private final String hash;

    public DeleteSkinPacket(String hash) {
        this.hash = hash;
    }

    public static void encode(DeleteSkinPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.hash, 40);
    }

    public static DeleteSkinPacket decode(FriendlyByteBuf buf) {
        return new DeleteSkinPacket(buf.readUtf(40));
    }

    public static void handle(DeleteSkinPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null || SkinCollection.find(player, packet.hash).isEmpty()) {
                return;
            }
            // isWorn varre todas as entidades de todas as dimensoes: o mesmo limite dos pedidos de
            // skin impede um cliente modificado de mandar isto em serie e travar o servidor.
            if (!SkinCollection.tryRequest(player)) {
                return;
            }
            if (isWorn(player, JesterSkins.customId(packet.hash))) {
                SkinCollection.sync(player);
                return;
            }
            try {
                SkinStorage.delete(player.server, player.getUUID(), packet.hash);
            } catch (IOException e) {
                LogUtils.getLogger().warn("Could not delete skin {}", packet.hash, e);
            }
            SkinCollection.remove(player, packet.hash);
            SkinCollection.sync(player);
        });
        ctx.setPacketHandled(true);
    }

    private static boolean isWorn(ServerPlayer player, String skinId) {
        UUID owner = player.getUUID();
        for (ServerLevel level : player.server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof CompanionEntity companion
                        && owner.equals(companion.getOwnerUUID())
                        && skinId.equals(companion.getSkinId())) {
                    return true;
                }
            }
        }
        return false;
    }
}
