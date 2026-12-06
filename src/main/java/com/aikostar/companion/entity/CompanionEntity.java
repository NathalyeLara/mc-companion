package com.aikostar.companion.entity;

import com.aikostar.companion.Config;
import com.aikostar.companion.bond.Bond;
import com.aikostar.companion.client.ClientHooks;
import com.aikostar.companion.credentials.CredentialStore;
import com.aikostar.companion.entity.goal.ApproachOwnerGoal;
import com.aikostar.companion.entity.goal.AvoidDangerGoal;
import com.aikostar.companion.entity.goal.ComeGoal;
import com.aikostar.companion.entity.goal.DefendGoal;
import com.aikostar.companion.entity.goal.FollowOwnerGoal;
import com.aikostar.companion.entity.goal.HuntGoal;
import com.aikostar.companion.entity.goal.InvestigateGoal;
import com.aikostar.companion.entity.goal.PickupItemGoal;
import com.aikostar.companion.entity.goal.RecoverGoal;
import com.aikostar.companion.entity.goal.SitGoal;
import com.aikostar.companion.entity.goal.StareBackGoal;
import com.aikostar.companion.entity.goal.HeavyAttackGoal;
import com.aikostar.companion.entity.goal.WanderWhenBoredGoal;
import com.aikostar.companion.gift.GiftReaction;
import com.aikostar.companion.gift.GiftTable;
import com.aikostar.companion.memory.MemoryLog;
import com.aikostar.companion.memory.MemoryTriggers;
import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;
import com.aikostar.companion.personality.Personality;
import com.aikostar.companion.personality.PersonalityStore;
import com.aikostar.companion.preference.PreferenceLog;
import com.aikostar.companion.registry.ModItems;
import com.aikostar.companion.registry.ModParticles;
import com.aikostar.companion.satiety.FoodValue;
import com.aikostar.companion.satiety.SatietyStage;
import com.aikostar.companion.satiety.SatietyState;
import com.aikostar.companion.sound.IdleSounds;
import com.aikostar.companion.skin.JesterSkins;
import com.aikostar.companion.speech.Acquaintance;
import com.aikostar.companion.speech.AttackSpeech;
import com.aikostar.companion.speech.BiomeTrigger;
import com.aikostar.companion.speech.CompanionEventLog;
import com.aikostar.companion.speech.Dialogue;
import com.aikostar.companion.speech.FirstMeeting;
import com.aikostar.companion.speech.FoodSpeech;
import com.aikostar.companion.speech.GiftPacing;
import com.aikostar.companion.speech.IdleChatter;
import com.aikostar.companion.speech.StareSpeech;
import com.aikostar.companion.speech.LocalSpeech;
import com.aikostar.companion.speech.RecentLines;
import com.aikostar.companion.speech.CompanionSpeech;
import com.aikostar.companion.speech.StructureTrigger;
import com.aikostar.companion.speech.WeaponSpeech;
import com.aikostar.companion.speech.SpeechEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class CompanionEntity extends PathfinderMob implements GeoEntity {
    private static final RawAnimation BOB = RawAnimation.begin().thenLoop("animation.companion.bob");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.companion.walk");
    private static final RawAnimation CROUCH_IDLE = RawAnimation.begin().thenLoop("crouching_pose");
    private static final RawAnimation CROUCH_WALK = RawAnimation.begin().thenLoop("animation.companion.crouchWalk");
    private static final RawAnimation HITKILL = RawAnimation.begin().thenPlay("animation.companion.hitkill");
    private static final RawAnimation SWING = RawAnimation.begin().thenPlay("animation.companion.swing");
    private static final RawAnimation SITTING = RawAnimation.begin().thenPlay("animation.companion.sitting");
    private static final RawAnimation IDLE_SITTING = RawAnimation.begin().thenLoop("animation.companion.idleSitting");
    private static final RawAnimation HEAVY_SWING = RawAnimation.begin().thenPlay("animation.companion.heavySwing");
    private static final RawAnimation PERFORMANCE = RawAnimation.begin().thenPlay("animation.companion.performance");

    /** Nome do controller das animacoes disparadas de fora, e da propria hitkill dentro dele. */
    public static final String ACTION_CONTROLLER = "action";
    public static final String HITKILL_TRIGGER = "hitkill";

    /**
     * Controller e trigger do swing, separados dos da hitkill por causa da velocidade: o
     * {@code setAnimationSpeed} vale para o controller inteiro, e o swing toca no tempo em que foi
     * animado enquanto a hitkill corre acelerada.
     */
    public static final String SWING_CONTROLLER = "swing";
    public static final String SWING_TRIGGER = "swing";

    /**
     * Controller e trigger do sentar e do golpe pesado.
     *
     * <p>Cada um no seu porque os dois tocam na velocidade em que foram animados e coreografam o
     * boneco inteiro. Registrados depois do "main", entao enquanto eles rodam sao eles que mandam
     * nos bones — o que faz a transicao de sentar aparecer por cima do idle sentado que o main ja
     * escolheu no mesmo tick.
     */
    public static final String SIT_CONTROLLER = "sit";
    public static final String SIT_TRIGGER = "sit";
    public static final String HEAVY_SWING_CONTROLLER = "heavySwing";
    public static final String HEAVY_SWING_TRIGGER = "heavySwing";

    /**
     * Controller e trigger da performance: os cinco segundos de numero que o Jester faz.
     *
     * <p>No mesmo molde do golpe pesado — controller proprio, velocidade animada, corpo inteiro
     * coreografado — porque ela escreve cabeca, corpo, bracos e pernas. Por enquanto so o comando de
     * debug a dispara.
     */
    public static final String PERFORMANCE_CONTROLLER = "performance";
    public static final String PERFORMANCE_TRIGGER = "performance";

    /**
     * Quanto mais rapido a hitkill toca do que foi animada. Este e o unico botao: a duracao da
     * trava e o instante do golpe saem dele por divisao, entao mexer aqui move os tres juntos e
     * nao ha como o dano sair fora do tempo da animacao.
     */
    private static final double HITKILL_SPEED = 1.5D;

    /** Duracao da hitkill no arquivo, em segundos, e o instante em que a mao chega no alvo. */
    private static final double HITKILL_SECONDS = 3.625D;
    private static final double HITKILL_HIT_SECONDS = 1.54D;

    /**
     * Duracao da hitkill em ticks, ja com a velocidade aplicada. Enquanto ela roda o companion nao
     * anda e a cabeca para de seguir o olhar — os dois vem do mesmo contador, entao nao ha como um
     * soltar antes do outro.
     */
    private static final int HITKILL_TICKS = scaledTicks(HITKILL_SECONDS, HITKILL_SPEED);

    /** Segundos de animacao em ticks de jogo, encurtados pela velocidade e arredondados para cima. */
    private static int scaledTicks(double seconds, double speed) {
        return net.minecraft.util.Mth.ceil(seconds * 20.0D / speed);
    }

    /**
     * Duracao do swing curto no arquivo, em segundos.
     *
     * <p>O swing toca na velocidade em que foi animado, entao aqui nao ha divisao nenhuma: um
     * segundo de animacao sao vinte ticks de trava. Nao ha instante de dano guardado junto porque
     * nada mais tira dano dele — quem ataca e o golpe pesado.
     */
    private static final double SWING_SECONDS = 1.0D;
    private static final int SWING_TICKS = net.minecraft.util.Mth.ceil(SWING_SECONDS * 20.0D);

    /**
     * Duracao do sentar no arquivo, em segundos. Toca na velocidade animada, como o swing.
     *
     * <p>Durante ela o Jester nao anda: a animacao leva o corpo do pe ao chao, e um passo no meio
     * disso o faria deslizar sentado. O idle sentado assume assim que ela acaba.
     */
    private static final double SITTING_SECONDS = 1.4167D;
    private static final int SITTING_TICKS = net.minecraft.util.Mth.ceil(SITTING_SECONDS * 20.0D);

    /**
     * Duracao do golpe pesado no arquivo, em segundos, e o instante em que o martelo chega no alvo.
     *
     * <p>E a animacao de ataque de verdade, e por ela existir o corpo a corpo com monstros volta a
     * ser possivel — so que no modo defensivo, que o dono liga de proposito. O dano sai perto do
     * fim do arco, que e mais tarde que no swing curto porque este comeca com o martelo indo para
     * tras antes de descer.
     *
     * <p>Toca mais rapido do que foi animada, como a hitkill e pelo mesmo botao unico: os dois
     * segundos do arquivo travavam o Jester parado tempo demais entre um golpe e o proximo, e o que
     * se via era um boneco plantado no meio da briga. A trava e o instante do dano saem daqui por
     * divisao, entao mexer na velocidade move os tres juntos e o dano nao sai fora do arco.
     */
    private static final double HEAVY_SWING_SPEED = 1.5D;
    private static final double HEAVY_SWING_SECONDS = 1.9583D;
    private static final double HEAVY_SWING_HIT_SECONDS = 1.15D;
    private static final int HEAVY_SWING_TICKS = scaledTicks(HEAVY_SWING_SECONDS, HEAVY_SWING_SPEED);

    /**
     * Duracao da performance no arquivo, em segundos. Toca na velocidade animada, como o sentar.
     *
     * <p>Passa pela mesma trava de acao das outras: enquanto ela roda o Jester nao anda e nao vira,
     * porque a coreografia foi feita para um boneco parado de frente para quem assiste.
     */
    private static final double PERFORMANCE_SECONDS = 5.0833D;

    /**
     * Publico porque a cena de invocacao ({@link SummonScene}) precisa saber exatamente quando o
     * numero acaba: e esse o instante em que a camera do dono solta. Repetir o valor la deixaria a
     * trava sobrando ou faltando ticks no dia em que a animacao mudar de duracao.
     */
    public static final int PERFORMANCE_TICKS = net.minecraft.util.Mth.ceil(PERFORMANCE_SECONDS * 20.0D);


    /** Blend padrao entre animacoes, em ticks. Entrar e sair do crouch e a excecao: 0. */
    private static final int ANIM_TRANSITION_TICKS = 5;

    /**
     * Agachado o Jester anda a 60% da velocidade normal. O corte do sneak do jogador (30%) deixava
     * ele lento demais para acompanhar qualquer coisa. MULTIPLY_TOTAL corta o atributo ja com os
     * multiplicadores dos goals aplicados, entao seguir o dono agachado tambem respeita o limite.
     */
    private static final UUID CROUCH_SLOWDOWN_ID = UUID.fromString("5f1e0f4a-2c73-4a5c-9f0d-6b2a1e7c8d34");
    private static final double CROUCH_SPEED_FACTOR = 0.60D;
    private static final AttributeModifier CROUCH_SLOWDOWN = new AttributeModifier(
            CROUCH_SLOWDOWN_ID, "Crouch slowdown", CROUCH_SPEED_FACTOR - 1.0D,
            AttributeModifier.Operation.MULTIPLY_TOTAL);

    /** Particles spawned around the companion when it reacts to a gift. */
    private static final int GIFT_PARTICLE_COUNT = 7;

    /** Seconds a happy companion leaves between two spontaneous trips back to its owner. */
    private static final int HAPPY_APPROACH_COOLDOWN = 15 * 20;

    /** The written pool the companion complains out of when its line goes unanswered. */
    private static final String IGNORED_POOL = "ignored";

    /** The written pool the companion turns a gift down out of while the gift lockout is running. */
    private static final String GIFT_REFUSED_POOL = "gift_refused";

    /** Written pools an inedible present is answered out of when the owner has the AI off. */
    private static final String GIFT_LIKED_POOL = "gift_liked";
    private static final String GIFT_NEUTRAL_POOL = "gift_neutral";
    private static final String GIFT_DISLIKED_POOL = "gift_disliked";

    /**
     * The satiety meter, mirrored to the client for the HUD bar. Only pushed when the rounded
     * value changes: the raw float moves by a fraction of a point per tick, and syncing that
     * would be one packet per tick per player watching.
     */
    private static final EntityDataAccessor<Float> DATA_SATIETY =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.FLOAT);

    /**
     * Pose de hold presa pelo comando de debug. Sincronizada pelo mesmo motivo da pose de crouch, e
     * tambem fora de NBT.
     *
     * <p>Normalmente o braco so levanta quando ha item na mao. O comando existe para conferir os 20
     * graus com a mao vazia, sem ter que dar um item ao Jester primeiro — e para poder deixar a pose
     * ligada enquanto se dispara outra animacao e se verifica que ela sai de cena.
     */
    private static final EntityDataAccessor<Boolean> DATA_HOLD_POSE =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.BOOLEAN);

    /**
     * Pose de crouch, ligada pela imitacao do dono ou pelo comando de debug. Sincronizada porque quem
     * escolhe a animacao e o cliente: sem isso o servidor liga a pose e nenhum renderer fica sabendo.
     * Fora de NBT de proposito — e uma reacao ao que esta acontecendo agora, nao um estado que deva
     * sobreviver ao mundo.
     */
    private static final EntityDataAccessor<Boolean> DATA_CROUCH_POSE =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.BOOLEAN);

    /**
     * Ticks restantes da animacao de acao em curso, 0 quando nao ha nenhuma. Sincronizado porque os
     * dois efeitos dele moram em lados diferentes: a trava de movimento e do servidor, a trava da
     * cabeca e do renderer. Contar nos dois a partir do mesmo numero mantem eles casados.
     *
     * <p>Fora de NBT: uma animacao de tres segundos nao faz sentido sobreviver ao salvamento do
     * mundo, e recarregar no meio dela deixaria o companion travado sem nada tocando.
     */
    private static final EntityDataAccessor<Integer> DATA_ACTION_TICKS =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.INT);

    /**
     * Se a acao em curso coreografa o boneco inteiro. Verdadeiro na hitkill, no golpe pesado, na
     * descida do sentar e na performance; falso no swing.
     *
     * <p>Existe porque as animacoes de acao pedem coisas opostas do renderer. As coreografadas
     * escrevem cabeca, corpo e os dois bracos, entao a pose do {@code CompanionModel} tem de sair
     * inteira de cena enquanto elas rodam. O swing escreve so o braco direito: durante ele a cabeca
     * deve continuar seguindo o olhar, e so a pose de hold sai — o arco do golpe foi animado a partir
     * do repouso e os 20 graus somados por cima o achatariam.
     */
    private static final EntityDataAccessor<Boolean> DATA_POSE_CHOREOGRAPHED =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.BOOLEAN);

    /**
     * Se o Jester esta sentado esperando, por ter recebido a pergunta "Sit down".
     *
     * <p>Sincronizado porque o cliente e quem escolhe a animacao, e <b>em NBT</b> ao contrario da
     * pose de crouch: isto e uma ordem que o dono deu, nao uma reacao ao momento. Um Jester que
     * levantasse sozinho porque o mundo foi salvo desmentiria as proprias falas da corrente de
     * {@code sit_down} — <i>"Still sitting."</i>, <i>"I haven't moved."</i> — que foram escritas
     * assumindo que ele fica onde foi deixado.
     */
    private static final EntityDataAccessor<Boolean> DATA_SITTING =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.BOOLEAN);

    /**
     * Se o modo defensivo esta ligado, pela pergunta "Save me" — e desligado por "Calm down".
     *
     * <p>Em NBT pela mesma razao do sentar: e uma ordem, e o jogador que pediu protecao antes de
     * dormir espera continuar protegido depois. Sincronizado porque e o unico jeito de o cliente
     * poder mostrar o estado; hoje nada desenha isso, e o custo de um booleano ja sincronizado e
     * menor do que descobrir depois que o dado nao chega.
     */
    private static final EntityDataAccessor<Boolean> DATA_DEFENDING =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.BOOLEAN);

    /**
     * The skin the Jester wears, as a {@link JesterSkins} id ({@code "preset:<name>"}). Synced so
     * every client renders the same one, and in NBT so it survives saves and the revival.
     */
    private static final EntityDataAccessor<String> DATA_SKIN =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.STRING);

    /** Whether {@link #DATA_SKIN} is drawn on the slim (3 px arm) model. Decided by the server. */
    private static final EntityDataAccessor<Boolean> DATA_SKIN_SLIM =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.BOOLEAN);

    /**
     * Mirror of {@link #ownerUUID} for the client. The action menu has to know whether the local
     * player owns this Jester to enable "Customize"; the server still checks on its own when the
     * packet arrives. Not saved separately — it is rebuilt from the Owner tag.
     */
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private static final String TAG_OWNER = "Owner";
    private static final String TAG_SKIN = "Skin";
    private static final String TAG_SKIN_SLIM = "SkinSlim";
    private static final String TAG_MOOD = "Mood";
    private static final String TAG_SATIETY = "Satiety";
    private static final String TAG_PREFERENCES = "Preferences";
    private static final String TAG_MEMORIES = "Memories";
    private static final String TAG_TRIGGERS = "MemoryTriggers";
    private static final String TAG_SPEECH = "Speech";
    private static final String TAG_HOLDING_HAMMER = "HoldingHammer";
    private static final String TAG_STASHED_ITEM = "StashedItem";
    private static final String TAG_SITTING = "Sitting";
    private static final String TAG_DEFENDING = "Defending";
    private static final String TAG_RECOVERING = "Recovering";

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final MoodState mood = new MoodState();
    private final SatietyState satiety = new SatietyState();

    /**
     * {@code tickCount} of the last hit that landed, for the pause before regeneration. Not in NBT:
     * starting below zero means a freshly loaded Jester heals straight away, and a relog cutting a
     * five-second pause short is not worth a tag.
     */
    private int lastHurtTick = Integer.MIN_VALUE / 2;
    private final PreferenceLog preferences = new PreferenceLog();
    private final MemoryLog memories = new MemoryLog();
    private final MemoryTriggers memoryTriggers = new MemoryTriggers(this);
    private final CompanionEventLog eventLog = new CompanionEventLog(this);
    private final BiomeTrigger biomeTrigger = new BiomeTrigger(this);
    private final StructureTrigger structureTrigger = new StructureTrigger(this);
    private final RecentLines recentLines = new RecentLines();
    private final IdleSounds idleSounds = new IdleSounds(this);
    private final IdleChatter idleChatter = new IdleChatter(this);
    private final GiftPacing giftPacing = new GiftPacing(this);
    private final Acquaintance acquaintance = new Acquaintance();
    private final FirstMeeting firstMeeting = new FirstMeeting();
    private final AttackSpeech attackSpeech = new AttackSpeech(this);
    private final StareSpeech stareSpeech = new StareSpeech(this);
    private final WeaponSpeech weaponSpeech = new WeaponSpeech(this);
    private final FoodSpeech foodSpeech = new FoodSpeech(this);
    private final CrouchMimic crouchMimic = new CrouchMimic(this);
    private final Retaliation retaliation = new Retaliation(this);
    private final HelpStrike helpStrike = new HelpStrike(this);

    /**
     * O goal do chamado, guardado para o efeito {@code COME} poder dispara-lo.
     *
     * <p>Sem inicializador de proposito: quem o constroi e {@link #registerGoals()}, que a
     * superclasse chama de dentro do proprio construtor — antes de qualquer inicializador desta
     * classe rodar. Um {@code = new ComeGoal(this, ...)} aqui seria sobrescrito por null logo
     * depois de o goal ja ter sido registrado.
     */
    private ComeGoal comeGoal;

    /** Se a pose de crouch atual veio do comando de debug, e nao da imitacao. Servidor apenas. */
    private boolean crouchForced;

    /**
     * Para onde o companion estava virado quando a acao comecou. Segurado enquanto ela roda, para o
     * corpo nao girar atras do dono no meio do golpe. Servidor apenas: o cliente recebe a rotacao
     * ja pronta nos pacotes de movimento.
     */
    private float actionYaw;

    /**
     * Se a acao em curso e a descida do sentar, e nao um golpe. Servidor apenas.
     *
     * <p>Existe para o {@link #setSitting(boolean)} saber o que pode cancelar ao levantar: a
     * descida, sim — ela ficou sem sentido no instante em que ele deixou de sentar; um swing que
     * estivesse rodando junto, nao.
     */
    private boolean sittingDownAction;

    /**
     * O que estava na mao antes de o martelo entrar, e se ele esta la agora. Servidor apenas: quem
     * troca o item ja sincroniza o slot sozinho.
     *
     * <p>Vao para o NBT porque o martelo pode estar na mao na hora do save: o equipamento e salvo
     * pelo super, mas o contador da acao nao, entao sem isto o Jester voltaria com o martelo preso
     * na mao para sempre e sem o item que carregava. Salvos, o {@code tick} ve o martelo empunhado
     * fora de uma acao e guarda ele no primeiro tick depois do load.
     */
    private ItemStack stashedItem = ItemStack.EMPTY;
    private boolean holdingHammer;

    /**
     * Ticks of unbroken company with the owner, counted by {@link #tickCompanionship()}. Not saved:
     * see the reasoning there.
     */
    private int companionshipTicks;

    /**
     * Se o frame anterior estava no crouch. So o cliente que renderiza usa isto, para zerar o blend
     * na saida da pose tambem; nao vale sincronizar nem salvar.
     */
    private boolean wasCrouchPose;

    /** UUID of the player who activated this companion; null until it is activated. */
    private UUID ownerUUID;

    /** Se ele esta se recompondo e por isso nao volta para o dono sozinho. Ver {@link #isRecovering()}. */
    private boolean recovering;

    /**
     * The line this companion is currently waiting on an answer to, or null when it is not.
     * Deliberately absent from NBT: a line left hanging across a restart would be waiting on an
     * answer to a moment that has long since passed.
     */
    private Dialogue dialogue;

    public CompanionEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    /**
     * Vida e couraca do Jester. 500 de vida e a mesma do Warden, o mob com mais vida do jogo; a
     * armadura fica perto de um peitoral + calca de ferro (6 + 5 = 11), e a toughness — que o ferro
     * nao tem; e a de duas pecas de diamante — segura um pouco os golpes pesados, que furam armadura
     * comum.
     */
    private static final double MAX_HEALTH = 500.0D;
    private static final double ARMOR = 10.0D;
    private static final double ARMOR_TOUGHNESS = 4.0D;

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.ARMOR, ARMOR)
                .add(Attributes.ARMOR_TOUGHNESS, ARMOR_TOUGHNESS)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SATIETY, SatietyState.MAX);
        this.entityData.define(DATA_CROUCH_POSE, false);
        this.entityData.define(DATA_HOLD_POSE, false);
        this.entityData.define(DATA_ACTION_TICKS, 0);
        this.entityData.define(DATA_POSE_CHOREOGRAPHED, false);
        this.entityData.define(DATA_SITTING, false);
        this.entityData.define(DATA_DEFENDING, false);
        this.entityData.define(DATA_SKIN, JesterSkins.DEFAULT_ID);
        this.entityData.define(DATA_SKIN_SLIM, JesterSkins.DEFAULT.slim());
        this.entityData.define(DATA_OWNER, Optional.empty());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // Acima de tudo: uma caçada que cedesse a vez para o medo ou para o seguir o dono nao seria
        // uma caçada. O FloatGoal divide a prioridade sem conflito — ele so mexe no pulo.
        this.goalSelector.addGoal(0, new HuntGoal(this));
        // O corpo a corpo com monstros voltou, agora que o golpe pesado existe como animacao. Ir
        // atras de monstro por iniciativa continua sendo do modo defensivo, que o dono liga com
        // "Save me" e desliga com "Calm down"; o troco em quem bateu nele sai sempre, modo ligado ou
        // nao. Contra monstro quem responde alem disso e o HelpStrike, com o hit kill em area. A
        // porta dos dois goals esta no canUse de cada um, e nao aqui: um goal registrado
        // condicionalmente ficaria de fora pelo resto da vida da entidade, e o modo liga e desliga
        // em jogo.
        this.goalSelector.addGoal(0, new HeavyAttackGoal(this));
        // Fear outranks following and fetching: a scared companion runs first and catches up later.
        this.goalSelector.addGoal(1, new AvoidDangerGoal(this, 8.0F, 1.3D, 1.6D));
        // Depois do medo e no mesmo nivel, de proposito: em prioridade igual quem foi registrado
        // primeiro leva, entao um creeper chegando ainda levanta o Jester sentado. Acima de tudo o
        // resto, que e o que "sentar" quer dizer — ele nao segue, nao busca item, nao vagueia.
        this.goalSelector.addGoal(1, new SitGoal(this));
        // No mesmo nivel do sentar e logo depois dele, porque e a mesma coisa: um Jester que nao sai
        // do lugar. Aqui quem manda ficar nao e o dono, e a morte — ele acabou de renascer no
        // spawnpoint e ainda esta se recompondo. Abaixo do medo e da caçada de proposito, e acima de
        // tudo que anda: sem isto o tedio ou a curiosidade o tirariam de la no meio do minuto.
        this.goalSelector.addGoal(1, new RecoverGoal(this));
        // O chamado do "Come to me". Acima do follow e do approach porque foi pedido: enquanto ele
        // esta indo, nao e a distancia nem o humor que decidem para onde.
        //
        // Construido aqui e guardado no campo, e nao o contrario: registerGoals roda de dentro do
        // construtor da superclasse, antes de qualquer inicializador de campo desta classe, entao um
        // `new ComeGoal(...)` na declaracao ainda seria nulo neste ponto.
        this.comeGoal = new ComeGoal(this, 1.3D);
        this.goalSelector.addGoal(2, this.comeGoal);
        // A happy companion closes in before the plain follow goal would ever bother.
        // Ele para a uma distancia de conversa, nao encostado: fechar ate 2 blocos a cada 6s punha
        // o companion dentro do jogador toda vez que a felicidade estava alta.
        this.goalSelector.addGoal(2, new ApproachOwnerGoal(this, 1.1D, 3.5F, 7.0F, HAPPY_APPROACH_COOLDOWN));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.2D, 5.0F));
        this.goalSelector.addGoal(4, new PickupItemGoal(this, 1.0D));
        // Curiosity outranks both kinds of wandering: it has somewhere in mind, they do not.
        this.goalSelector.addGoal(5, new InvestigateGoal(this, 1.0D, 8, 200, 40));
        // Boredom outranks the idle stroll: same wandering, just wider and more often.
        this.goalSelector.addGoal(6, new WanderWhenBoredGoal(this, 1.0D, 60, 6.0F, 24));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        // Above the casual glancing at players: while the owner is staring, that is the only thing
        // worth looking at.
        this.goalSelector.addGoal(7, new StareBackGoal(this));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));

        // Religado junto com o HeavyAttackGoal, e com a mesma porta: fora do modo defensivo o
        // threat() devolve nulo e nenhum monstro vira alvo.
        this.targetSelector.addGoal(0, new DefendGoal(this));
    }

    /**
     * Never despawns. A companion carries its owner, mood and memories in NBT, and the goals
     * that send it off alone (boredom, curiosity) are exactly the ones that would otherwise
     * walk it far enough from every player for vanilla to delete it.
     */
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    /** The player who owns this companion, or null if it has no owner or the owner is offline. */
    public LivingEntity getOwner() {
        return this.ownerUUID == null ? null : this.level().getPlayerByUUID(this.ownerUUID);
    }

    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    /**
     * Whether this companion's owner wants the model called at all.
     *
     * <p>The one question every trigger that would reach {@link CompanionSpeech#fire} has to ask
     * first: with the AI off, the same occasion is answered out of a written pool instead. The
     * answer is the owner's own, sent at login and held in {@link CredentialStore} — an owner the
     * server has heard nothing from counts as wanting it, which is what a fresh install means.
     *
     * <p>An ownerless companion answers true and then falls at the next gate anyway: nothing
     * speaks with nobody to speak to.
     */
    public boolean isAiEnabled() {
        return CredentialStore.get(this.ownerUUID).aiEnabled();
    }

    /**
     * The language code this companion's owner picked in the mod's settings, {@code en_us} or
     * {@code pt_br}, defaulting to English for an owner the server has heard nothing from.
     *
     * <p>Sits beside {@link #isAiEnabled} because it answers the same shape of question and out of
     * the same place: the server can only say what a trigger's line looks like, and the language it
     * looks like is the owner's, not the server's. What is said in it goes through
     * {@link com.aikostar.companion.speech.SpeechPools} and
     * {@link com.aikostar.companion.speech.WorldNames}.
     */
    public String getOwnerLanguage() {
        return CredentialStore.get(this.ownerUUID).language();
    }

    /**
     * The personality of this Jester, which belongs to its owner and lives in
     * {@link PersonalityStore} — not in the entity's NBT, so a Jester that dies and comes back
     * keeps it. {@link Personality#DEFAULT} on the client and for an ownerless Jester.
     */
    public Personality getPersonality() {
        if (this.level() instanceof ServerLevel level) {
            return PersonalityStore.get(level, this.ownerUUID);
        }
        return Personality.DEFAULT;
    }

    /** Binds this companion to a player. Pass null to unbind it. */
    public void setOwner(UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
        this.entityData.set(DATA_OWNER, Optional.ofNullable(ownerUUID));
    }

    /**
     * Whether {@code player} may change this Jester's skin. Works on both sides: the client reads
     * the synced owner to decide if the button is active, the server re-checks with its own field.
     * An ownerless Jester (spawn egg, unbound by command) is open to anyone, like gifts are.
     */
    public boolean canCustomize(Player player) {
        UUID owner = this.level().isClientSide
                ? this.entityData.get(DATA_OWNER).orElse(null)
                : this.ownerUUID;
        return owner == null || owner.equals(player.getUUID());
    }

    /** The {@link JesterSkins} id of the skin being worn. */
    public String getSkinId() {
        return this.entityData.get(DATA_SKIN);
    }

    /** Whether the worn skin uses the slim arm model. */
    public boolean isSkinSlim() {
        return this.entityData.get(DATA_SKIN_SLIM);
    }

    /** Puts on a skin. Server only; the caller has already validated {@code id}. */
    public void setSkin(String id, boolean slim) {
        this.entityData.set(DATA_SKIN, id);
        this.entityData.set(DATA_SKIN_SLIM, slim);
    }

    /**
     * Se o Jester esta se recompondo — vivo, mas ainda sem condicao de voltar para o dono.
     *
     * <p>Enquanto isto esta ligado ele <b>nao segue e nao teleporta</b>: os goals que andam ate o
     * dono passam a tratar o dono como ausente ({@code MoveToOwnerGoal#availableOwner()}) e o
     * {@link DimensionRecall} nao o arrasta para a dimensao dele.
     *
     * <p>Quem liga e o {@code JesterRevival}, no minuto entre o Jester morrer e voltar para o lado
     * do dono. Enquanto isso ele tambem nao sai andando do spawnpoint, o que e trabalho do
     * {@link RecoverGoal} — a flag sozinha so tira o dono de vista, nao segura os pes.
     *
     * <p><b>Salva em NBT</b>, ao contrario do resto do que a acao guarda. A espera e contada no
     * dono e nao morre com o logout dele; se ela sobrevive e a flag nao, um relog no meio do minuto
     * devolveria um Jester livre para teleportar antes da hora — e a espera, que e a mecanica,
     * deixaria de existir justamente para quem saiu e voltou.
     */
    public boolean isRecovering() {
        return this.recovering;
    }

    /** Liga ou desliga o estado "se recompondo". Servidor apenas. */
    public void setRecovering(boolean recovering) {
        this.recovering = recovering;
    }

    /**
     * Whether the owner is online, alive, in this same level and within
     * {@link Config#memoryProximityRadius} right now. Shared by everything that only makes sense
     * while the owner is actually around: memory timers and reactive speech alike.
     */
    public boolean isOwnerNear() {
        LivingEntity owner = this.getOwner();
        if (owner == null || !owner.isAlive() || owner.isSpectator()) {
            return false;
        }
        if (owner.level() != this.level()) {
            return false;
        }

        double radius = Config.memoryProximityRadius;
        return this.distanceToSqr(owner) <= radius * radius;
    }

    public MoodState getMood() {
        return this.mood;
    }

    /**
     * How full this companion is. Server-side state: on the client only the value synced in
     * {@link #getSyncedSatiety()} is meaningful.
     */
    public SatietyState getSatiety() {
        return this.satiety;
    }

    /** The satiety value as the client knows it, for the HUD bar. */
    public float getSyncedSatiety() {
        return this.entityData.get(DATA_SATIETY);
    }

    /**
     * What this companion has grown to like eating. Read by the written lines, by the mood bonus and
     * by the prompt — and never by the satiety meter.
     */
    public PreferenceLog getPreferences() {
        return this.preferences;
    }

    /** The memorable events this companion still carries. */
    public MemoryLog getMemories() {
        return this.memories;
    }

    /** Watches the world for the events worth remembering. */
    public MemoryTriggers getMemoryTriggers() {
        return this.memoryTriggers;
    }

    /** The recent world events this companion may speak about. */
    public CompanionEventLog getEventLog() {
        return this.eventLog;
    }

    /**
     * Notices the moment an unanswered dialogue runs out, and says something about it.
     *
     * <p>The deadline is watched here rather than only being checked when the dialogue is next read,
     * because there is now something to do when it passes. Being asked a question and simply walking
     * off is the one answer the player can give without typing, and a companion that let it pass
     * without comment would be a companion nobody has to answer.
     *
     * <p>The line is a written one and goes out through the usual gates, so the silence floor can
     * still eat it — the companion sulking about being ignored is not worth talking over whatever
     * else just happened. The dialogue closes either way.
     */
    private void tickDialogue() {
        if (this.dialogue == null || !this.dialogue.isExpired(this.level().getGameTime())) {
            return;
        }
        this.dialogue = null;
        LocalSpeech.speak(this, IGNORED_POOL);
    }

    /**
     * The dialogue this companion is waiting on an answer to, or null when it is waiting on none.
     *
     * <p>One at a time, and never persisted: a dialogue hanging across a restart would be asking
     * the player to answer a moment that is hours gone. The deadline is enforced by
     * {@link #tickDialogue}; it is checked again here so that a read landing between the expiry and
     * the tick that notices it cannot answer a dead line.
     */
    public Dialogue getDialogue() {
        if (this.dialogue != null && this.dialogue.isExpired(this.level().getGameTime())) {
            this.dialogue = null;
        }
        return this.dialogue;
    }

    /** Whether an answer is still on the table. */
    public boolean hasOpenDialogue() {
        return this.getDialogue() != null;
    }

    /** Puts a dialogue on the table, or takes it off again with null once it has been answered. */
    public void setDialogue(Dialogue dialogue) {
        this.dialogue = dialogue;
    }

    /** Watches the biome under the companion for something worth commenting on. */
    public BiomeTrigger getBiomeTrigger() {
        return this.biomeTrigger;
    }

    /**
     * What this companion has said lately out of each written pool, so {@link LocalSpeech} can
     * avoid saying it again straight away. In memory only, like the event history.
     */
    public RecentLines getRecentLines() {
        return this.recentLines;
    }

    /**
     * Whether this companion and its owner have ever known each other, which is what unlocks the
     * distant lines. The one piece of local speech state that survives a restart.
     */
    public Acquaintance getAcquaintance() {
        return this.acquaintance;
    }

    /**
     * The opening line this companion owes its owner, and the flag saying it has been paid. The
     * other piece of local speech state that survives a restart.
     */
    public FirstMeeting getFirstMeeting() {
        return this.firstMeeting;
    }

    /** Watches for the companion walking into a world-generated structure. */
    public StructureTrigger getStructureTrigger() {
        return this.structureTrigger;
    }

    /** Watches the owner's crosshair for a stare. Nothing here is persisted. */
    public StareSpeech getStareSpeech() {
        return this.stareSpeech;
    }

    /** Watches the owner's hands for a weapon coming out. Nothing here is persisted. */
    public WeaponSpeech getWeaponSpeech() {
        return this.weaponSpeech;
    }

    /** The cadence of this companion talking to itself. Nothing here is persisted. */
    public IdleChatter getIdleChatter() {
        return this.idleChatter;
    }

    /** The gift exchange budget and the lockout that follows it. Nothing here is persisted. */
    public GiftPacing getGiftPacing() {
        return this.giftPacing;
    }

    /** What this companion says about being hit, by its owner or by anything else. */
    public AttackSpeech getAttackSpeech() {
        return this.attackSpeech;
    }

    /** What this companion says about being fed. */
    public FoodSpeech getFoodSpeech() {
        return this.foodSpeech;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            // Depois do super, ou seja depois do lookControl: os goals continuam pedindo para olhar
            // o dono durante a acao, e prender as tres rotacoes aqui e o unico ponto do tick em que
            // nada mais vai desfazer isso. As copias "O" vao junto para nao sobrar interpolacao.
            // O martelo sai da mao assim que a animacao termina, junto com a trava.
            if (this.holdingHammer && !this.isPerformingAction()) {
                this.sheatheHammer();
            }

            if (this.isPerformingAction()) {
                this.setYRot(this.actionYaw);
                this.yRotO = this.actionYaw;
                this.setYHeadRot(this.actionYaw);
                this.yHeadRotO = this.actionYaw;
                this.setYBodyRot(this.actionYaw);
                this.yBodyRotO = this.actionYaw;
            }

            // Hunger is his body, not the relationship: it runs whether or not the owner is around.
            // Before the mood, so the floors below are read off the stage this tick actually has.
            this.satiety.tick();
            this.tickRegeneration();
            this.mood.tick(this.hungerFloors());
            this.syncSatiety();
            this.preferences.tick();
            // Straight after the mood, so the flag latches on the relationship this tick actually has.
            this.acquaintance.tick(this.mood);
            // Memories fade, and what an attack charged the relationship comes back with them —
            // the one thing that ever moves RELACAO back up, since the axis has no decay of its own.
            this.mood.add(MoodAxis.RELACAO, this.memories.tick());
            this.memoryTriggers.tick();
            this.biomeTrigger.tick();
            this.structureTrigger.tick();
            this.idleSounds.tick();
            // Before the idle chatter, so the very first thing an owner hears is the greeting and
            // not a stray idle line that happened to win its coin on the same tick.
            this.firstMeeting.tick(this);
            this.stareSpeech.tick();
            this.crouchMimic.tick();
            this.retaliation.tick();
            this.helpStrike.tick();
            this.weaponSpeech.tick();
            this.tickDialogue();
            this.idleChatter.tick();
            this.giftPacing.tick();
            this.tickCompanionship();
        }
    }

    /**
     * Pays the owner a point of bond for every unbroken {@link Bond#COMPANIONSHIP_TICKS} spent
     * within reach.
     *
     * <p><b>The counter resets the moment the owner walks away</b> — this is company kept, not time
     * accrued. Four minutes near him, half a minute away and two more near him is worth nothing.
     *
     * <p>Not in NBT. A counter that only ever runs to five minutes costs the player one point of
     * bond in the worst case when it restarts on a relog, which is not worth a tag.
     *
     * <p>No AFK detection either. Standing next to him earns {@code 12/h}, i.e. 83 hours to reach
     * {@link Bond#MAX} — not an exploit worth code, and the alternative (demanding the player have
     * moved) would punish whoever is mining or building in one spot.
     *
     * <p>{@link #isOwnerNear()} already covers online, alive, same dimension and inside the radius.
     */
    private void tickCompanionship() {
        if (!this.isOwnerNear()) {
            this.companionshipTicks = 0;
            return;
        }

        if (++this.companionshipTicks < Bond.COMPANIONSHIP_TICKS) {
            return;
        }

        this.companionshipTicks = 0;
        if (this.getOwner() instanceof ServerPlayer owner) {
            Bond.add(owner, Bond.COMPANIONSHIP_GAIN);
        }
    }

    /**
     * How far hunger refuses to let the mood fall right now, per axis.
     *
     * <p>A floor rather than a push per minute, because irritation walks itself back to 0 at
     * 2.0/min: any steady nudge would be swallowed before it meant anything, and would then compound
     * with everything else that touches the axis — taking a swing from his owner while hungry would
     * blow irritation out, with nothing on screen to say why.
     *
     * <p>Sadness only gets a floor while starving, and that is deliberate. It decays four times
     * slower than irritation, so he stays glum for a good while <em>after</em> being fed; that
     * lingering is the only part of having been left hungry that survives the meal.
     */
    private Map<MoodAxis, Float> hungerFloors() {
        SatietyStage stage = this.satiety.stage();
        return switch (stage) {
            case SACIADO -> Map.of();
            case COM_FOME -> Map.of(MoodAxis.IRRITACAO, Config.satietyIrritationFloorHungry);
            case FAMINTO -> Map.of(
                    MoodAxis.IRRITACAO, Config.satietyIrritationFloorStarving,
                    MoodAxis.TRISTEZA, Config.satietySadnessFloorStarving);
        };
    }

    /**
     * Gives health back while he is full, and pays for it out of the satiety meter.
     *
     * <p>Full means the same {@link SatietyStage#SACIADO} that decides whether he complains about
     * hunger, so the rule reads the same from the player's side: once he starts asking for food, he
     * has stopped healing. The cost is what makes the two bars talk to each other — a long fight
     * spends the meal, and the player sees the food bar drop as the health bar climbs.
     *
     * <p>Paused for a few seconds after every hit, so it is recovery after a fight and not a
     * trickle that quietly cancels the fight out.
     */
    private void tickRegeneration() {
        float rate = Config.satietyRegenPerTick;
        if (rate <= 0.0F || !this.isAlive() || this.getHealth() >= this.getMaxHealth()
                || this.satiety.stage() != SatietyStage.SACIADO
                || this.tickCount - this.lastHurtTick < Config.satietyRegenDelayTicks) {
            return;
        }

        float healed = Math.min(rate, this.getMaxHealth() - this.getHealth());
        this.heal(healed);
        this.satiety.add(-healed * Config.satietyRegenCostPerHealth);
    }

    /**
     * Pushes the meter to the watching clients only when its whole-number value moves — about
     * once every couple of minutes at the default drop rate, instead of once per tick.
     */
    private void syncSatiety() {
        int rounded = Math.round(this.satiety.get());
        if (rounded != Math.round(this.entityData.get(DATA_SATIETY))) {
            this.entityData.set(DATA_SATIETY, (float) rounded);
        }
    }

    /**
     * Right-clicking opens the action menu, whatever the player happens to be holding. Giving a
     * present is one entry in it rather than a bare right-click, because there is more than one
     * thing to do with a companion and the hand cannot express which one is meant.
     *
     * <p>The menu is opened client-side and asks the server for whatever the player picks; nothing
     * is granted here.
     */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (this.level().isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.openActionMenu(this));
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    /**
     * Reacts to a present. Nothing is taken off the player here: {@code stack} is the single item
     * being offered, and the caller pays for it only once this says the offer was taken.
     *
     * @return whether the present was accepted. A refusal means the companion has had one too
     *         recently or is too full to eat, and the item should stay in the player's hand rather
     *         than vanish.
     */
    public boolean receiveGift(Player player, ItemStack stack) {
        if (this.level().isClientSide || stack.isEmpty() || !this.acceptsGiftsFrom(player)) {
            return false;
        }

        // Whether he is too full to eat is answered before anything at all is spent. A helping
        // turned away has to leave the world exactly as it found it — no memory, no mood, no gift
        // cooldown burnt — and the only way to promise that is to answer ahead of the trigger.
        // Food he finds disgusting is not this case: he takes that one whatever his belly says,
        // and it costs him the same as it always did.
        boolean edible = FoodSpeech.covers(stack);
        if (edible && this.satiety.isFull() && !GiftTable.lookup(stack).isNegative()) {
            // Refusing has to look like something, and the second refusal has to look like
            // something else: ten identical puffs and ten lines of the same pool are what "the
            // button is broken" looks like. So insisting raises smoke instead — the one particle
            // here that reads as a door being shut rather than as a reaction to the item.
            boolean insisting = this.foodSpeech.onRefusedFull();
            this.showGiftParticles(insisting ? ParticleTypes.SMOKE : ModParticles.STAR.get());
            return false;
        }

        // The two gift-pacing gates, and they sit here for the same reason the satiety one does:
        // above the trigger, so a turned-down present leaves the world exactly as it found it — no
        // memory, no mood, no bond, and not even the two-second gift cooldown spent. Food never
        // reaches them. It is the one way to feed him, its own satiety rules already govern it, and
        // it costs the AI nothing on its way past.
        if (!edible) {
            // Out of budget: the refusal is spoken, because the player pressed the give button and
            // an explicit act deserves an answer. The line skips the silence floor for the same
            // reason the question menu does.
            if (this.giftPacing.isLocked()) {
                this.showGiftParticles(ModParticles.STAR.get());
                LocalSpeech.force(this, GIFT_REFUSED_POOL);
                return false;
            }

            // Mid-exchange: the refusal is mute. Anything in the chat here would be talking over
            // the very conversation it is interrupting, so it goes to the actionbar instead — the
            // same shape as the refusal a non-owner already gets.
            if (this.eventLog.isPendingCall() || this.hasOpenDialogue()) {
                this.showGiftParticles(ModParticles.STAR.get());
                if (player instanceof ServerPlayer server) {
                    server.displayClientMessage(Component.translatable("message.companion.gift_busy"), true);
                }
                return false;
            }
        }

        GiftReaction reaction = this.memoryTriggers.onGift(stack);
        if (reaction == null) {
            return false;
        }

        // Only a helping he actually swallows feeds him. Disgusting food is eaten in the sense
        // that it leaves the player's hand, but it is not a meal and the meter never sees it.
        boolean favourite = false;
        if (edible && !reaction.isNegative()) {
            Item item = stack.getItem();
            // Read before the meal is counted, so the item has to have been the favourite
            // *already*: the helping that pushes it over the threshold is not the one that
            // celebrates it.
            favourite = this.preferences.isFavourite(item);

            this.satiety.add(FoodValue.pointsFor(stack, this, reaction));
            this.satiety.markEaten(this.level().getGameTime());
            this.syncSatiety();
            this.preferences.record(item, this.level().getGameTime());

            // The one thing a learned taste is allowed to move. The rule it must not break is that
            // preference never touches the *meter* — the mood is exactly where "I like this" belongs.
            if (favourite) {
                this.mood.add(MoodAxis.FELICIDADE, Config.preferenceFavouriteMoodBonus);
            }

            // Bond for a helping he swallows, on the same branch that feeds the meter: the early
            // returns above have already turned away everything he refuses, and a refused offer has
            // to leave the world exactly as it found it. Disgusting food is not paid here on
            // purpose — it leaves the player's hand but it is not a meal, which is the same reason
            // the meter never sees it.
            this.addBond(player, Bond.FOOD_GAIN);
        }

        // On top of the mood and the memory, the gift is something to speak about. Food is answered
        // out of the written pool and never reaches the log's gates — an occasion the local mouth is
        // taking must not arm the AI's cooldown or spend a quota token on its way past. Every other
        // present is offered as before, and the log may still drop it.
        SpeechEvent gift = SpeechEvent.gift(stack, reaction, this.level().getGameTime());
        boolean speaks = !edible && this.eventLog.offer(gift);

        this.showGiftReaction(reaction);

        if (edible) {
            if (reaction.isNegative()) {
                this.foodSpeech.onRefusedDisgust(gift);
            } else {
                this.foodSpeech.onEaten(gift, favourite);
            }
        } else if (speaks) {
            if (this.isAiEnabled()) {
                CompanionSpeech.fire(this, gift);
                // Only a call that was actually fired opens an exchange. One the log turned away at
                // another gate has nothing to close later, and would leave the pacing waiting on an
                // exchange that never began.
                this.giftPacing.exchangeStarted();
            } else {
                // No call went out, so the door the log just held open has to be let go here — a
                // pending flag with no answer coming would mute him for good. No exchange is
                // started either: there is nothing in flight for the pacing to wait on.
                this.eventLog.callFinished();
                // Skipping the silence floor, like every other answer to a button the player
                // pressed: handing over an item and getting nothing back reads as a bug.
                LocalSpeech.force(this, giftPool(reaction),
                        Map.of("name", stack.getHoverName().getString()));
            }
        }

        if (!edible) {
            // An offensive present pays the same +3 as any other, which reads like a bug and is
            // not one: the bond records that the two of them interacted, not that it went well.
            // The telling-off is IRRITACAO's job, and it has already happened above.
            this.addBond(player, Bond.GIFT_GAIN);
        }
        return true;
    }

    /**
     * The written pool a present is answered out of when the AI is off, by the same weight the
     * memory and the particles already read: liked, disliked, or neither.
     */
    private static String giftPool(GiftReaction reaction) {
        if (reaction.isPositive()) {
            return GIFT_LIKED_POOL;
        }
        return reaction.isNegative() ? GIFT_DISLIKED_POOL : GIFT_NEUTRAL_POOL;
    }

    /** Pays bond to a player, when the giver is a real one on the server. */
    private void addBond(Player player, int amount) {
        if (player instanceof ServerPlayer server) {
            Bond.add(server, amount);
        }
    }

    /** Whether {@code player} is allowed to hand this companion gifts. */
    public boolean acceptsGiftsFrom(Player player) {
        return this.ownerUUID == null || this.ownerUUID.equals(player.getUUID());
    }

    /** The only feedback the player gets: particles saying how the gift went down. */
    private void showGiftReaction(GiftReaction reaction) {
        this.showGiftParticles(reaction.isPositive()
                ? ModParticles.HEART.get()
                : reaction.isNegative() ? ModParticles.ANGRY.get() : ModParticles.STAR.get());
    }

    /** The puff itself, so a refusal with no reaction behind it can still raise one. */
    private void showGiftParticles(ParticleOptions particle) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }

        level.sendParticles(particle, this.getX(), this.getEyeY(), this.getZ(),
                GIFT_PARTICLE_COUNT, 0.3D, 0.3D, 0.3D, 0.0D);
    }

    /**
     * Ticks de imunidade depois de uma pancada que pegou. Bem acima dos 10 efetivos do vanilla: uma
     * aranha ou um bando de zumbis mordendo em sequencia nao derrete o Jester no meio de um golpe.
     */
    private static final int HURT_IMMUNITY_TICKS = 30;

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Janela de imunidade: o que chega logo depois de uma pancada e ignorado por inteiro — sem
        // dano, sem som e sem knockback. O /kill e o void passam, como passam pelos i-frames vanilla.
        if (!this.level().isClientSide
                && this.tickCount - this.lastHurtTick < HURT_IMMUNITY_TICKS
                && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }

        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide) {
            this.lastHurtTick = this.tickCount;
            this.memoryTriggers.onHurt(source);
            // Same blow, read twice for two different things: the memory moves the mood, the
            // speech only comments on it. Deliberately not a second Forge listener — this is
            // already the one place a landed hit on the companion passes through.
            this.attackSpeech.onHurt(source);
            // E o terceiro leitor do mesmo golpe: a memoria move o humor, a fala comenta, e este
            // devolve a pancada. Separados porque cada um tem a sua propria regra de quando cala.
            this.retaliation.onHurt(source);
            // E o quarto: uma pancada tira ele do chao. A caçada e o medo passam por cima do
            // SitGoal, entao um Jester que continuasse "sentado" sairia atras de quem bateu nele
            // deslizando na pose sentada. Levantar aqui e tambem a leitura certa da cena — a ordem
            // era esperar, e o que interrompeu a espera nao foi ele.
            setSitting(false);
        }
        return hurt;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.ownerUUID != null) {
            tag.putUUID(TAG_OWNER, this.ownerUUID);
        }

        CompoundTag moodTag = new CompoundTag();
        this.mood.save(moodTag);
        tag.put(TAG_MOOD, moodTag);

        CompoundTag satietyTag = new CompoundTag();
        this.satiety.save(satietyTag);
        tag.put(TAG_SATIETY, satietyTag);

        CompoundTag preferenceTag = new CompoundTag();
        this.preferences.save(preferenceTag);
        tag.put(TAG_PREFERENCES, preferenceTag);

        CompoundTag memoryTag = new CompoundTag();
        this.memories.save(memoryTag);
        tag.put(TAG_MEMORIES, memoryTag);

        CompoundTag triggerTag = new CompoundTag();
        this.memoryTriggers.save(triggerTag);
        tag.put(TAG_TRIGGERS, triggerTag);

        // One tag for the whole speech system: the quota bag and cooldown from the log, plus the
        // visit log of each place trigger.
        CompoundTag speechTag = new CompoundTag();
        this.eventLog.save(speechTag);
        this.biomeTrigger.save(speechTag);
        this.structureTrigger.save(speechTag);
        this.acquaintance.save(speechTag);
        this.firstMeeting.save(speechTag);
        tag.put(TAG_SPEECH, speechTag);

        // O contador da acao nao e salvo de proposito — uma animacao nao sobrevive a um reload —
        // entao o que garante a devolucao do item e este par, lido de volta com a acao ja acabada.
        if (this.holdingHammer) {
            tag.putBoolean(TAG_HOLDING_HAMMER, true);
            tag.put(TAG_STASHED_ITEM, this.stashedItem.save(new CompoundTag()));
        }

        // As duas ordens do menu de perguntas sobrevivem ao save, ao contrario de tudo que a
        // animacao guarda: elas sao o que o dono pediu, nao o que esta acontecendo agora.
        tag.putBoolean(TAG_SITTING, isSitting());
        tag.putBoolean(TAG_DEFENDING, isDefending());

        // A recomposicao e contada no dono, que pode deslogar no meio dela: sem esta tag, o Jester
        // voltaria do reload livre para teleportar antes da hora.
        tag.putBoolean(TAG_RECOVERING, this.recovering);

        tag.putString(TAG_SKIN, getSkinId());
        tag.putBoolean(TAG_SKIN_SLIM, isSkinSlim());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        // O NBT guarda o valor base dos atributos, entao um Jester salvo antes do buff voltaria com
        // a vida antiga e sem armadura. Nada no mod mexe nesses valores base em jogo, entao reaplicar
        // as constantes aqui e seguro e atualiza os Jesters que ja existem no mundo. A vida atual e
        // escalada junto, na mesma proporcao: quem estava cheio continua cheio, e quem estava ferido
        // nao precisa de minutos de regeneracao so para voltar a proporcao em que estava.
        float savedMaxHealth = this.getMaxHealth();
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(MAX_HEALTH);
        if (savedMaxHealth > 0.0F && savedMaxHealth != this.getMaxHealth()) {
            this.setHealth(this.getHealth() * this.getMaxHealth() / savedMaxHealth);
        }
        this.getAttribute(Attributes.ARMOR).setBaseValue(ARMOR);
        this.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(ARMOR_TOUGHNESS);
        setOwner(tag.hasUUID(TAG_OWNER) ? tag.getUUID(TAG_OWNER) : null);
        // A Jester saved before personalities existed is a Sassy one; writing that down for its
        // owner is what lets the world-edit screen find and change it later.
        if (this.ownerUUID != null && this.level() instanceof ServerLevel level
                && !PersonalityStore.has(level, this.ownerUUID)) {
            PersonalityStore.set(level, this.ownerUUID, Personality.SASSY);
        }
        this.mood.load(tag.getCompound(TAG_MOOD));
        // A world saved before hunger existed has no Satiety tag, and loads back full.
        this.satiety.load(tag.getCompound(TAG_SATIETY));
        this.syncSatiety();
        // Same story: no tag before this system existed, and an empty one is a companion with no
        // tastes yet rather than a broken load.
        this.preferences.load(tag.getCompound(TAG_PREFERENCES));
        this.memories.load(tag.getCompound(TAG_MEMORIES));
        this.memoryTriggers.load(tag.getCompound(TAG_TRIGGERS));

        // A world saved before this system existed has no Speech tag; getCompound hands back an
        // empty one and every load below simply starts from zero.
        CompoundTag speechTag = tag.getCompound(TAG_SPEECH);
        this.eventLog.load(speechTag);
        this.biomeTrigger.load(speechTag);
        this.structureTrigger.load(speechTag);
        this.acquaintance.load(speechTag);
        this.firstMeeting.load(speechTag);

        // Um mundo salvo no meio de um golpe volta com o martelo na mao e sem acao nenhuma rodando:
        // o tick guarda o martelo e devolve o item no primeiro tick em que ele entra em jogo.
        this.holdingHammer = tag.getBoolean(TAG_HOLDING_HAMMER);
        this.stashedItem = this.holdingHammer
                ? ItemStack.of(tag.getCompound(TAG_STASHED_ITEM))
                : ItemStack.EMPTY;

        // Um mundo salvo antes destas ordens existirem nao tem as tags, e getBoolean devolve false:
        // um Jester de pe e fora do modo defensivo, que e onde todo mundo comeca.
        this.entityData.set(DATA_SITTING, tag.getBoolean(TAG_SITTING));
        this.entityData.set(DATA_DEFENDING, tag.getBoolean(TAG_DEFENDING));
        this.recovering = tag.getBoolean(TAG_RECOVERING);

        // Sem tag (mundo de antes das skins) ou com um preset que saiu do jar numa versao nova: volta
        // para o padrao. O slim sai do registro, nao do NBT, para um preset nunca ficar no modelo
        // errado se a classificacao dele mudar.
        // Uma skin enviada fica como esta, com o slim salvo: o arquivo vive no servidor e, se tiver
        // sumido, quem descobre e o primeiro pedido da imagem (RequestSkinPacket), que devolve o
        // Jester ao padrao.
        String savedSkin = tag.getString(TAG_SKIN);
        if (JesterSkins.customHash(savedSkin).isPresent()) {
            setSkin(savedSkin, tag.getBoolean(TAG_SKIN_SLIM));
        } else {
            JesterSkins.Preset skin = JesterSkins.resolve(savedSkin);
            setSkin(skin.id(), skin.slim());
        }
    }

    public ItemStack getHeldItem() {
        return this.getItemBySlot(EquipmentSlot.MAINHAND);
    }

    public void setHeldItem(ItemStack stack) {
        this.setItemSlot(EquipmentSlot.MAINHAND, stack);
    }

    /**
     * Ele nao larga no chao o que esta segurando quando morre.
     *
     * <p>O padrao do vanilla e 8,5% por slot quando quem matou foi um jogador, e com o renascimento
     * isso deixaria de ser um drop e passaria a ser <b>duplicacao</b>: o Jester volta do NBT
     * capturado antes da morte, ou seja, de mao cheia — e o mesmo item ainda estaria no chao onde
     * ele caiu. Zero aqui e a leitura certa das duas pontas: o que e dele continua sendo dele, e
     * atras dele nao fica copia de nada.
     */
    @Override
    protected float getEquipmentDropChance(EquipmentSlot slot) {
        return 0.0F;
    }

    /**
     * Whether this companion is willing to pick up the given item off the ground. Ele e curioso, nao
     * ganancioso: qualquer item serve, e de mao cheia ele troca pelo novo em vez de ignorar.
     */
    public boolean wantsToPickUp(ItemStack stack) {
        return true;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", ANIM_TRANSITION_TICKS, this::mainController));

        // Controller separado so para animacoes de acao. Ele fica parado (STOP) enquanto nada e
        // disparado, e o triggerAnim do GeckoLib passa por cima ate a animacao acabar. Como ele roda
        // em paralelo ao "main", os bones que a hitkill escreve ficam com o valor dela; os que ela
        // nao toca continuam vindo da walk/bob.
        controllers.add(new AnimationController<>(this, ACTION_CONTROLLER, ANIM_TRANSITION_TICKS,
                state -> PlayState.STOP)
                .setAnimationSpeed(HITKILL_SPEED)
                .triggerableAnim(HITKILL_TRIGGER, HITKILL));

        // O swing mora num controller so dele porque toca na velocidade original, e a velocidade e
        // do controller e nao da animacao. Ele escreve apenas o right_arm: cabeca, pernas e corpo
        // continuam vindo da walk/bob, entao o Jester golpeia sem congelar o resto do boneco.
        //
        // Sem blend de entrada, de proposito. O swing tem um segundo, e os cinco ticks do blend
        // padrao comiam um quarto dele: o braco subia devagar por causa da transicao e so entao o
        // golpe acontecia, no que sobrou. A animacao ja comeca na propria pose de repouso do braco,
        // entao nao ha salto nenhum para suavizar.
        controllers.add(new AnimationController<>(this, SWING_CONTROLLER, 0,
                state -> PlayState.STOP)
                .triggerableAnim(SWING_TRIGGER, SWING));

        // A descida ate o chao e o golpe pesado, cada um no seu controller: o sentar na velocidade em
        // que foi animado, o golpe pesado encurtado pelo HEAVY_SWING_SPEED. Registrados por ultimo de
        // proposito: os dois coreografam o boneco inteiro, e quem escreve um bone por ultimo e quem
        // manda nele.
        controllers.add(new AnimationController<>(this, SIT_CONTROLLER, 0,
                state -> PlayState.STOP)
                .triggerableAnim(SIT_TRIGGER, SITTING));

        controllers.add(new AnimationController<>(this, HEAVY_SWING_CONTROLLER, 0,
                state -> PlayState.STOP)
                .setAnimationSpeed(HEAVY_SWING_SPEED)
                .triggerableAnim(HEAVY_SWING_TRIGGER, HEAVY_SWING));

        // A performance, no mesmo molde e depois de todos: ela coreografa o boneco inteiro e tem de
        // mandar em todos os bones enquanto roda.
        controllers.add(new AnimationController<>(this, PERFORMANCE_CONTROLLER, 0,
                state -> PlayState.STOP)
                .triggerableAnim(PERFORMANCE_TRIGGER, PERFORMANCE));
    }

    /**
     * Dispara a animacao de hitkill. Servidor apenas: o triggerAnim sincroniza para os clientes.
     *
     * <p>O martelo entra na mao aqui, e nao no troco, para valer para qualquer disparo — o comando de
     * debug inclusive. O que ele estivesse segurando fica guardado e volta quando a animacao acaba:
     * a animacao e um momento, nao um motivo para ele perder o que carregava.
     */
    public void playHitKill() {
        triggerAnim(ACTION_CONTROLLER, HITKILL_TRIGGER);
        this.actionYaw = this.getYRot();
        this.entityData.set(DATA_ACTION_TICKS, HITKILL_TICKS);
        this.sittingDownAction = false;
        this.entityData.set(DATA_POSE_CHOREOGRAPHED, true);
        this.drawHammer();
    }

    /**
     * Dispara o swing curto. Servidor apenas, como a hitkill — o triggerAnim sincroniza para os
     * clientes.
     *
     * <p>Nenhum comportamento chama isto: quem ataca no modo defensivo e o {@link #playHeavySwing()}.
     * Sobra como o unico jeito de ver a animacao curta, pelo comando de debug, e por isso ainda
     * passa pela trava de acao e pelo martelo na mao — quem a olha quer ve-la como ela sairia no
     * jogo, e nao um braco se mexendo com a mao vazia.
     */
    public void playSwing() {
        triggerAnim(SWING_CONTROLLER, SWING_TRIGGER);
        this.actionYaw = this.getYRot();
        this.entityData.set(DATA_ACTION_TICKS, SWING_TICKS);
        this.sittingDownAction = false;
        this.entityData.set(DATA_POSE_CHOREOGRAPHED, false);
        this.drawHammer();
    }

    /**
     * Dispara o golpe pesado: o ataque do modo defensivo. Servidor apenas.
     *
     * <p>Coreografa o boneco inteiro, ao contrario do swing curto — a animacao escreve cabeca,
     * corpo, bracos e pernas — entao entra com {@code POSE_CHOREOGRAPHED} ligado, como a hitkill,
     * para o renderer largar a cabeca em vez de brigar com ela pelo mesmo bone.
     */
    public void playHeavySwing() {
        triggerAnim(HEAVY_SWING_CONTROLLER, HEAVY_SWING_TRIGGER);
        this.actionYaw = this.getYRot();
        this.entityData.set(DATA_ACTION_TICKS, HEAVY_SWING_TICKS);
        this.sittingDownAction = false;
        this.entityData.set(DATA_POSE_CHOREOGRAPHED, true);
        this.drawHammer();
    }

    /**
     * Toca a performance uma vez. Servidor apenas, como as outras.
     *
     * <p>Sem martelo na mao: fazer um numero nao e golpear. Coreografada, entao o renderer larga a
     * cabeca e a pose de hold sai de cena pelos cinco segundos — a animacao ja escreve os dois
     * bracos e um item levantado por cima dela sairia do lugar.
     */
    public void playPerformance() {
        triggerAnim(PERFORMANCE_CONTROLLER, PERFORMANCE_TRIGGER);
        this.actionYaw = this.getYRot();
        this.entityData.set(DATA_ACTION_TICKS, PERFORMANCE_TICKS);
        this.sittingDownAction = false;
        this.entityData.set(DATA_POSE_CHOREOGRAPHED, true);
    }

    /**
     * Trava o passo por {@code ticks}, sem animacao nenhuma por cima.
     *
     * <p>A mesma trava das animacoes — {@code travel} zera a entrada de caminhada e o {@code tick}
     * devolve as rotacoes ao {@code actionYaw} —, so que sem {@code triggerAnim}: o boneco continua
     * no idle de sempre, de pe e respirando, e apenas nao sai do lugar nem vira a cabeca.
     *
     * <p>Existe para a cena da invocacao, que precisa dele plantado entre o nascimento e o inicio do
     * numero. Nao e coreografada de proposito: com {@code POSE_CHOREOGRAPHED} ligado o renderer
     * largaria a cabeca e a pose de hold sem ter animacao nenhuma para por no lugar delas.
     */
    public void holdStill(int ticks) {
        this.actionYaw = this.getYRot();
        this.entityData.set(DATA_ACTION_TICKS, ticks);
        this.sittingDownAction = false;
        this.entityData.set(DATA_POSE_CHOREOGRAPHED, false);
    }

    /**
     * Toca a descida ate o chao e trava o passo enquanto ela roda.
     *
     * <p>Sem martelo na mao: sentar nao e um golpe. Coreografada, como a hitkill — a animacao leva
     * o corpo inteiro, cabeca inclusive.
     */
    private void playSitDown() {
        triggerAnim(SIT_CONTROLLER, SIT_TRIGGER);
        this.actionYaw = this.getYRot();
        this.entityData.set(DATA_ACTION_TICKS, SITTING_TICKS);
        this.sittingDownAction = true;
        this.entityData.set(DATA_POSE_CHOREOGRAPHED, true);
    }

    /**
     * Regrava o yaw que a acao esta segurando, para o de agora.
     *
     * <p>Existe para quem move o Jester no meio de uma animacao: a trava do {@code tick} devolve as
     * rotacoes ao valor guardado todo tick, entao virar o corpo sem passar por aqui seria desfeito
     * no tick seguinte e ele terminaria o golpe olhando para onde estava antes.
     */
    public void repinActionYaw() {
        this.actionYaw = this.getYRot();
    }

    /** Guarda o que estava na mao e troca pelo martelo. Nao faz nada se ele ja esta empunhado. */
    private void drawHammer() {
        if (this.holdingHammer) {
            return;
        }

        this.stashedItem = this.getHeldItem().copy();
        this.holdingHammer = true;
        this.setHeldItem(new ItemStack(ModItems.RUBBER_HAMMER.get()));
    }

    /** Devolve a mao ao que ela tinha antes do martelo. */
    private void sheatheHammer() {
        this.holdingHammer = false;
        this.setHeldItem(this.stashedItem);
        this.stashedItem = ItemStack.EMPTY;
    }

    /** A caçada em curso, para o {@link com.aikostar.companion.entity.goal.HuntGoal} ler o alvo. */
    public Retaliation getRetaliation() {
        return this.retaliation;
    }

    /** O ataque especial, para o efeito do "Save me" que o dispara. */
    public HelpStrike getHelpStrike() {
        return this.helpStrike;
    }

    /** Quanto dura a hitkill, em ticks. O troco conta o descanso dele a partir daqui. */
    public static int hitKillTicks() {
        return HITKILL_TICKS;
    }

    /**
     * Ticks entre o inicio da hitkill e o frame em que a mao chega no alvo. Sai da mesma conta da
     * duracao, entao acelerar a animacao adianta o dano na mesma proporcao.
     */
    public static int hitKillHitTicks() {
        return scaledTicks(HITKILL_HIT_SECONDS, HITKILL_SPEED);
    }

    /** Quanto dura o golpe pesado, em ticks. Mesma conta do swing: ele toca na velocidade animada. */
    public static int heavySwingTicks() {
        return HEAVY_SWING_TICKS;
    }

    /** Ticks entre o inicio do golpe pesado e o frame em que o martelo chega no alvo. */
    public static int heavySwingHitTicks() {
        return scaledTicks(HEAVY_SWING_HIT_SECONDS, HEAVY_SWING_SPEED);
    }

    /**
     * Se uma animacao de acao esta tocando agora. Verdadeiro nos dois lados: o servidor usa para
     * travar o passo, o renderer para largar o controle da cabeca e deixar a animacao mandar nela.
     */
    public boolean isPerformingAction() {
        return this.entityData.get(DATA_ACTION_TICKS) > 0;
    }

    /**
     * Ticks que ainda faltam para a acao em curso acabar; 0 quando nao ha nenhuma.
     *
     * <p>Sincronizado, entao o renderer le o mesmo numero que o servidor. E dele que sai o desvanecer
     * da pose de hold na entrada e na saida do swing.
     */
    public int actionTicksRemaining() {
        return this.entityData.get(DATA_ACTION_TICKS);
    }

    /**
     * Se a animacao em curso manda no boneco inteiro, e a pose do renderer tem de sair de cena.
     * Verdadeiro so durante a hitkill; um swing deixa cabeca e pose de hold no lugar.
     */
    public boolean isPoseChoreographed() {
        return this.isPerformingAction() && this.entityData.get(DATA_POSE_CHOREOGRAPHED);
    }

    /**
     * Corta o passo enquanto a acao roda.
     *
     * <p>Roda depois dos goals e do navigation.tick e antes do moveControl, entao a rota que os goals
     * acabaram de pedir morre antes de virar movimento — nao ha o meio passo que sobraria se
     * parassemos a navegacao no fim do tick.
     */
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();

        int remaining = this.entityData.get(DATA_ACTION_TICKS);
        if (remaining <= 0) {
            return;
        }

        this.entityData.set(DATA_ACTION_TICKS, remaining - 1);
        if (remaining == 1) {
            this.sittingDownAction = false;
        }
        this.getNavigation().stop();
        // Um pulo pedido pelo moveControl no tick anterior ainda sairia aqui: o Jester subiria reto,
        // parado na pose, e pareceria preso no ar.
        this.setJumping(false);
        // E se ele ja estava subindo, a subida acaba agora em vez de terminar o arco do pulo.
        double vy = Math.min(this.getDeltaMovement().y, 0.0D);
        this.setDeltaMovement(0.0D, vy, 0.0D);
    }

    /**
     * Sem knockback enquanto uma acao roda.
     *
     * <p>O {@code customServerAiStep} zera o horizontal a cada tick mas deixa o vertical passar, entao
     * uma pancada no meio do golpe jogava o Jester para cima e ele subia e descia reto, congelado na
     * pose — o "flutuando no ar". Plantado durante a animacao, o golpe tambem nao sai do lugar.
     */
    @Override
    public void knockback(double strength, double x, double z) {
        if (this.isPerformingAction()) {
            return;
        }
        super.knockback(strength, x, z);
    }

    /**
     * Zera a entrada de caminhada durante a acao, deixando so a gravidade passar. A navegacao ja foi
     * parada acima; isto pega o que o moveControl ainda tivesse guardado do tick anterior, e vale
     * tambem no cliente, onde nao ha AI nenhuma para parar.
     */
    @Override
    public void travel(net.minecraft.world.phys.Vec3 input) {
        super.travel(isPerformingAction() ? net.minecraft.world.phys.Vec3.ZERO : input);
    }

    private PlayState mainController(AnimationState<CompanionEntity> state) {
        // Sentado e parado nao ha o que decidir: nem agachar, nem balancar de pe. O idle sentado e a
        // unica coisa que toca, e a descida ate ele vem do SIT_CONTROLLER por cima.
        //
        // O "e parado" nao e detalhe. O medo e a caçada estao acima do SitGoal e movem o Jester com
        // a ordem ainda de pe — sem esta condicao ele fugiria de um creeper deslizando sentado. Fora
        // do lugar, ele anda como qualquer um; parando de novo, volta a sentar sem nada mais fazer.
        if (isSitting() && !state.isMoving()) {
            this.wasCrouchPose = isCrouchPose();
            return state.setAndContinue(IDLE_SITTING);
        }

        boolean crouching = isCrouchPose();

        // Agachar e levantar sao secos; trocar de idle para walk ja agachado nao. O transitionLength
        // vale para a troca que esta comecando, entao so zeramos no frame em que a pose vira — se
        // zerassemos durante o crouch inteiro, andar e parar agachado tambem perderia o blend.
        state.getController().transitionLength(
                crouching == this.wasCrouchPose ? ANIM_TRANSITION_TICKS : 0);
        this.wasCrouchPose = crouching;

        if (state.isMoving()) {
            return state.setAndContinue(crouching ? CROUCH_WALK : WALK);
        }
        return state.setAndContinue(crouching ? CROUCH_IDLE : BOB);
    }

    /** Se o Jester esta sentado esperando. Lido nos dois lados. */
    public boolean isSitting() {
        return this.entityData.get(DATA_SITTING);
    }

    /**
     * Manda o Jester sentar ou levantar. Servidor apenas.
     *
     * <p>Sentar dispara a animacao de descer, que trava o passo pelo tempo dela; levantar so devolve
     * o controle e o blend normal leva o boneco de volta ao idle de pe. Chamar com o valor que ja
     * esta ligado nao faz nada: pedir <i>"Sit down"</i> a um Jester ja sentado tem que soar como a
     * corrente escrita — <i>"Still sitting."</i> — e nao fazer ele sentar de novo.
     */
    public void setSitting(boolean sitting) {
        if (sitting == isSitting()) {
            return;
        }

        this.entityData.set(DATA_SITTING, sitting);
        if (sitting) {
            // Sentar contraria o chamado, entao o chamado morre aqui. Guardado, ele ficaria parado
            // com o prazo congelado (o SitGoal segura o movimento) e dispararia quando levantasse.
            this.comeGoal.cancelSummon();
            playSitDown();
        } else {
            cancelSitDownAction();
        }
        this.getNavigation().stop();
    }

    /**
     * Corta a descida do sentar se ela ainda estiver rodando quando ele levanta.
     *
     * <p>Sentar e, no tick seguinte, apanhar ou ouvir <i>"Come to me"</i> deixaria o Jester de pe com
     * a trava da acao ligada pelos ~29 ticks restantes: {@code travel} zerado e as tres rotacoes
     * presas no {@code actionYaw}. Ele ficaria plantado olhando para o lado errado enquanto o creeper
     * chega. Nada disso faz sentido depois que ele deixou de sentar, entao o contador, a pose
     * coreografada e a propria animacao saem juntos.
     *
     * <p>So mexe se a acao em curso for mesmo a descida — um golpe que estivesse rodando ao mesmo
     * tempo continua o seu tempo normal.
     */
    private void cancelSitDownAction() {
        if (!this.sittingDownAction) {
            return;
        }

        this.sittingDownAction = false;
        this.entityData.set(DATA_ACTION_TICKS, 0);
        this.entityData.set(DATA_POSE_CHOREOGRAPHED, false);
        stopTriggeredAnimation(SIT_CONTROLLER, SIT_TRIGGER);
    }

    /**
     * Manda o Jester vir ate o dono. Servidor apenas.
     *
     * <p>Levanta quem estiver sentado: um Jester que respondesse <i>"Coming."</i> e ficasse no chao
     * seria pior do que nao ter o efeito. E a unica <em>ordem</em> que desfaz o sentar; as outras
     * saidas nao sao ordens, e sim coisas acontecendo com ele — apanhar, ou ter um alvo para
     * revidar. Sozinho ele nunca levanta.
     */
    public void summonToOwner() {
        setSitting(false);
        this.comeGoal.summon();
    }

    /** Se ha um chamado em curso. Para o comando de debug dizer o que aconteceu. */
    public boolean isSummoned() {
        return this.comeGoal.isSummoned();
    }

    /** Se o modo defensivo esta ligado. Lido nos dois lados. */
    public boolean isDefending() {
        return this.entityData.get(DATA_DEFENDING);
    }

    /**
     * Liga ou desliga o modo defensivo. Servidor apenas.
     *
     * <p>Desligar solta o alvo na hora, em vez de deixar o golpe em curso terminar a briga: quem
     * pediu <i>"Calm down"</i> quer o Jester parado agora, e um ultimo martelo depois do pedido
     * leria como o comando ter sido ignorado.
     */
    public void setDefending(boolean defending) {
        this.entityData.set(DATA_DEFENDING, defending);
        if (!defending) {
            this.setTarget(null);
        }
    }

    /** Whether the crouch pose is being held. Lido nos dois lados. */
    public boolean isCrouchPose() {
        return this.entityData.get(DATA_CROUCH_POSE);
    }

    /**
     * Se a pose atual foi presa pelo comando de debug. Enquanto for, {@link CrouchMimic} nao encosta
     * nela: o comando existe para segurar o modelo agachado e o dono andar em volta conferindo, e a
     * imitacao desligaria a pose no primeiro passo.
     */
    public boolean isCrouchForced() {
        return this.crouchForced;
    }

    /**
     * Se a pose de hold esta presa pelo comando de debug. Lido nos dois lados.
     *
     * <p>Prender aqui so decide se o braco levanta com a mao vazia. Nao passa por cima de nada: as
     * animacoes que mandam no braco direito continuam tirando a pose de cena, que e o ponto de poder
     * deixa-la ligada enquanto se dispara uma delas.
     */
    public boolean isHoldPoseForced() {
        return this.entityData.get(DATA_HOLD_POSE);
    }

    /** Liga/desliga a pose de hold de debug e devolve o estado novo. Servidor apenas. */
    public boolean toggleHoldPose() {
        boolean next = !isHoldPoseForced();
        this.entityData.set(DATA_HOLD_POSE, next);
        return next;
    }

    /** Liga/desliga a pose de crouch de debug e devolve o estado novo. Servidor apenas. */
    public boolean toggleCrouchPose() {
        boolean next = !isCrouchPose();
        this.crouchForced = next;
        setCrouchPose(next);
        return next;
    }

    public void setCrouchPose(boolean crouching) {
        this.entityData.set(DATA_CROUCH_POSE, crouching);
        applyCrouchSlowdown(crouching);
    }

    /**
     * Casa o modificador de velocidade com a pose. Por UUID fixo e sempre removendo antes de somar,
     * para que chamar duas vezes nao empilhe dois cortes de 70%.
     */
    private void applyCrouchSlowdown(boolean crouching) {
        AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }

        speed.removeModifier(CROUCH_SLOWDOWN_ID);
        if (crouching) {
            speed.addTransientModifier(CROUCH_SLOWDOWN);
        }
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
