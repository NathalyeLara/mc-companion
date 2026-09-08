package com.aikostar.companion.entity;

import com.aikostar.companion.Companion;
import com.aikostar.companion.registry.ModEntities;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

/**
 * A rede de seguranca que reune dono e Jester quando nenhum goal tem como fazer isso.
 *
 * <p>Cobre os dois casos em que o Jester nao roda goal nenhum: quando esta em <b>outra dimensao</b>
 * (o goal roda sobre a entidade no seu proprio {@code Level}, e do lado de dentro do Overworld nada
 * consegue nem enxergar que o dono foi para o Nether — o {@code getOwner()} olha os jogadores do
 * proprio level e devolve nulo, indistinguivel de "o dono saiu do jogo") e quando esta longe demais
 * para tickar, ver {@link #FAR_DISTANCE}.
 *
 * <p>Por isso a varredura e do servidor para baixo, e nao da entidade para fora: percorre os levels
 * carregados, acha os Jesters com dono e compara onde cada um esta com onde o dono dele esta. Dentro
 * da distancia em que ele tickia, quem manda continua sendo o {@code MoveToOwnerGoal} — andando, e
 * teleportando so quando andar nao resolve.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DimensionRecall {
    /**
     * De quantos em quantos ticks a varredura roda.
     *
     * <p>Dois segundos. Atravessar um portal ja tem a sua propria demora, e o pedido e que ele
     * apareça "em poucos segundos" — nao no mesmo tick, o que faria o Jester chegar antes da tela de
     * carregamento do dono terminar. Barato o suficiente para o intervalo nao precisar de config:
     * uma lista por dimensao carregada, e a lista costuma ter um elemento.
     */
    private static final int INTERVAL = 40;

    /**
     * A partir de quantos blocos o handler tambem cuida do caso da <b>mesma</b> dimensao.
     *
     * <p>Andar ate o dono e teleportar quando nao da sao trabalho dos goals — mas goal so roda se a
     * entidade tickar, e uma entidade fora da distancia de simulacao do servidor (10 chunks por
     * padrao, 160 blocos) simplesmente para de tickar. De elytra ou de barco o dono passa disso em
     * segundos, e dali em diante o Jester fica congelado no lugar sem nunca chegar a rodar o proprio
     * teleporte: exatamente o "perder o Jester vivo" que esta task existe para fechar.
     *
     * <p>128 blocos e antes do limite padrao e muito depois dos 24 do goal, entao os dois nao
     * competem: ate 128 quem resolve e o goal, andando ou teleportando; passando disso e porque ele
     * provavelmente parou de tickar.
     */
    private static final double FAR_DISTANCE = 128.0D;

    private static int ticks;

    private DimensionRecall() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (++ticks < INTERVAL) {
            return;
        }
        ticks = 0;

        MinecraftServer server = event.getServer();
        // Copiado para uma lista antes de mover qualquer um: a mudanca de dimensao tira a entidade do
        // level que esta sendo percorrido e cria outra no destino.
        List<CompanionEntity> stranded = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            stranded.addAll(level.getEntities(ModEntities.COMPANION.get(),
                    companion -> isStranded(server, companion)));
        }
        for (CompanionEntity companion : stranded) {
            recall(server, companion);
        }
    }

    /** Se este Jester esta separado do dono e nao ha ordem nem estado que justifique deixa-lo la. */
    private static boolean isStranded(MinecraftServer server, CompanionEntity companion) {
        ServerPlayer owner = ownerOf(server, companion);
        if (owner == null || owner.isSpectator()) {
            return false;
        }
        boolean separated = owner.level() != companion.level()
                || companion.distanceToSqr(owner) > FAR_DISTANCE * FAR_DISTANCE;
        if (!separated) {
            return false;
        }
        // Sentar vale entre dimensoes tambem: foi uma ordem para ficar onde esta, e atravessar um
        // portal nao a revoga. Se recompondo, idem — ele ainda nao esta em condicao de ir a lugar
        // nenhum, muito menos para outra dimensao.
        return !companion.isSitting()
                && !companion.isRecovering()
                && !companion.isPerformingAction()
                && !companion.isPassenger();
    }

    /** O dono online deste Jester, esteja ele na dimensao que estiver, ou null. */
    private static ServerPlayer ownerOf(MinecraftServer server, CompanionEntity companion) {
        UUID uuid = companion.getOwnerUUID();
        return uuid == null ? null : server.getPlayerList().getPlayer(uuid);
    }

    /**
     * Move o Jester para o level do dono e, ja la, procura chao ao lado dele.
     *
     * <p>A entidade que sai do {@code changeDimension} e <b>outra</b>: a travessia copia o NBT para
     * uma instancia nova no destino e mata a antiga. Por isso a busca de posicao segura roda sobre o
     * que voltou, e nao sobre o que entrou.
     */
    private static void recall(MinecraftServer server, CompanionEntity companion) {
        ServerPlayer owner = ownerOf(server, companion);
        if (owner == null || !(owner.level() instanceof ServerLevel destination)) {
            return;
        }

        // Mesma dimensao, so muito longe: nao ha travessia a fazer, so a busca de posicao. Passar
        // pelo changeDimension aqui destruiria e recriaria a entidade a toa.
        if (companion.level() == destination) {
            OwnerTeleport.beside(companion, owner);
            return;
        }

        Entity moved = companion.changeDimension(destination, new BesideOwner(owner));
        if (moved instanceof CompanionEntity arrived) {
            OwnerTeleport.beside(arrived, owner);
        }
    }

    /**
     * Coloca a entidade em cima do dono ao chegar, em vez de deixar o vanilla procurar um portal.
     *
     * <p>Sem isto o {@code changeDimension} tentaria achar — ou <b>cavar</b> — um portal do Nether no
     * destino, que e o comportamento certo para quem entrou num portal e o errado para quem esta
     * sendo puxado. O ajuste fino de onde ele pousa fica com o {@link OwnerTeleport} depois; aqui o
     * unico trabalho e nao aparecer a milhares de blocos dali.
     */
    private record BesideOwner(ServerPlayer owner) implements ITeleporter {
        @Override
        public Entity placeEntity(Entity entity, ServerLevel currentLevel, ServerLevel destination,
                                  float yaw, Function<Boolean, Entity> repositionEntity) {
            Entity moved = repositionEntity.apply(false);
            moved.teleportTo(this.owner.getX(), this.owner.getY(), this.owner.getZ());
            return moved;
        }
    }
}
