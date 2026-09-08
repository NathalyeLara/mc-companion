package com.aikostar.companion.network;

import com.aikostar.companion.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Quanto falta para o Jester se recompor, servidor para cliente. E o que o HUD conta.
 *
 * <p>A contagem mora no servidor, no dono, e o HUD e cliente — entao ela precisa atravessar. O que
 * ela <b>nao</b> pode atravessar e o {@code SynchedEntityData} do Jester: ele esta se recompondo no
 * spawnpoint, que e justamente onde o dono nao esta, e um dado sincronizado por uma entidade fora do
 * alcance de tracking do jogador nunca chegaria. Um pacote direto para o dono chega esteja ele onde
 * estiver.
 *
 * <p>Um por segundo, e nao um por tick: o contador mostra segundos, e sessenta pacotes de um int por
 * morte e o custo inteiro da feature na rede.
 *
 * <p>O handler chega ao cache pelo {@code ClientHooks} e pelo {@link DistExecutor}, nunca nomeando
 * uma classe de cliente aqui — esta classe e carregada nos dois lados. Mesmo desenho do
 * {@link BondPacket}.
 */
public class RecoveryPacket {
    /**
     * Valor que quer dizer "nao esta se recompondo", e o que faz o HUD sumir.
     *
     * <p>Um sentinela e nao um booleano a parte porque as duas informacoes nunca discordam: ou ha
     * uma contagem, ou nao ha nada para mostrar. Zero e um estado legitimo e diferente deste — e o
     * fim da espera, com o Jester ainda voltando.
     */
    public static final int NONE = -1;

    private final int ticks;

    public RecoveryPacket(int ticks) {
        this.ticks = ticks;
    }

    public static void encode(RecoveryPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.ticks);
    }

    public static RecoveryPacket decode(FriendlyByteBuf buf) {
        return new RecoveryPacket(buf.readVarInt());
    }

    public static void handle(RecoveryPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ClientHooks.setRecovery(packet.ticks)));
        ctx.setPacketHandled(true);
    }
}
