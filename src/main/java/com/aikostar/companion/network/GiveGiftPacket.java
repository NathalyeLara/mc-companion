package com.aikostar.companion.network;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * "Dar presente" was pressed in the action menu: hand the companion one item off the main hand.
 *
 * <p>The client only says which companion it means. Who owns it, how far away it is and whether
 * the present is accepted are all decided here — the client does not know the owner (the uuid
 * never leaves the server), and a packet is no promise that the player is still standing there.
 */
public class GiveGiftPacket {
    /** How far the player may be from the companion and still hand it something. */
    private static final double REACH = 8.0D;

    private final int entityId;

    public GiveGiftPacket(int entityId) {
        this.entityId = entityId;
    }

    public static void encode(GiveGiftPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.entityId);
    }

    public static GiveGiftPacket decode(FriendlyByteBuf buf) {
        return new GiveGiftPacket(buf.readVarInt());
    }

    public static void handle(GiveGiftPacket packet, Supplier<NetworkEvent.Context> context) {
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
            if (!companion.acceptsGiftsFrom(player)) {
                // The one refusal worth saying out loud: the button is there, it just is not the
                // player's companion to give to.
                player.displayClientMessage(Component.translatable("message.companion.not_owner"), true);
                return;
            }

            ItemStack held = player.getMainHandItem();
            if (held.isEmpty()) {
                return;
            }

            // One unit off the stack, whatever its size — the present is the item, not the pile.
            ItemStack present = held.copy();
            present.setCount(1);
            if (companion.receiveGift(player, present) && !player.getAbilities().instabuild) {
                held.shrink(1);
            }
        });
        ctx.setPacketHandled(true);
    }
}
