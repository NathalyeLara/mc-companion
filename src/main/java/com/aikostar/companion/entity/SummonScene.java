package com.aikostar.companion.entity;

import com.aikostar.companion.Companion;
import com.aikostar.companion.bind.JesterBind;
import com.aikostar.companion.registry.ModEntities;
import com.aikostar.companion.registry.ModItems;
import com.aikostar.companion.registry.ModSounds;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A invocacao pela mascara, encenada: a tela do dono fecha em preto, o Jester nasce dentro do
 * escuro, e a tela abre com ele ja ali, de frente para o dono, fazendo o numero com a camera do
 * jogador presa nele.
 *
 * <p><b>O jogador nunca ve a aparicao.</b> E esse o ponto da cena inteira: a materializacao
 * acontece as cegas, sem som e sem particula, e o que o dono ve quando clareia e o resultado, nao o
 * truque. Por isso o nascimento e aos {@link #BIRTH_TICK} e nao no pouso.
 *
 * <p>A linha do tempo corre no {@code PlayerTickEvent} do <b>dono</b>, e nao no tick do Jester,
 * pelo mesmo motivo do {@link JesterRevival}: entre o pouso e o nascimento nao existe Jester nenhum
 * tickando — a mascara ja saiu do papel de ator e o corpo ainda nao entrou. O tick do jogador e a
 * unica coisa que roda o intervalo inteiro.
 *
 * <p>O blindness <b>nao corta seco</b>: removido o efeito, a nevoa ainda leva cerca de um segundo
 * para abrir. E por isso que ele sai em {@link #CLEAR_TICK} e nao no fim — a clareada tem de
 * terminar exatamente em {@link #PERFORMANCE_TICK}, que e onde a performance comeca. A tela abre no
 * numero.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SummonScene {
    /** O tick em que o Jester nasce: um segundo de escuro antes de existir corpo nenhum. */
    private static final int BIRTH_TICK = 20;

    /** O tick em que o blindness sai, com a clareada nativa correndo sozinha depois dele. */
    private static final int CLEAR_TICK = 40;

    /**
     * O tick em que a tela ja esta limpa e o numero comeca — a cena abre <b>no numero</b>, sem um
     * instante de Jester parado antes dele. A trava de camera comeca aqui.
     */
    private static final int PERFORMANCE_TICK = 60;

    /**
     * Fim da cena: o ultimo tick do numero. A camera solta aqui, e e aqui tambem que a
     * invulnerabilidade dos dois cai — os oito segundos inteiros em que o jogador nao ve perigo nem
     * mira sao os oito segundos em que ele nao pode morrer.
     */
    private static final int SCENE_TICKS = PERFORMANCE_TICK + CompanionEntity.PERFORMANCE_TICKS;

    /** Duracao do blindness: expira sozinho no fim do escuro, mesmo que o resto da cena falhe. */
    private static final int BLINDNESS_TICKS = PERFORMANCE_TICK;

    /**
     * As cenas em andamento, por dono.
     *
     * <p>Mora na memoria de proposito: a cena dura oito segundos e nao sobrevive a um restart. O
     * desfecho que <b>tem</b> de sobreviver — as falas e o sininho — e da task 05, e vai para o NBT
     * do jogador. Aqui, deslogar no meio aborta e limpa.
     */
    private static final Map<UUID, Scene> RUNNING = new HashMap<>();

    private SummonScene() {
    }

    /** Se a cena deste dono ja esta correndo — enquanto estiver, a mascara e da cena. */
    public static boolean isRunning(ServerPlayer owner) {
        return RUNNING.containsKey(owner.getUUID());
    }

    /**
     * {@code t=0}: a mascara pousou. O sino toca onde ela parou, a tela do dono fecha, e os dois
     * lados da cena ficam intocaveis.
     *
     * <p>O blindness e aplicado <b>so ao dono</b> e sem particula nem icone: para quem estiver
     * junto no servidor, a invocacao continua sendo uma cena visivel, e a tela preta nao vaza para
     * ninguem. Ele nasce com a duracao do escuro inteiro, e nao com a duracao ate
     * {@link #CLEAR_TICK}, para que expire sozinho caso o resto da cena nunca chegue a rodar.
     */
    public static void begin(ServerLevel level, ItemEntity mask, ServerPlayer owner) {
        if (RUNNING.containsKey(owner.getUUID())) {
            return;
        }

        level.playSound(null, mask.getX(), mask.getY(), mask.getZ(),
                ModSounds.BELL.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
        owner.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS_TICKS, 0, false, false, false));
        // Invulneravel tambem responde por "nao-alvejavel": canBeSeenAsEnemy() e falso para quem
        // esta invulneravel, entao creeper e esqueleto perto nao viram o escuro numa emboscada.
        owner.setInvulnerable(true);

        RUNNING.put(owner.getUUID(), new Scene(level, mask));
    }

    /** A linha do tempo. Um tick do dono, um passo da cena. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer owner)) {
            return;
        }
        Scene scene = RUNNING.get(owner.getUUID());
        if (scene == null) {
            return;
        }

        scene.ticks++;
        if (scene.ticks == BIRTH_TICK) {
            birth(owner, scene);
        } else if (scene.ticks == CLEAR_TICK) {
            owner.removeEffect(MobEffects.BLINDNESS);
        } else if (scene.ticks == PERFORMANCE_TICK) {
            perform(scene);
        } else if (scene.ticks >= SCENE_TICKS) {
            end(owner, scene);
            return;
        }

        // No tick em que o numero comeca a camera ja e da cena: o jogador abre os olhos mirando
        // nele, e nao no chao para onde estava olhando quando jogou a mascara.
        if (scene.ticks >= PERFORMANCE_TICK) {
            aim(owner, scene);
        }
    }

    /**
     * Deslogar no meio: a cena morre, mas <b>nada fica pendurado no jogador</b>. Um dono que saisse
     * cego e invulneravel voltaria assim para sempre, porque as duas coisas sao salvas no NBT dele.
     *
     * <p>Aqui a cena so e desfeita; o desfecho que ficou faltando — falas e sininho — e a task 05.
     */
    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer owner) {
            Scene scene = RUNNING.get(owner.getUUID());
            if (scene != null) {
                end(owner, scene);
            }
        }
    }

    /**
     * {@code t=20}: o Jester nasce dentro do escuro.
     *
     * <p>Sem som e sem particula — a materializacao e invisivel de proposito, e barulho no escuro
     * entregaria o instante que a cena existe para esconder.
     */
    private static void birth(ServerPlayer owner, Scene scene) {
        ServerLevel level = scene.level;
        CompanionEntity companion = ModEntities.COMPANION.get().create(level);
        if (companion == null) {
            return;
        }

        companion.setOwner(owner.getUUID());

        // Onde a mascara parou, se ele couber ali; senao o chao pisavel mais proximo. A mascara
        // rola para dentro de buracos, para cima de cercas e para vaos onde o corpo dele nao entra,
        // e nascer entufado num bloco estragaria justamente a imagem que o escuro preparou.
        BlockPos spot = JesterRevival.ground(level, scene.mask.blockPosition());
        if (spot == null) {
            // Nem isso: ao lado do dono. Nao e a encenacao pretendida, mas nao nascer seria queimar
            // a unica invocacao do jogador.
            companion.moveTo(owner.getX(), owner.getY(), owner.getZ(), owner.getYRot(), 0.0F);
            spawn(level, companion);
            OwnerTeleport.beside(companion, owner);
        } else {
            companion.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, 0.0F, 0.0F);
            spawn(level, companion);
        }
        // Depois de posicionado, e nunca antes: o yaw sai da posicao em que ele efetivamente parou.
        face(companion, owner);

        companion.setInvulnerable(true);
        scene.jester = companion.getUUID();

        JesterBind.bind(owner);

        ItemStack bell = new ItemStack(ModItems.SMALL_BELL.get());
        if (!owner.getInventory().add(bell)) {
            owner.drop(bell, false);
        }

        scene.mask.discard();
    }

    /**
     * {@code t=60}: o numero comeca no mesmo tick em que a tela termina de clarear.
     *
     * <p>O lado do Jester ja se cuida sozinho: {@link CompanionEntity#playPerformance()} congela o
     * yaw dele e trava o passo pelos cinco segundos, entao ele nao anda nem vira a cabeca enquanto a
     * coreografia corre.
     */
    private static void perform(Scene scene) {
        CompanionEntity companion = jester(scene);
        if (companion != null) {
            companion.playPerformance();
        }
    }

    /**
     * A trava de camera: um tick, uma mirada nos olhos do Jester.
     *
     * <p>Reescrever a mira <b>todo tick</b> e o que torna a trava dura. O cliente aplica o
     * movimento do mouse localmente, e o servidor o desfaz no tick seguinte; o resultado e uma
     * camera que resiste e volta sozinha. Vale so para a mira: o WASD continua livre, e o jogador
     * pode andar, pular e cair durante o numero — ele so faz tudo isso olhando para o Jester.
     *
     * <p>Nao solta por distancia. Correr para longe nao cancela a cena; cancela so o conforto de
     * poder olhar para onde se corre.
     *
     * <p>A mira e nos <b>olhos</b> dele, e nao no pe: de perto, o pitch calculado para a posicao da
     * entidade deixaria a camera apontada para o chao bem no meio do numero.
     */
    private static void aim(ServerPlayer owner, Scene scene) {
        CompanionEntity companion = jester(scene);
        if (companion != null && owner.level() == scene.level) {
            owner.lookAt(EntityAnchorArgument.Anchor.EYES, companion.getEyePosition());
        }
    }

    /** O corpo nascido, se ainda existe — a cena tolera nao encontrar ninguem e seguir em frente. */
    @Nullable
    private static CompanionEntity jester(Scene scene) {
        if (scene.jester == null) {
            return null;
        }
        return scene.level.getEntity(scene.jester) instanceof CompanionEntity companion ? companion : null;
    }

    /** O corpo entra no mundo. */
    private static void spawn(ServerLevel level, CompanionEntity companion) {
        companion.finalizeSpawn(level, level.getCurrentDifficultyAt(companion.blockPosition()),
                MobSpawnType.TRIGGERED, null, null);
        level.addFreshEntity(companion);
    }

    /**
     * Vira o Jester de frente para o dono.
     *
     * <p>O yaw sai da <b>posicao</b> do dono, e nao do {@code getYRot()} dele: copiar a direcao para
     * onde o jogador olha poe os dois olhando para o mesmo lado, isto e, deixa o Jester de costas
     * bem no tick em que a tela abre.
     */
    private static void face(CompanionEntity companion, ServerPlayer owner) {
        float yaw = Mth.wrapDegrees((float) (Mth.atan2(
                owner.getZ() - companion.getZ(), owner.getX() - companion.getX()) * (180.0D / Math.PI)) - 90.0F);
        companion.setYRot(yaw);
        companion.yRotO = yaw;
        companion.setYBodyRot(yaw);
        companion.setYHeadRot(yaw);
    }

    /**
     * {@code t=162}: o numero acabou. Solta as travas que a cena pos no mundo.
     *
     * <p>Tirar a cena do mapa ja solta a camera: a mira so e reescrita enquanto houver cena
     * correndo, entao o mouse volta a responder por completo no tick seguinte a este.
     *
     * <p>Serve tambem como aborto: e o unico lugar que desfaz o blindness e a invulnerabilidade,
     * entao qualquer saida da cena passa por aqui e nao deixa nada para tras.
     */
    private static void end(ServerPlayer owner, Scene scene) {
        RUNNING.remove(owner.getUUID());

        owner.removeEffect(MobEffects.BLINDNESS);
        owner.setInvulnerable(false);

        CompanionEntity companion = jester(scene);
        if (companion != null) {
            companion.setInvulnerable(false);
        }
    }

    /** Uma cena em andamento: o relogio, a mascara que ainda espera para sumir, e o corpo nascido. */
    private static final class Scene {
        private final ServerLevel level;
        private final ItemEntity mask;
        private int ticks;
        @Nullable
        private UUID jester;

        private Scene(ServerLevel level, ItemEntity mask) {
            this.level = level;
            this.mask = mask;
        }
    }
}
