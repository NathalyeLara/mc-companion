package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.entity.HitKill;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;

import java.util.EnumSet;

/**
 * Andar ate o alvo que o {@link DefendGoal} apontou e descer o martelo nele com o golpe pesado: o
 * ataque do modo defensivo, e tambem o troco de quem apanhou de um mob com o modo desligado.
 *
 * <p>Um golpe e uma coisa so, do inicio ao fim. Ele comeca com a animacao, o dano sai no meio dela e
 * nenhum outro comeca enquanto a anterior nao terminou — quem garante isso e a trava de acao da
 * propria entidade, a mesma da hitkill: enquanto ela esta ligada o Jester nao anda, nao gira e este
 * goal nao pede outro golpe.
 *
 * <p>O dano nao sai junto com o inicio da animacao. Espera o ponto em que o martelo chega la, que a
 * entidade calcula em {@link CompanionEntity#heavySwingHitTicks()}; e o mesmo desenho da caçada, e pela
 * mesma razao — bater no frame 0 daria dano com o braco ainda em baixo.
 */
public class HeavyAttackGoal extends Goal {
    /**
     * Dano do golpe no que o martelo <b>nao</b> derruba de uma vez, fixo em vez de vir do
     * {@code ATTACK_DAMAGE}.
     *
     * <p>Tem que ser fixo: o martelo entra na mao dele junto com a animacao e carrega um modificador
     * proprio de ataque, entao um dano tirado do atributo mudaria sozinho de valor por causa do item
     * que a propria animacao coloca ali.
     *
     * <p>Quem esta na lista do {@link HitKill#kills} nao passa por aqui: para esses o golpe e o
     * mesmo hit kill do troco e do ataque especial, e o numero abaixo nunca chega a ser lido.
     */
    private static final float DAMAGE = 8.0F;

    /**
     * De quao perto ele levanta o martelo, e ate onde o golpe pega. O alcance do dano e maior porque
     * o alvo tem mais de um segundo de animacao para se mexer depois que o golpe comecou.
     */
    private static final double STRIKE_RANGE = 1.6D;
    private static final double REACH = 4.0D;

    /**
     * Multiplicador de velocidade enquanto ele vai ate o alvo. Acima do passo de seguir o dono: indo
     * brigar ele corre, senao um mob que se afasta andando nunca e alcancado.
     */
    private static final double ENGAGE_SPEED = 1.45D;

    /** Ticks entre dois recalculos de rota, para um alvo que corre continuar alcancavel. */
    private static final int REPATH_INTERVAL = 10;

    /** Descanso entre dois golpes, contado a partir do fim da animacao e nao do dano. */
    private static final int COOLDOWN_TICKS = 8;

    /** Nivel da lentidao que prende o alvo na subida do martelo: 7 niveis tiram 105%, ou seja, tudo. */
    private static final int PIN_AMPLIFIER = 6;

    private final CompanionEntity companion;

    private LivingEntity target;
    private int repathCooldown;

    /** Ticks que faltam para o dano sair; 0 quando nao ha golpe em curso. */
    private int hitCountdown;

    /** Ticks que faltam para poder levantar o martelo de novo. */
    private int cooldown;

    public HeavyAttackGoal(CompanionEntity companion) {
        this.companion = companion;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.companion.isSitting()) {
            return false;
        }

        this.target = this.companion.getTarget();
        if (this.target == null || !this.target.isAlive()) {
            return false;
        }

