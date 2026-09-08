package com.aikostar.companion.client;

import com.aikostar.companion.Companion;
import com.aikostar.companion.network.RecoveryPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A copia do cliente da contagem de recomposicao: o ultimo valor que o
 * {@link RecoveryPacket} entregou.
 *
 * <p>O HUD desenha a partir daqui e nao da entidade, pelo mesmo motivo que o {@link ClientBond}
 * existe: o Jester esta longe, morto ou num chunk descarregado exatamente durante o minuto em que a
 * contagem importa.
 *
 * <p>Limpo no logout, e nao so quando um pacote novo chega: sem isso, entrar num segundo mundo
 * mostraria a contagem do primeiro ate o servidor dizer o contrario — e num mundo onde ninguem
 * morreu o servidor nao diz nada, entao a contagem velha ficaria na tela para sempre.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientRecovery {
    /** Ticks que faltam, ou {@link RecoveryPacket#NONE}. Client thread only. */
    private static int ticks = RecoveryPacket.NONE;

    private ClientRecovery() {
    }

    /** Se o Jester do jogador esta se recompondo agora. */
    public static boolean isRecovering() {
        return ticks != RecoveryPacket.NONE;
    }

    /**
     * Ticks que faltam, nunca negativo.
     *
     * <p>Zero quer dizer que a espera acabou e ele ainda esta a caminho — o que so acontece quando
     * o corpo dele esta num chunk descarregado e o servidor ainda nao conseguiu traze-lo.
     */
    public static int ticks() {
        return Math.max(0, ticks);
    }

    /** Called from the packet handler, on the client thread. */
    public static void set(int value) {
        ticks = value;
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ticks = RecoveryPacket.NONE;
    }
}
