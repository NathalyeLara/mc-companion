package com.aikostar.companion.entity;

import com.aikostar.companion.Companion;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * A caçada: quem bate no Jester vira alvo, e ele vai atras ate encostar o martelo.
 *
 * <p>Sao dois estados, e so dois. <b>Caçando</b>, o alvo esta marcado e o {@link HuntGoal} anda ate
 * ele; <b>golpeando</b>, a animacao esta rodando e o dano tem hora marcada. Passa de um para o outro
 * quando o alvo entra no alcance, e volta para o primeiro se o golpe passar no vazio — o alvo so e
 * largado quando o dano sai de verdade.
 *
 * <p>O golpe nao sai junto com o inicio da animacao: espera o ponto em que a mao chega la, que a
 * propria entidade calcula em {@link CompanionEntity#hitKillHitTicks()}. Bater no frame 0 daria dano
 * com o boneco ainda parado. Como o numero vem de la, acelerar a animacao adianta o dano sozinho.
 *
 * <p>Nada aqui persiste. Sair do mundo e voltar limpa a caçada — e o unico jeito de escapar dela.
 *
 * <p>Server thread apenas.
 */
public class Retaliation {
    /**
     * Alcance do golpe, em blocos, medido de hitbox a hitbox e nao de centro a centro.
     *
     * <p>Casado com o alcance do jogador de proposito. Ele bate de ate 3 blocos, e o Jester fica
     * preso no lugar durante a animacao — nao ha o passo a frente que um mob normal daria. Com um
     * alcance mais curto que o de quem bateu, o troco passava no vazio toda vez que o jogador
     * atacava do limite, que e justamente como se bate em algo que revida.
     */
    private static final double REACH = 3.0D;

    /**
     * De quao perto ele decide levantar o martelo. Mais curto que o {@link #REACH} de proposito: o
     * alvo tem quase um segundo de animacao para sair de perto, e comecar ja no limite do golpe
     * faria quase todo swing passar no vazio.
     */
    private static final double STRIKE_RANGE = 1.8D;

    /**
     * Dano do golpe. Um numero grande em vez de uma morte instantanea escrita na mao para a morte
     * continuar sendo uma morte: conta como golpe do Jester no placar, avisa no chat com a mensagem
     * dele, e um totem ainda salva quem estiver segurando um. O tipo de dano, esse sim, ignora
     * armadura, encantamento e resistencia — e por ai que o "hit kill" e hit kill.
     */
    private static final float LETHAL_DAMAGE = 1.0E9F;

    /** O tipo de dano do martelo, declarado em {@code data/companion/damage_type/hit_kill.json}. */
    private static final ResourceKey<DamageType> HIT_KILL = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(Companion.MOD_ID, "hit_kill"));

    /**
     * De quao longe ele ainda alcanca o alvo dando o bote, na hora exata do golpe.
     *
     * <p>E o que fecha a ultima brecha da caçada. Entre levantar o martelo e ele descer passa perto
     * de um segundo, e o Jester fica preso no lugar durante a animacao — andar de re nesse segundo
     * bastava para o golpe passar no vazio, toda vez. Agora, se o alvo saiu do alcance mas nao saiu
     * daqui, ele aparece colado nele no frame do impacto: o golpe alcanca quem recua.
     */
    private static final double LUNGE_RANGE = 8.0D;

    /** Distancia em que ele para do alvo ao dar o bote. Um corpo de folga, para nao nascer dentro dele. */
    private static final double LUNGE_GAP = 1.0D;

    /**
     * As cores do confete. Cada uma custa um pacote proprio: a cor vive dentro das opcoes da
     * particula, entao o servidor manda um envio por cor, e nao um por particula.
     */
    private static final Vector3f[] CONFETTI_COLORS = {
            new Vector3f(0.94F, 0.20F, 0.24F),  // vermelho
            new Vector3f(0.25F, 0.55F, 0.95F),  // azul
            new Vector3f(1.00F, 0.87F, 0.20F),  // amarelo
            new Vector3f(0.30F, 0.80F, 0.35F),  // verde
            new Vector3f(1.00F, 0.45F, 0.70F),  // rosa
    };

    /**
     * Tamanho de cada papelzinho. O jogo corta em 4.0; dois ja e varias vezes a fagulha de fogos que
     * estava aqui antes, e o bastante para se ler como papel picado e nao como poeira.
     */
    private static final float CONFETTI_SIZE = 2.0F;

    /** Papelzinhos do estouro, divididos entre as cores. */
    private static final int CONFETTI_BURST = 90;

    /**
     * Quantos ticks antes do dano o confete estoura.
     *
     * <p>Antes, e nao junto: o estouro tem que anunciar o golpe, nao acompanha-lo. Tres ticks e o
     * bastante para o papel picado ja estar no ar quando o martelo desce, e curto demais para dar
     * tempo de reagir a ele.
     */
    private static final int CONFETTI_LEAD_TICKS = 3;

    /**
     * Descanso depois de um swing, contado a partir do fim da animacao. Sem ele uma sequencia de
     * pancadas viraria uma fila de animacoes, cada uma reiniciando a anterior, e o Jester ficaria
     * travado no lugar enquanto o jogador batesse.
     */
    private static final int COOLDOWN_TICKS = 20;

    private final CompanionEntity companion;

    /** Quem esta sendo caçado. Nulo quando nao ha caçada em curso. */
    private Player target;

    /** Ticks que faltam para o dano sair; 0 quando nao ha golpe agendado. */
    private int hitCountdown;

    /** Ticks que faltam para poder levantar o martelo de novo. */
    private int cooldown;

    public Retaliation(CompanionEntity companion) {
        this.companion = companion;
    }

    /**
     * Le a pancada que o Jester acabou de levar. Chamado do {@code hurt} da entidade, do mesmo
     * evento que a fala: dano absorvido ou cancelado nunca chega ali, e golpe que nao entrou nao
     * merece resposta.
     */
    public void onHurt(DamageSource source) {
        Entity attacker = source.getEntity();
        // Criativo fica de fora a pedido: o dano nao gruda em quem esta em criativo, entao o troco
        // seria so a animacao, sem consequencia nenhuma.
        if (!(attacker instanceof Player player) || player.isCreative() || player.isSpectator()) {
            return;
        }

        // Trocar de alvo no meio da caçada e permitido; recomecar a mesma, nao. Quem ja esta sendo
        // caçado nao ganha nada por bater de novo.
        this.target = player;
    }

    /** Quem esta sendo caçado agora, para o goal saber para onde andar. Nulo quando nao ha ninguem. */
    public Player getTarget() {
        return this.target;
    }

    /** Se o alvo ja esta perto o bastante para o martelo subir — o goal para de empurrar aqui. */
    public boolean isInStrikeRange() {
        return this.target != null && this.inRange(STRIKE_RANGE);
    }

    /** Conta o tempo ate o golpe, decide quando levantar o martelo e larga alvo que nao existe mais. */
    public void tick() {
        if (this.cooldown > 0) {
            this.cooldown--;
        }

        if (this.hitCountdown > 0) {
            this.tickSwing();
            return;
        }

        if (this.target == null) {
            return;
        }

        if (!this.isValidTarget(this.target)) {
            this.target = null;
            return;
        }

        if (this.cooldown <= 0 && !this.companion.isPerformingAction() && this.inRange(STRIKE_RANGE)) {
            this.beginSwing();
        }
    }

    /** Toca a animacao e marca a hora do dano. */
    private void beginSwing() {
        this.hitCountdown = CompanionEntity.hitKillHitTicks();
        this.faceTarget(this.target);
        this.companion.playHitKill();
    }

    /** Corre a contagem do swing e resolve o golpe quando ela zera. */
    private void tickSwing() {
        this.hitCountdown--;

        // O estouro sai adiantado, em cima de quem vai levar o golpe. E o aviso do martelo: quando
        // o dano chega, o confete ja esta no ar.
        if (this.hitCountdown == CONFETTI_LEAD_TICKS && this.target != null) {
            this.spillConfetti(this.target, CONFETTI_BURST, 1.0D, 0.5D);
        }

        if (this.hitCountdown > 0) {
            return;
        }

        // So o golpe que acertou encerra a caçada. Errou — o alvo saiu de perto durante a animacao —
        // e ele volta a andar atras dele. E o que faz disso uma caçada e nao um troco.
        if (this.strike()) {
            this.target = null;
        }

        // Contado do fim da animacao, nao daqui: o que sobra dela ainda trava o Jester no lugar, e
        // um descanso que comecasse no golpe deixaria o proximo swing valer antes de ele se mexer.
        this.cooldown = CompanionEntity.hitKillTicks() - CompanionEntity.hitKillHitTicks() + COOLDOWN_TICKS;
    }

    /** Aplica o dano, dando o bote se o alvo tiver recuado. Devolve se o golpe pegou. */
    private boolean strike() {
        if (this.target == null || !this.isValidTarget(this.target)) {
            return false;
        }

        if (!this.inRange(REACH) && !this.lunge()) {
            return false;
        }

        return this.target.hurt(this.hitKillSource(), LETHAL_DAMAGE);
    }

    /**
     * Fecha a distancia no frame do impacto, aparecendo colado no alvo.
     *
     * <p>Ele para a {@link #LUNGE_GAP} do alvo, na direcao de onde ja estava, e so se couber ali —
     * um bote que atravessasse parede seria pior do que errar. Se nao couber, o golpe erra e a
     * caçada continua.
     */
    private boolean lunge() {
        if (!this.inRange(LUNGE_RANGE)) {
            return false;
        }

        Vec3 fromTarget = this.companion.position().subtract(this.target.position());
        double flat = Math.sqrt(fromTarget.x * fromTarget.x + fromTarget.z * fromTarget.z);
        // Exatamente em cima do alvo — so acontece se ele estiver dentro da hitbox — nao tem lado
        // para escolher, entao o bote sai pelo norte, que e tao bom quanto qualquer outro.
        Vec3 side = flat < 1.0E-4D
                ? new Vec3(0.0D, 0.0D, 1.0D)
                : new Vec3(fromTarget.x / flat, 0.0D, fromTarget.z / flat);
        Vec3 spot = this.target.position().add(side.scale(LUNGE_GAP));

        if (!this.companion.level().noCollision(this.companion,
                this.companion.getBoundingBox().move(
                        spot.x - this.companion.getX(),
                        spot.y - this.companion.getY(),
                        spot.z - this.companion.getZ()))) {
            return false;
        }

        this.companion.moveTo(spot.x, spot.y, spot.z,
                this.companion.getYRot(), this.companion.getXRot());
        // Virar de novo daqui: ele acabou de mudar de lugar, e o rosto tem que acompanhar ate o fim
        // da animacao — sem isto ele martelaria olhando para onde o alvo estava.
        this.faceTarget(this.target);
        return true;
    }

    /**
     * Solta confete em volta de alguem, dividido entre as cores da festa.
     *
     * <p>Particula de pó em vez da fagulha de fogos que estava aqui antes: a fagulha nao aceita cor
     * nem tamanho, e sai sempre branca e minuscula. O pó carrega os dois na propria opcao — e por
     * isso que o envio e um por cor, e nao um so.
     *
     * <p>Sai do servidor, e nao do renderer, porque tem que aparecer para todo mundo que estiver
     * vendo a cena, nao so para quem esta apanhando.
     */
    private void spillConfetti(Entity around, int count, double spread, double speed) {
        if (!(this.companion.level() instanceof ServerLevel level)) {
            return;
        }

        // Na altura do peito, e nao dos pes: e de la que o confete cai.
        double y = around.getY() + around.getBbHeight() * 0.6D;
        int perColor = Math.max(1, count / CONFETTI_COLORS.length);

        for (Vector3f color : CONFETTI_COLORS) {
            level.sendParticles(new DustParticleOptions(color, CONFETTI_SIZE),
                    around.getX(), y, around.getZ(), perColor, spread, spread, spread, speed);
        }
    }

    /**
     * O dano do martelo, montado a partir do registro do mundo.
     *
     * <p>Um tipo proprio em vez de {@code mobAttack} porque as tags e que fazem o trabalho: o
     * hit_kill esta em bypasses_armor, bypasses_effects, bypasses_enchantments e bypasses_resistance,
     * entao nenhum equipamento diminui o golpe. Com o dano vindo por multiplicacao, netherite com
     * Protecao IV e Resistencia derrubaria qualquer numero fixo a algo sobrevivivel.
     */
    private DamageSource hitKillSource() {
        return new DamageSource(this.companion.level().registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(HIT_KILL), this.companion);
    }

    /** Se o alvo ainda vale a caçada: vivo, no mesmo mundo e ainda alcancavel. */
    private boolean isValidTarget(Player player) {
        return player.isAlive() && !player.isSpectator() && !player.isCreative()
                && player.level() == this.companion.level();
    }

    /** Se o alvo esta dentro da distancia dada, medida de hitbox a hitbox. */
    private boolean inRange(double distance) {
        return this.companion.getBoundingBox().inflate(distance).intersects(this.target.getBoundingBox());
    }

    /**
     * Vira o Jester para o alvo, antes de a animacao comecar.
     *
     * <p>Precisa ser antes: o {@code playHitKill} guarda o yaw do momento e prende as tres rotacoes
     * nele pelo resto da animacao. Virar depois nao teria efeito nenhum.
     */
    private void faceTarget(Player player) {
        double dx = player.getX() - this.companion.getX();
        double dz = player.getZ() - this.companion.getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;

        this.companion.setYRot(yaw);
        this.companion.setYBodyRot(yaw);
        this.companion.setYHeadRot(yaw);
        // Regrava o yaw que a trava da acao segura. Sem isto, virar no meio da animacao — que e o que
        // o bote faz — seria desfeito no tick seguinte.
        this.companion.repinActionYaw();
    }
}
