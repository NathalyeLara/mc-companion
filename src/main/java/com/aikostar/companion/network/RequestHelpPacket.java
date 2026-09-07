package com.aikostar.companion.network;

import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.entity.HelpStrike;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * "Pedir ajuda" foi apertado: o Jester levanta o martelo e os monstros em volta do jogador caem.
 *
 * <p>O cliente so diz de qual Jester esta falando. Se ele e do jogador, se esta perto, se ja pode e
 * quem morre sao todas decisoes daqui — o cliente nao conhece o dono (o uuid nunca sai do servidor)
 * e um pacote nao e promessa nenhuma de que o jogador ainda esta onde estava.
 *
 * <p>Toda recusa vira uma frase na barra de acao. Um botao apertado no meio de uma briga que nao
 * faca nada e nao diga nada e indistinguivel de um bug.
 */
public class RequestHelpPacket {
    /** De quao longe do Jester o jogador pode apertar. O {@link HelpStrike} revalida o dele. */
    private static final double REACH = 16.0D;

    private final int entityId;

    public RequestHelpPacket(int entityId) {
        this.entityId = entityId;
    }

    public static void encode(RequestHelpPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.entityId);
    }

    public static RequestHelpPacket decode(FriendlyByteBuf buf) {
        return new RequestHelpPacket(buf.readVarInt());
    }

    public static void handle(RequestHelpPacket packet, Supplier<NetworkEvent.Context> context) {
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
                player.displayClientMessage(Component.translatable("message.companion.not_owner"), true);
                return;
            }

            HelpStrike help = companion.getHelpStrike();
            switch (help.request(player)) {
                case STRUCK -> {
                    // O que aconteceu esta na tela: a animacao, o confete e os corpos. Dizer tambem
                    // seria repetir o que o jogador acabou de ver.
                }
                case ON_COOLDOWN -> player.displayClientMessage(
                        Component.translatable("message.companion.help.cooldown",
                                String.format("%.1f", help.remainingCooldown() / 20.0D)), true);
                case BUSY -> player.displayClientMessage(
                        Component.translatable("message.companion.help.busy"), true);
                case TOO_FAR -> player.displayClientMessage(
                        Component.translatable("message.companion.help.too_far"), true);
                case NO_TARGETS -> player.displayClientMessage(
                        Component.translatable("message.companion.help.no_targets"), true);
            }
        });
        ctx.setPacketHandled(true);
    }
}