        // Com o modo defensivo desligado ele so levanta o martelo contra quem levantou primeiro. A
        // mesma linha do DefendGoal, repetida aqui pela mesma razao de antes: um alvo posto por outro
        // caminho nao deve virar briga sozinho — quem desligou o modo pediu para ele parar —, e o
        // troco por uma pancada ja levada nao depende de o dono ter pedido nada.
        return this.companion.isDefending() || this.target == this.companion.getLastHurtByMob();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.repathCooldown = 0;
        this.provoke();
    }

    /**
     * Faz o alvo largar quem ele estava perseguindo e vir para cima do Jester.
     *
     * <p>Sem isto um monstro que estava atras do dono continua andando atras do dono enquanto o
     * martelo sobe, e sai do alcance antes de o golpe descer. Provocado, ele vem de encontro — a
     * briga acontece no meio do caminho e o golpe pega.
     *
     * <p>Pelos dois caminhos do vanilla: o {@code setLastHurtByMob} acorda o {@code HurtByTargetGoal}
     * do mob, que segura o alvo sozinho dali em diante (e chama os parceiros, no caso dos zumbis); o
     * {@code setTarget} cobre quem nao tem esse goal. Repetido a cada recalculo de rota, porque o goal
     * de mirar no jogador pode roubar o alvo de volta.
     */
    private void provoke() {
        // Creeper nao: provocado ele vem ate o Jester para explodir, e chega ja inchando.
        if (this.target instanceof Creeper) {
            return;
        }
        if (!(this.target instanceof Mob mob) || mob.getTarget() == this.companion) {
            return;
        }
        mob.setLastHurtByMob(this.companion);
        mob.setTarget(this.companion);
    }

    @Override
    public void stop() {
        this.target = null;
        this.hitCountdown = 0;
        this.companion.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.companion.getLookControl().setLookAt(this.target, 30.0F, this.companion.getMaxHeadXRot());

        if (this.cooldown > 0) {
            this.cooldown--;
        }

        // Golpe em curso: so a contagem anda. O resto do tick nao existe enquanto o martelo esta no ar.
        if (this.hitCountdown > 0) {
            this.tickAttack();
            return;
        }

        // A animacao ainda esta rodando depois do dano. A entidade ja corta o passo sozinha; pedir
        // rota aqui so encheria a navegacao de caminhos parados no mesmo tick.
        if (this.companion.isPerformingAction()) {
            return;
        }

        if (this.inRange(STRIKE_RANGE)) {
            // Chegou: parar de empurrar antes de golpear, senao ele continua tentando entrar dentro
            // do alvo e o empurra para fora do alcance enquanto a animacao comeca.
            this.companion.getNavigation().stop();
            // So com os pes no chao: comecado no meio de um pulo, a trava da animacao congelava o
            // Jester no ar pelo resto do golpe. Na agua ele boia e nunca esta no chao, entao ali vale
            // tambem — senao nao briga com um afogado.
            if (this.cooldown <= 0 && (this.companion.onGround() || this.companion.isInWater())) {
                this.beginAttack();
            }
            return;
        }

        if (--this.repathCooldown > 0) {
            return;
        }
        this.repathCooldown = this.adjustedTickDelay(REPATH_INTERVAL);
        this.provoke();
        this.companion.getNavigation().moveTo(this.target, ENGAGE_SPEED);
    }

    /** Toca a animacao e marca a hora do dano. */
    private void beginAttack() {
        this.hitCountdown = CompanionEntity.heavySwingHitTicks();
        this.faceTarget();
        this.companion.playHeavySwing();
        this.pinTarget();
    }

    /**
     * Prende o alvo no lugar enquanto o martelo sobe.
     *
     * <p>O dano so sai no meio da animacao, e nesse tempo um mob rapido — a aranha principalmente —
     * saia do alcance e o golpe acertava o ar. Uma lentidao forte (sem particulas) pelo tempo exato
     * da subida segura o alvo ali; ele volta a andar assim que o martelo desce.
     */
    private void pinTarget() {
        this.target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                this.hitCountdown + 2, PIN_AMPLIFIER, false, false));
        this.target.setDeltaMovement(0.0D, this.target.getDeltaMovement().y, 0.0D);
    }

    /** Corre a contagem do golpe e resolve o dano quando ela zera. */
    private void tickAttack() {
        // O pavio de um creeper nao corre enquanto o martelo sobe: senao ele explodia antes do golpe
        // que o derruba, porque a subida e quase tao longa quanto o pavio inteiro.
        if (this.target instanceof Creeper creeper) {
            creeper.setSwellDir(-1);
        }

        this.hitCountdown--;
        if (this.hitCountdown > 0) {
            return;
        }

        this.strike();

        // Contado do fim da animacao, nao daqui: o que sobra dela ainda trava o Jester no lugar, e
        // um descanso que comecasse no dano deixaria o proximo golpe valer antes de ele se mexer.
        this.cooldown = CompanionEntity.heavySwingTicks() - CompanionEntity.heavySwingHitTicks() + COOLDOWN_TICKS;
    }

    /**
     * Aplica o dano se o alvo ainda estiver ao alcance. Errar e so isso: o alvo continua marcado.
     *
     * <p>Zumbi, esqueleto, creeper e enderman caem de uma vez — a lista do {@link HitKill#kills} —
     * e com o tipo de dano do martelo, que passa por armadura e resistencia. O martelo do Jester e
     * um so: o que ele faz com quem bate no dono e o mesmo que faz com quem bate nele.
     */
    private void strike() {
        if (this.target == null || !this.target.isAlive() || !this.inRange(REACH)) {
            return;
        }

        if (HitKill.kills(this.target)) {
            this.target.hurt(HitKill.source(this.companion), HitKill.LETHAL_DAMAGE);
            return;
        }

        this.target.hurt(this.companion.damageSources().mobAttack(this.companion), DAMAGE);
    }

    /** Se o alvo esta dentro da distancia dada, medida de hitbox a hitbox. */
    private boolean inRange(double distance) {
        return this.target != null
                && this.companion.getBoundingBox().inflate(distance).intersects(this.target.getBoundingBox());
    }

    /**
     * Vira o Jester para o alvo, antes de a animacao comecar.
     *
     * <p>Precisa ser antes: o {@code playHeavySwing} guarda o yaw do momento e prende as tres rotacoes
     * nele pelo resto da animacao. Virar depois nao teria efeito nenhum.
     */
    private void faceTarget() {
        double dx = this.target.getX() - this.companion.getX();
        double dz = this.target.getZ() - this.companion.getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;

        this.companion.setYRot(yaw);
        this.companion.setYBodyRot(yaw);
        this.companion.setYHeadRot(yaw);
    }
}
