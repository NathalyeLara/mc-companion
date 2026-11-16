package com.aikostar.companion.entity;

import com.aikostar.companion.Companion;
import com.aikostar.companion.bind.JesterBind;
import com.aikostar.companion.credentials.CredentialStore;
import com.aikostar.companion.personality.PersonalityStore;
import com.aikostar.companion.registry.ModEntities;
import com.aikostar.companion.registry.ModItems;
import com.aikostar.companion.registry.ModSounds;
import com.aikostar.companion.speech.LocalSpeech;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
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
 * para abrir. Por isso o numero e disparado no mesmo tick em que o efeito sai, e nao depois de
 * esperar a tela limpar: ele corre atras da ultima nevoa e o dono o encontra ja em curso. Do
 * nascimento ate la o Jester fica <b>plantado</b> — nada de dar dois passos na direcao do dono no
 * meio segundo em que ja da para enxerga-lo e a coreografia ainda nao pegou.
 *
 * <p>E o dono nao anda: enquanto a cena corre, a posicao dele e reescrita todo tick junto com a
 * mira. O numero acontece num ponto so, com ele no centro do quadro.
 *
 * <p>Acabado o numero ele fala, e a cena so termina depois disso: uma abertura sorteada em
 * {@link #PERFORMANCE_END}, um respiro de tres segundos, e em {@link #BELL_TICK} a fala com que ele
 * entrega o sininho — o item chegando ao inventario <b>no mesmo tick</b> da frase que o explica.
 *
 * <p><b>O desfecho nunca se perde.</b> O vinculo e feito no segundo um e o sininho chega no onze;
 * quem deslogar, trocar de dimensao ou morrer no meio ficaria com o Jester para sempre, sem as falas
 * de estreia e sem o item que da acesso ao QnA — e uma invocacao e uma por jogador para sempre. Por
 * isso o nascimento abre uma <b>pendencia persistida</b> ({@link JesterBind#markSummonPending}) que
 * so e fechada na entrega, e qualquer saida da cena antes dela deixa a divida aberta. Ao voltar, o
 * dono recebe o desfecho sozinho — {@link #resume} —, <b>sem</b> escuro e <b>sem</b> performance:
 * ele ja viu o que viu, e repetir seria mostrar pela metade um numero que ele ja assistiu.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SummonScene {
    /** O tick em que o Jester nasce: um segundo de escuro antes de existir corpo nenhum. */
    private static final int BIRTH_TICK = 20;

    /**
     * O tick em que o blindness sai e, <b>no mesmo tick</b>, o numero comeca.
     *
     * <p>A clareada nativa ainda leva cerca de um segundo depois do efeito sair, entao o numero
     * comeca atras da ultima nevoa e o dono o encontra ja em curso. Esperar a tela limpar para so
     * entao disparar somava esse segundo a um segundo de Jester parado, e a espera se lia na tela
     * como demora — o oposto do que a cena quer.
     */
    private static final int PERFORMANCE_TICK = 40;

    /**
     * O tick em que o numero acaba. A camera e o passo do dono soltam aqui, e e aqui tambem que a
     * invulnerabilidade dos dois cai — os segundos em que o jogador nao ve perigo nem mira sao os
     * segundos em que ele nao pode morrer. E aqui que sai a abertura falada.
     */
    private static final int PERFORMANCE_END = PERFORMANCE_TICK + CompanionEntity.PERFORMANCE_TICKS;

    /**
     * Fim da cena: tres segundos de respiro depois da abertura, e entao a fala do sininho.
     *
     * <p>Do {@link #PERFORMANCE_END} em diante o jogador ja esta solto — camera livre, mundo
     * perigoso de novo. A cena continua no mapa so para ter quem conte os ticks ate esta fala.
     */
    private static final int BELL_TICK = PERFORMANCE_END + 60;

    /** O respiro entre a abertura falada e a fala do sininho: tres segundos, na cena e na retomada. */
    private static final int OUTCOME_GAP = BELL_TICK - PERFORMANCE_END;

    /** Duracao do blindness: expira sozinho no fim do escuro, mesmo que o resto da cena falhe. */
    private static final int BLINDNESS_TICKS = PERFORMANCE_TICK;

    /**
     * Sobra de silencio depois da ultima fala da cena.
     *
     * <p>Existe porque os gatilhos de ambiente <b>nao gastam</b> a chance deles quando o silencio os
     * derruba: o de bioma tenta de novo no segundo seguinte, e o tempo de permanencia dele ja venceu
     * ha muito com o Jester plantado no lugar. Sem esta sobra, a fala do sininho seria seguida na
     * hora por um comentario sobre o pantano — a mesma poluicao, dez segundos adiante.
     */
    private static final int QUIET_GRACE = 200;

    /**
     * Por quanto tempo, a partir do nascimento, a cena e dona da voz dele.
     *
     * <p>Ele nasce parado num bioma e fica parado ali: em cinco segundos o gatilho de bioma vence, e
     * a fala cairia bem em cima da abertura e da entrega do sininho. Enquanto isto corre, nada
     * automatico fala — nem bioma, nem estrutura, nem humor, nem a IA. As falas da cena passam por
     * cima porque saem por {@code force}.
     */
    private static final int QUIET_TICKS = (BELL_TICK - BIRTH_TICK) + QUIET_GRACE;

    /** A que distancia das costas dele as fagulhas saem — atras do corpo, e nao de dentro dele. */
    private static final double SPARK_BEHIND = 0.6D;

    /** Fagulhas por tick durante o numero. Poucas, porque sao cinco segundos delas sem parar. */
    private static final int SPARKS_PER_TICK = 2;

    /**
     * De quantos em quantos ticks a retomada procura o Jester de novo.
     *
     * <p>Um segundo, e pelo mesmo motivo do {@code RETRY_INTERVAL} do {@link JesterRevival}: quem
     * acabou de entrar no mundo pode estar alguns ticks a frente do chunk onde o corpo dele esta, e
     * uma entidade descarregada nao esta em level nenhum para ser encontrada.
     */
    private static final int RETRY_INTERVAL = 20;

    /**
     * A que distancia do dono o Jester conta como "por perto" para o desfecho correr.
     *
     * <p>A mesma do {@link BellReplenish}: o teleporte automatico o mantem sempre dentro disso na
     * pratica, e a distancia so existe para as falas nao sairem com ele a mil blocos.
     */
    private static final double NEARBY_RADIUS = 24.0D;

    /**
     * As cenas em andamento, por dono.
     *
     * <p>Mora na memoria de proposito: a cena dura onze segundos e nao sobrevive a um restart. O que
     * sobrevive e a <b>pendencia</b> do desfecho, que e do NBT do jogador; aqui, sair da cena no meio
     * aborta e limpa.
     */
    private static final Map<UUID, Scene> RUNNING = new HashMap<>();

    /**
     * Os desfechos sendo retomados, por dono — o relogio dos tres segundos entre as duas falas.
     *
     * <p>Tambem mora na memoria, e de novo porque quem manda e a pendencia no NBT: perder este
     * relogio num restart no maximo faz a abertura sair de novo, enquanto perder a pendencia faria o
     * sininho nunca chegar. So a segunda e irreparavel.
     */
    private static final Map<UUID, Resume> RESUMING = new HashMap<>();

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

        // A ancora e a posicao dele agora, no pouso: e nela que ele fica plantado pela cena inteira.
        RUNNING.put(owner.getUUID(), new Scene(level, mask, owner.position()));
    }

    /** A linha do tempo. Um tick do dono, um passo da cena. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer owner)) {
            return;
        }
        Scene scene = RUNNING.get(owner.getUUID());
        if (scene == null) {
            // Sem cena correndo, sobra a divida: se o desfecho deste dono ficou pendente, e aqui que
            // ele e pago.
            resume(owner);
            return;
        }

        scene.ticks++;
        if (scene.ticks == BIRTH_TICK) {
            birth(owner, scene);
        } else if (scene.ticks == PERFORMANCE_TICK) {
            // Os dois no mesmo tick: o efeito sai e o numero comeca atras da nevoa que ainda vai
            // levar um segundo para abrir.
            owner.removeEffect(MobEffects.BLINDNESS);
            perform(scene);
        } else if (scene.ticks == PERFORMANCE_END) {
            release(owner, scene);
            open(owner, jester(scene));
        } else if (scene.ticks >= BELL_TICK) {
            bell(owner, jester(scene));
            end(owner, scene);
            return;
        }

        // O dono e da cena desde o primeiro tick: a posicao dele fica presa onde a mascara caiu, e
        // a mira passa a ser reescrita assim que houver Jester para mirar. Solta no tick em que o
        // numero acaba — os tres segundos de respiro que vem depois sao dele.
        if (scene.ticks < PERFORMANCE_END) {
            hold(owner, scene);
            if (scene.ticks >= PERFORMANCE_TICK) {
                sparks(scene);
            }
        }
    }

    /**
     * Deslogar no meio: a cena morre, mas <b>nada fica pendurado no jogador</b>. Um dono que saisse
     * cego e invulneravel voltaria assim para sempre, porque as duas coisas sao salvas no NBT dele.
     *
     * <p>O desfecho que ficou faltando nao se perde: a pendencia continua aberta no NBT e
     * {@link #resume} a paga quando ele voltar.
     */
    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer owner) {
            abort(owner);
        }
    }

    /**
     * Trocar de dimensao no meio: a cena fica sem palco. O nivel dela, o Jester que nasceu e a trava
     * de camera todos apontam para o outro lado do portal, entao ela e abortada aqui em vez de
     * continuar contando ticks para um mundo que o dono deixou.
     *
     * <p>O desfecho chega do outro lado, pela pendencia: o {@link DimensionRecall} traz o Jester
     * atras do dono e a retomada espera por ele.
     */
    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer owner) {
            abort(owner);
        }
    }

    /**
     * Morrer no meio — o que exige {@code /kill}, ja que o dono e invulneravel ate
     * {@link #PERFORMANCE_END}. A cena e abortada no corpo que esta caindo, e o desfecho chega
     * depois do renascimento: a pendencia mora no subtag que o Forge copia no {@code
     * PlayerEvent.Clone}, entao ela atravessa a morte sem handler nosso.
     */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer owner) {
            abort(owner);
        }
    }

    /**
     * O dono saiu da cena antes da hora: solta tudo que ela pos nele e esquece os relogios.
     *
     * <p>Os dois relogios sao de memoria e os dois sao descartados, inclusive o da retomada — assim
     * uma retomada interrompida entre as duas falas recomeca inteira em vez de continuar de um meio
     * que ninguem mais esta vendo. Repetir a abertura e aceitavel; faltar o sininho nao e, e e so a
     * pendencia no NBT que responde por ele.
     */
    private static void abort(ServerPlayer owner) {
        Scene scene = RUNNING.get(owner.getUUID());
        if (scene != null) {
            end(owner, scene);
        }
        RESUMING.remove(owner.getUUID());
    }

    /**
     * A divida sendo paga: fala sorteada, tres segundos, fala do sininho, sininho e sino — sem escuro
     * e sem performance.
     *
     * <p>Roda no tick do <b>dono</b>, como a cena e como o {@link JesterRevival}, porque e o unico
     * relogio que com certeza esta rodando nos instantes em que isto importa: logo depois de um login,
     * de um renascimento ou de um portal, quando o Jester pode ainda nao estar carregado.
     *
     * <p>Se ele nao estiver por perto, a tentativa se repete de segundo em segundo, e a pendencia
     * continua aberta — ela so e fechada no tick em que o sininho efetivamente troca de maos. E por
     * isso que tres logins seguidos com a divida aberta dao <b>um</b> sininho: nenhum caminho entrega
     * sem fechar, e nenhum caminho fecha sem entregar.
     */
    private static void resume(ServerPlayer owner) {
        if (!JesterBind.isSummonPending(owner)) {
            return;
        }

        Resume pending = RESUMING.computeIfAbsent(owner.getUUID(), id -> new Resume());
        if (pending.ticks < 0) {
            // Ainda esperando o Jester aparecer. A primeira tentativa e no mesmo tick em que a
            // espera comeca: de quem entrou com ele do lado, o desfecho nao deve cobrar um segundo.
            if (pending.waited++ % RETRY_INTERVAL != 0) {
                return;
            }
            CompanionEntity companion = nearby(owner);
            if (companion == null) {
                return;
            }
            open(owner, companion);
            pending.ticks = 0;
            return;
        }

        if (++pending.ticks < OUTCOME_GAP) {
            return;
        }
        bell(owner, nearby(owner));
        RESUMING.remove(owner.getUUID());
    }

    /** O Jester deste dono, se estiver carregado e perto o bastante para as falas fazerem sentido. */
    @Nullable
    private static CompanionEntity nearby(ServerPlayer owner) {
        if (!(owner.level() instanceof ServerLevel level)) {
            return null;
        }
        return level.getEntities(ModEntities.COMPANION.get(), owner.getBoundingBox().inflate(NEARBY_RADIUS),
                        companion -> owner.getUUID().equals(companion.getOwnerUUID()))
                .stream()
                .findFirst()
                .orElse(null);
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
        // Plantado ate o numero comecar. Ele nasce ja vinculado e com o dono a um passo, entao a
        // goal de seguir o dono o poria a andar dentro do escuro — e a nevoa abre antes do ultimo
        // tick do escuro, o que fazia o dono pegar o fim dessa caminhada em vez de encontra-lo
        // parado. A trava e a mesma das animacoes, e a performance a reescreve com a dela por cima.
        companion.holdStill(PERFORMANCE_TICK - BIRTH_TICK);
        // E calado, pelo mesmo motivo: a cena e dona da voz dele ate o sininho trocar de maos.
        companion.getEventLog().holdSilence(QUIET_TICKS);
        scene.jester = companion.getUUID();

        // A preferencia do menu vira a personalidade deste Jester aqui, no nascimento, e nunca mais:
        // a sessao so e lida agora, entao mudar a config depois nao mexe nele.
        PersonalityStore.stampIfAbsent(level, owner.getUUID(),
                CredentialStore.get(owner.getUUID()).personality());

        JesterBind.bind(owner);
        // No mesmo tick do vinculo, e nao no fim: a divida tem de existir desde o primeiro instante
        // em que ja da para perder o desfecho. Marcar depois deixaria um buraco de dez segundos em
        // que o jogador fica com o Jester e sem nada do que vem com ele.
        JesterBind.markSummonPending(owner);

        // A apresentacao antiga morre aqui, sem nunca ter falado. O dono esta a um passo dele no
        // instante do nascimento, entao a checagem de proximidade dispararia em um ou dois ticks e
        // o jogador leria duas apresentacoes seguidas — a de sempre e a da cena. As falas da cena
        // sao inequivocamente de primeiro encontro, entao sao elas que ficam.
        companion.getFirstMeeting().markGreeted();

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
     * A trava do dono: um tick, uma reescrita da posicao <b>e</b> da mira.
     *
     * <p>Reescrever <b>todo tick</b> e o que torna a trava dura. O cliente aplica o mouse e o WASD
     * localmente, e o servidor os desfaz no tick seguinte; o resultado e um jogador que resiste e
     * volta sozinho para onde a cena o quer. O {@code teleport} do {@code connection} faz os dois de
     * uma vez, e enquanto ele nao for confirmado o servidor ignora os pacotes de movimento que o
     * cliente insistir em mandar — que e exatamente a trava pedida.
     *
     * <p>A ancora e a posicao em que o dono estava no pouso da mascara, e nao a posicao atual: o
     * numero inteiro acontece num ponto so, com o Jester centralizado no quadro. Correr para longe
     * deixou de ser possivel, entao a cena tambem nao tem mais como ser cancelada saindo dela.
     *
     * <p>Antes do nascimento nao ha para onde olhar, e a rotacao atual do dono e mantida: mexer a
     * camera dele no escuro nao apareceria na tela e so faria a mira dar um salto no instante em que
     * o Jester nascesse.
     *
     * <p>A mira e nos <b>olhos</b> dele, e nao no pe: de perto, o pitch calculado para a posicao da
     * entidade deixaria a camera apontada para o chao bem no meio do numero.
     */
    private static void hold(ServerPlayer owner, Scene scene) {
        if (owner.level() != scene.level) {
            return;
        }

        float yaw = owner.getYRot();
        float pitch = owner.getXRot();
        CompanionEntity companion = jester(scene);
        if (companion != null) {
            Vec3 line = companion.getEyePosition().subtract(owner.getEyePosition());
            double flat = Math.sqrt(line.x * line.x + line.z * line.z);
            yaw = Mth.wrapDegrees((float) (Mth.atan2(line.z, line.x) * (180.0D / Math.PI)) - 90.0F);
            pitch = Mth.wrapDegrees((float) (-(Mth.atan2(line.y, flat) * (180.0D / Math.PI))));
        }

        // Zerar o impulso junto: sem isto o dono chega ao fim da cena carregando a velocidade que
        // tinha no pouso, e sai patinando no tick em que a trava solta.
        owner.setDeltaMovement(Vec3.ZERO);
        owner.fallDistance = 0.0F;
        owner.connection.teleport(scene.anchor.x, scene.anchor.y, scene.anchor.z, yaw, pitch);
    }

    /**
     * As fagulhas de fogos que saem atras dele enquanto o numero corre.
     *
     * <p>Atras, e nao em volta: o vetor sai do yaw dele, que a performance congelou virado para o
     * dono, entao as fagulhas nascem do lado das costas e o corpo aparece recortado contra elas.
     * Nascer no meio do corpo esconderia a coreografia atras do proprio efeito.
     *
     * <p>Poucas por tick e durante os cinco segundos inteiros: o que se quer e um brilho constante
     * atras dele, nao uma explosao no primeiro tick.
     */
    private static void sparks(Scene scene) {
        CompanionEntity companion = jester(scene);
        if (companion == null) {
            return;
        }

        // O vetor para onde ele encara e (-sin, cos); atras dele e o oposto dos dois.
        float yaw = companion.getYRot() * ((float) Math.PI / 180.0F);
        double x = companion.getX() + Mth.sin(yaw) * SPARK_BEHIND;
        double z = companion.getZ() - Mth.cos(yaw) * SPARK_BEHIND;

        scene.level.sendParticles(ParticleTypes.FIREWORK, x,
                companion.getY() + companion.getBbHeight() * 0.6D, z,
                SPARKS_PER_TICK, 0.25D, 0.4D, 0.25D, 0.0D);
    }

    /**
     * {@code t=162}: acabado o numero, ele fala. Uma das tres aberturas, sorteada.
     *
     * <p>Sai por {@code force} — a versao que ignora a trava de silencio e o "meio de conversa" —
     * pelo mesmo motivo da morte e da volta do Jester: e uma fala <b>pedida pela cena</b>, e nao
     * uma sorteada pelo ambiente. Engoli-la porque algo falou vinte segundos antes custaria a
     * primeira frase que o jogador ouve dele na vida, e nao ha segunda chance.
     *
     * <p>O dono e nomeado em vez de procurado: o vinculo acabou de ser feito e o corpo pode ainda
     * nao resolver o dono pelo caminho normal.
     */
    private static void open(ServerPlayer owner, @Nullable CompanionEntity companion) {
        if (companion != null) {
            LocalSpeech.force(companion, "jester_summon", owner);
        }
    }

    /**
     * {@code t=222}: a fala do sininho, o sininho e a badalada, <b>no mesmo tick</b>.
     *
     * <p>Os tres juntos e o ponto: a frase explica o item que acabou de aparecer. Hoje o sininho
     * caia calado no tick do nascimento, e o jogador via um item surgir do nada sem saber o que era.
     *
     * <p>A fala sai antes da entrega so por ordem de leitura no chat; o inventario e o som ocorrem
     * no mesmo tick de qualquer jeito. E a entrega acontece mesmo se nao houver mais Jester nenhum
     * para falar — perder o sininho por causa de um corpo que sumiu deixaria o dono sem como chamar
     * ninguem.
     *
     * <p>Este e o <b>unico</b> lugar que entrega o sininho da invocacao, na cena e na retomada, e e
     * ele mesmo que fecha a pendencia — um passo, nao dois. E o que faz a entrega ser idempotente:
     * nao existe caminho que entregue sem fechar, nem um segundo caminho por onde um sininho a mais
     * pudesse sair.
     */
    private static void bell(ServerPlayer owner, @Nullable CompanionEntity companion) {
        if (companion != null) {
            LocalSpeech.force(companion, "jester_summon_bell", owner);
        }
        JesterBind.clearSummonPending(owner);

        ItemStack bell = new ItemStack(ModItems.SMALL_BELL.get());
        if (!owner.getInventory().add(bell)) {
            owner.drop(bell, false);
        }
        owner.serverLevel().playSound(null, owner.getX(), owner.getY(), owner.getZ(),
                ModSounds.BELL.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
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
     * {@code t=162}: o numero acabou. Solta as travas que a cena pos no mundo — camera, escuro e
     * invulnerabilidade dos dois.
     *
     * <p>A cena nao acaba aqui: ela segue mais tres segundos so contando ticks ate a fala do
     * sininho. O que acaba e o poder dela sobre o jogador, e por isso a soltura e um passo
     * separado do fim.
     *
     * <p>E tambem o unico lugar que desfaz o blindness e a invulnerabilidade, e {@link #end} passa
     * por ele, entao qualquer saida da cena — inclusive um aborto — solta tudo.
     */
    private static void release(ServerPlayer owner, Scene scene) {
        owner.removeEffect(MobEffects.BLINDNESS);
        owner.setInvulnerable(false);

        CompanionEntity companion = jester(scene);
        if (companion != null) {
            companion.setInvulnerable(false);
        }
    }

    /**
     * {@code t=222}: entregue o sininho, a cena sai do mapa e o jogador volta a ser so um jogador.
     *
     * <p>Serve tambem como aborto: soltar antes de remover garante que nem um deslogue no meio
     * deixe alguem cego e invulneravel para sempre — as duas coisas moram no NBT do jogador e
     * voltariam com ele.
     */
    private static void end(ServerPlayer owner, Scene scene) {
        release(owner, scene);
        RUNNING.remove(owner.getUUID());
    }

    /**
     * Uma cena em andamento: o relogio, a mascara que ainda espera para sumir, o corpo nascido, e o
     * ponto em que o dono fica plantado enquanto ela corre.
     */
    private static final class Scene {
        private final ServerLevel level;
        private final ItemEntity mask;
        private final Vec3 anchor;
        private int ticks;
        @Nullable
        private UUID jester;

        private Scene(ServerLevel level, ItemEntity mask, Vec3 anchor) {
            this.level = level;
            this.mask = mask;
            this.anchor = anchor;
        }
    }

    /** Um desfecho sendo retomado: a espera pelo Jester primeiro, e depois o respiro entre as falas. */
    private static final class Resume {
        /** Ticks desde a abertura falada, ou negativo enquanto o Jester ainda nao foi encontrado. */
        private int ticks = -1;

        /** Ticks gastos procurando, para a procura ser de segundo em segundo e nao de tick em tick. */
        private int waited;
    }
}
