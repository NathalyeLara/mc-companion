package com.aikostar.companion.entity;

import com.aikostar.companion.Companion;
import com.aikostar.companion.network.ModNetwork;
import com.aikostar.companion.network.RecoveryPacket;
import com.aikostar.companion.registry.ModEntities;
import com.aikostar.companion.registry.ModParticles;
import com.aikostar.companion.registry.ModSounds;
import com.aikostar.companion.speech.LocalSpeech;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * A morte do Jester e a volta dele: ele morre normalmente, e volta sozinho.
 *
 * <p>Nada de mascara gasta e nada de Jester amnesico. O vinculo mora no jogador e sobrevive a
 * qualquer coisa, mas <b>todo o resto mora no Jester</b> — humor, saciedade, preferencias,
 * memorias, gatilhos, log de falas — e morreria com ele. Num mod cujo coracao e o vinculo, voltar
 * sem memoria e pior do que nao voltar; entao o NBT inteiro e capturado antes da remocao e
 * recarregado no corpo novo, que por isso e o mesmo Jester e nao um parecido.
 *
 * <p>A encenacao e o ponto: ele reaparece no <b>spawnpoint do dono</b>, na hora, e fica la
 * {@link #RECOVERY_TICKS} se recompondo — vivo, parado, sem seguir ninguem. Quem estiver na propria
 * base na hora ve ele se materializar ali. So quando o minuto acaba ele teleporta para o lado do
 * dono, esteja o dono onde estiver.
 *
 * <p><b>Nada aqui e feito duas vezes.</b> Quem recria e sempre {@link #revive}, e ela so age com a
 * sepultura sem corpo anotado ({@code Grave.revived() == null}). O evento de morte disparando duas
 * vezes, um login no meio da contagem ou um chunk que voltou nao produzem um segundo Jester.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class JesterRevival {
    /** Quanto dura a recomposicao: um minuto. */
    public static final int RECOVERY_TICKS = 60 * 20;

    /**
     * De quantos em quantos ticks a volta e tentada de novo depois que a contagem zerou.
     *
     * <p>Zerar nao garante que da para terminar: se o dono estiver longe do proprio spawnpoint, o
     * chunk onde o Jester se recompoe pode estar descarregado, e uma entidade descarregada nao esta
     * em level nenhum para ser teleportada. A contagem entao passa a andar no negativo e a tentativa
     * se repete de segundo em segundo — a sepultura so e fechada quando ele efetivamente chega.
     */
    private static final int RETRY_INTERVAL = 20;

    /**
     * De quantos em quantos ticks a contagem e mandada para o HUD do dono.
     *
     * <p>Uma vez por segundo, que e a unidade que o contador mostra: mandar por tick seria vinte
     * vezes o trafego para desenhar exatamente os mesmos numeros.
     */
    private static final int SYNC_INTERVAL = 20;

    /** A fala do instante em que ele cai, e a do instante em que ele volta. */
    private static final String POOL_DEATH = "jester_death";
    private static final String POOL_RETURN = "jester_return";

    /** Quantas particulas a materializacao solta. */
    private static final int RETURN_PARTICLES = 16;

    /** Raio horizontal, subida e descida da busca por chao em volta do spawnpoint. */
    private static final int SPREAD = 2;
    private static final int RISE = 1;
    private static final int DROP = 3;

    /**
     * O que e apagado do NBT capturado antes de ele virar um Jester vivo de novo.
     *
     * <p>Sao os campos do <i>corpo</i>, nao os da <i>pessoa</i>. O UUID e o mais importante deles:
     * o cadaver ainda esta no mundo tocando a animacao de morte quando o novo entra, e duas
     * entidades com o mesmo id fariam a segunda ser recusada em silencio. Vida, DeathTime e
     * HurtTime o trariam de volta morrendo; fogo e queda o trariam de volta queimando e caindo;
     * posicao e movimento sao decididos aqui.
     */
    private static final String[] CORPSE_KEYS = {
            "UUID", "Pos", "Motion", "Fire", "FallDistance", "Health", "DeathTime", "HurtTime",
            "HurtByTimestamp", "AbsorptionAmount", "Passengers", "PortalCooldown"
    };

    private JesterRevival() {
    }

    /**
     * Guarda o Jester que morreu. O evento <b>nao</b> e cancelado: ele morre para valer, com som,
     * animacao e drops.
     */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof CompanionEntity companion)) {
            return;
        }
        MinecraftServer server = companion.getServer();
        UUID ownerId = companion.getOwnerUUID();
        // Sem dono nao ha para quem voltar nem onde guardar: um Jester de spawn egg solto no mundo
        // morre como qualquer mob. getServer() ja e nulo do lado do cliente.
        if (server == null || ownerId == null) {
            return;
        }

        // Antes da remocao, enquanto ele ainda e ele.
        CompoundTag nbt = companion.saveWithoutId(new CompoundTag());
        for (String key : CORPSE_KEYS) {
            nbt.remove(key);
        }

        JesterGraveyard graveyard = JesterGraveyard.of(server);
        graveyard.bury(ownerId, nbt, RECOVERY_TICKS);

        // Dono online: ele ja reaparece no spawnpoint. Offline, a sepultura espera — quem entrar
        // depois recria pelo tick do proprio jogador.
        ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
        if (owner == null) {
            return;
        }

        // A fala sai do Jester que esta caindo, e sai <b>mesmo com o dono longe ou em outra
        // dimensao</b> — e ali que ela mais importa, porque e ali que o dono nao tem como ver o que
        // aconteceu. Sem ela, o minuto de ausencia e indistinguivel de "perdi ele para sempre", e o
        // jogador vai procurar o corpo achando que e bug.
        LocalSpeech.force(companion, POOL_DEATH, owner);
        revive(owner, graveyard);
    }

    /**
     * A contagem, e as duas coisas que ela decide: quando recriar e quando trazer de volta.
     *
     * <p>Roda no tick do <b>dono</b>, e nao no do Jester, porque e o dono que precisa estar online
     * para o tempo passar — deslogar congela a espera e entrar retoma de onde parou. E porque nos
     * dois momentos em que nao existe Jester nenhum tickando (morreu com o dono fora, ou o dono
     * acabou de entrar) o tick do jogador e a unica coisa que ainda roda.
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer owner)) {
            return;
        }
        MinecraftServer server = owner.getServer();
        if (server == null) {
            return;
        }

        JesterGraveyard graveyard = JesterGraveyard.of(server);
        JesterGraveyard.Grave grave = graveyard.grave(owner.getUUID());
        if (grave == null) {
            return;
        }

        // Morreu com o dono fora: e agora, no primeiro tick dele em jogo, que o Jester aparece no
        // spawnpoint — e so agora que a contagem comeca.
        if (grave.revived() == null) {
            revive(owner, graveyard);
            return;
        }

        int ticks = grave.ticks() - 1;
        if (ticks > 0) {
            graveyard.setTicks(owner.getUUID(), ticks);
            if (ticks % SYNC_INTERVAL == 0) {
                sync(owner, ticks);
            }
            return;
        }

        if (ticks % RETRY_INTERVAL == 0 && finish(server, owner, grave.revived())) {
            graveyard.clear(owner.getUUID());
            sync(owner, RecoveryPacket.NONE);
            return;
        }
        graveyard.setTicks(owner.getUUID(), ticks);
        // A espera acabou e ele ainda nao chegou — corpo em chunk descarregado. O HUD passa a
        // mostrar so a frase, sem numero, ate a tentativa dar certo.
        if (ticks % SYNC_INTERVAL == 0) {
            sync(owner, 0);
        }
    }

    /** Manda a contagem para o HUD do dono. */
    private static void sync(ServerPlayer owner, int ticks) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> owner), new RecoveryPacket(ticks));
    }

    /**
     * Recria o Jester no spawnpoint do dono, com tudo que ele era, se recompondo.
     *
     * <p>A flag {@code isRecovering} e o que faz a espera existir: sem ela o teleporte automatico o
     * poria ao lado do dono no primeiro tick e o minuto simplesmente nao aconteceria.
     */
    private static void revive(ServerPlayer owner, JesterGraveyard graveyard) {
        JesterGraveyard.Grave grave = graveyard.grave(owner.getUUID());
        if (grave == null || grave.revived() != null) {
            return;
        }

        Spot spot = findSpot(owner);
        ServerLevel level = spot == null ? owner.serverLevel() : spot.level();
        CompanionEntity companion = ModEntities.COMPANION.get().create(level);
        if (companion == null) {
            return;
        }

        // Copia porque a sepultura continua guardando o original ate ele chegar ao dono: o load
        // mexe no que recebe, e uma segunda tentativa precisa do tag intacto.
        companion.load(grave.nbt().copy());
        companion.setOwner(owner.getUUID());
        // Sentar era uma ordem para esperar num lugar onde ele ja nao esta — e morrer, como qualquer
        // pancada, ja tira ele do chao (ver CompanionEntity.hurt).
        companion.setSitting(false);
        companion.setDeltaMovement(Vec3.ZERO);
        companion.setHealth(companion.getMaxHealth());
        companion.setRecovering(true);

        if (spot == null) {
            // Nem spawnpoint nem spawn do mundo serviram: nasce junto do dono. Nao e a encenacao
            // pretendida, mas some-lo por nao achar chao seria pior.
            companion.moveTo(owner.getX(), owner.getY(), owner.getZ(), owner.getYRot(), 0.0F);
            level.addFreshEntity(companion);
            OwnerTeleport.beside(companion, owner);
        } else {
            companion.moveTo(spot.pos().getX() + 0.5D, spot.pos().getY(), spot.pos().getZ() + 0.5D,
                    owner.getYRot(), 0.0F);
            level.addFreshEntity(companion);
        }

        graveyard.markRevived(owner.getUUID(), companion.getUUID(), RECOVERY_TICKS);
        // O minuto cheio na hora, e nao no primeiro multiplo de segundo: o HUD tem que aparecer
        // junto com a fala da morte, senao ha um buraco entre "ele caiu" e "esta voltando".
        sync(owner, RECOVERY_TICKS);
    }

    /**
     * Fim da espera: ele volta a ser ele e vai para o lado do dono.
     *
     * @return se deu para terminar. Falso quer dizer que o corpo recriado nao esta carregado agora
     *         — quem chamou tenta de novo mais tarde, em vez de fechar a sepultura e perde-lo.
     */
    private static boolean finish(MinecraftServer server, ServerPlayer owner, UUID jesterId) {
        for (ServerLevel level : server.getAllLevels()) {
            if (!(level.getEntity(jesterId) instanceof CompanionEntity companion) || !companion.isAlive()) {
                continue;
            }
            companion.setRecovering(false);
            // Em outra dimensao nao ha teleporte a fazer daqui; com a flag desligada o
            // DimensionRecall passa a enxerga-lo e o traz na varredura seguinte.
            OwnerTeleport.beside(companion, owner);
            materialize(level, companion);
            LocalSpeech.force(companion, POOL_RETURN, owner);
            return true;
        }
        return false;
    }

    /**
     * O som e as particulas da volta, na posicao em que ele acabou de parar.
     *
     * <p>Aparecer do nada e em silencio ao lado do dono se le como um bug de spawn. E o mesmo sino da
     * invocacao pela mascara de proposito: as duas vezes que ele se materializa do nada soam iguais.
     */
    private static void materialize(ServerLevel level, CompanionEntity companion) {
        level.playSound(null, companion.getX(), companion.getY(), companion.getZ(),
                ModSounds.BELL.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
        level.sendParticles(ModParticles.STAR.get(), companion.getX(), companion.getY() + 0.6D,
                companion.getZ(), RETURN_PARTICLES, 0.4D, 0.6D, 0.4D, 0.0D);
    }

    /** Onde o Jester se recompoe: o spawnpoint do dono, o spawn do mundo, ou lugar nenhum. */
    @Nullable
    private static Spot findSpot(ServerPlayer owner) {
        MinecraftServer server = owner.getServer();
        if (server == null) {
            return null;
        }

        ServerLevel respawnLevel = server.getLevel(owner.getRespawnDimension());
        BlockPos respawn = owner.getRespawnPosition();
        if (respawnLevel != null && respawn != null) {
            // O ultimo argumento e "esta vivo": e ele que impede a cama ou a ancora de serem gastas
            // por este uso. O Jester nascer ali nao pode custar a carga da ancora do dono.
            Optional<Vec3> stand = Player.findRespawnPositionAndUseSpawnBlock(
                    respawnLevel, respawn, owner.getRespawnAngle(), owner.isRespawnForced(), true);
            if (stand.isPresent()) {
                BlockPos ground = ground(respawnLevel, BlockPos.containing(stand.get()));
                if (ground != null) {
                    return new Spot(respawnLevel, ground);
                }
            }
        }

        // Sem cama, com a cama quebrada ou sem lugar bom em volta dela: o spawn do mundo, que e para
        // onde o proprio dono iria.
        ServerLevel overworld = server.overworld();
        BlockPos ground = ground(overworld, overworld.getSharedSpawnPos());
        return ground == null ? null : new Spot(overworld, ground);
    }

    /**
     * O chao pisavel mais proximo de {@code around}, ou nulo.
     *
     * <p>A caixa e apertada e as posicoes sao testadas da mais perto para a mais longe: aparecer
     * "no spawnpoint" e a mecanica, e um Jester que nascesse dez blocos ao lado dentro de uma
     * parede nao seria o que o dono foi ver. O teste e o mesmo do teleporte
     * ({@link OwnerTeleport}): {@link BlockPathTypes#WALKABLE} descarta lava, fogo e ar sem chao, e
     * a caixa de colisao livre descarta ficar preso dentro de um bloco.
     *
     * <p>Visivel para o pacote porque a {@link SummonScene} precisa da mesma busca, pelo mesmo
     * motivo: a mascara tambem para em buraco, em cima de cerca e em vao onde o corpo nao cabe.
     */
    @Nullable
    static BlockPos ground(ServerLevel level, BlockPos around) {
        List<BlockPos> candidates = new ArrayList<>();
        for (int dx = -SPREAD; dx <= SPREAD; dx++) {
            for (int dz = -SPREAD; dz <= SPREAD; dz++) {
                for (int dy = -DROP; dy <= RISE; dy++) {
                    candidates.add(around.offset(dx, dy, dz));
                }
            }
        }
        candidates.sort(Comparator.comparingDouble(pos -> pos.distSqr(around)));

        for (BlockPos pos : candidates) {
            if (isSafe(level, pos)) {
                return pos;
            }
        }
        return null;
    }

    /** Chao solido, corpo cabendo, e nada que machuque. */
    private static boolean isSafe(ServerLevel level, BlockPos pos) {
        if (WalkNodeEvaluator.getBlockPathTypeStatic(level, pos.mutable()) != BlockPathTypes.WALKABLE) {
            return false;
        }
        if (level.getBlockState(pos.below()).getBlock() instanceof LeavesBlock) {
            return false;
        }
        return level.noCollision(ModEntities.COMPANION.get()
                .getAABB(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D));
    }

    /** Um lugar concreto para nascer: o level e o bloco em cujo topo ele fica de pe. */
    private record Spot(ServerLevel level, BlockPos pos) {
    }
}
