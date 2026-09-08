package com.aikostar.companion.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Agachar junto: enquanto o dono estiver agachado de frente para o companion, e perto dele, o
 * companion agacha tambem.
 *
 * <p>E imitacao, nao obediencia: so vale quando o dono esta claramente interagindo — perto, na
 * frente do companion e olhando para ele. Um jogador que passa agachado ao lado dele, esgueirando-se
 * de um creeper, nao esta pedindo nada, e mimetizar ali so serviria para prender o companion na
 * pose lenta enquanto ele tenta acompanhar.
 *
 * <p>As duas checagens de angulo dizem coisas diferentes e as duas fazem falta. O arco frontal do
 * <em>companion</em> e o "na frente dele" literal: agachar imitando alguem que esta atras das suas
 * costas nao parece imitacao, parece coincidencia. E o olhar do <em>dono</em> e o que separa
 * agachar-para-ele de agachar-por-perto-dele.
 *
 * <p>Os dois atrasos existem porque a tecla de shift e nervosa. {@link #REACT_TICKS} evita que um
 * toque no shift ao pular ou ao chegar na beirada de um bloco vire uma agachada; {@link #HOLD_TICKS}
 * evita que soltar o shift por um frame — pulando, ou virando a camera — faca o companion levantar e
 * agachar de novo. Sem eles a pose pisca, e trocar de pose zera o blend da animacao de proposito.
 *
 * <p>Server side apenas: quem escreve a pose e o servidor, que a sincroniza para o renderer.
 */
public class CrouchMimic {
    /** Ate onde a imitacao vale, em blocos. Perto o bastante para ser uma conversa. */
    private static final double RANGE = 6.0D;

    /** Cosseno da meia-abertura do arco frontal do companion: 60 graus para cada lado. */
    private static final double COMPANION_FRONT_ARC = 0.5D;

    /**
     * Cosseno da meia-abertura do olhar do dono, mais larga que a do companion: o jogador agachado
     * costuma olhar para o chao um pouco ao lado, e exigir mira fina aqui transformaria a imitacao
     * num teste de pontaria.
     */
    private static final double OWNER_LOOK_ARC = 0.3D;

    /** Ticks de shift segurado antes do companion acompanhar. */
    private static final int REACT_TICKS = 6;

    /** Ticks que a pose sobrevive depois de o dono levantar ou sair do arco. */
    private static final int HOLD_TICKS = 8;

    private final CompanionEntity companion;

    /** Ticks seguidos com todas as condicoes satisfeitas; zera assim que uma falha. */
    private int matchedTicks;

    /** Ticks restantes de pose depois que as condicoes falharam. */
    private int holdTicks;

    /** Se a pose atual foi ligada por aqui, para nunca desligar a de outra pessoa. */
    private boolean mimicking;

    public CrouchMimic(CompanionEntity companion) {
        this.companion = companion;
    }

    /** Le o dono e acerta a pose do companion. Server side apenas. */
    public void tick() {
        // A pose forcada pelo comando de debug ganha de tudo: ela existe justamente para segurar o
        // companion agachado enquanto se olha o modelo, e o dono anda em volta para conferir.
        if (this.companion.isCrouchForced()) {
            this.matchedTicks = 0;
            this.holdTicks = 0;
            this.mimicking = false;
            return;
        }

        // Sentado ele nao imita, e a pose sai junto. Agachar sentado nao aparece na tela — a pose de
        // sentar leva o corpo inteiro — entao o crouchPose ficaria ligado por baixo, invisivel, e
        // viraria um agachado no instante em que ele levantasse.
        if (this.companion.isSitting()) {
            this.matchedTicks = 0;
            this.holdTicks = 0;
            if (this.mimicking) {
                this.mimicking = false;
                this.companion.setCrouchPose(false);
            }
            return;
        }

        if (this.isOwnerCrouchingInFront()) {
            this.matchedTicks++;
            this.holdTicks = HOLD_TICKS;
        } else {
            this.matchedTicks = 0;
            if (this.holdTicks > 0) {
                this.holdTicks--;
            }
        }

        // Entrar exige os ticks de reacao; sair espera o hold acabar. Enquanto a pose ja esta ligada
        // o matchedTicks continua contando e o hold e recarregado todo tick, entao segurar o shift
        // mantem a pose sem nenhum outro estado.
        boolean crouch = this.mimicking ? this.holdTicks > 0 : this.matchedTicks >= REACT_TICKS;
        if (crouch == this.mimicking) {
            return;
        }

        this.mimicking = crouch;
        this.companion.setCrouchPose(crouch);
    }

    /**
     * Se o dono esta agachado, perto, dentro do arco frontal do companion, olhando para ele e com
     * linha de visao livre.
     */
    private boolean isOwnerCrouchingInFront() {
        LivingEntity owner = this.companion.getOwner();
        if (owner == null || !owner.isAlive() || owner.isSpectator()
                || owner.level() != this.companion.level() || !owner.isCrouching()) {
            return false;
        }

        if (this.companion.distanceToSqr(owner) > RANGE * RANGE) {
            return false;
        }

        // Horizontal em todos os testes: quem esta agachado num bloco acima ou abaixo continua "na
        // frente", e o pitch so diria que o jogador esta olhando para os pes do companion.
        Vec3 toOwner = owner.position().subtract(this.companion.position());
        Vec3 flat = new Vec3(toOwner.x, 0.0D, toOwner.z);
        if (flat.lengthSqr() < 1.0E-4D) {
            // Em cima um do outro nao ha direcao para medir; a distancia ja disse que esta perto.
            return true;
        }
        flat = flat.normalize();

        if (facing(this.companion).dot(flat) < COMPANION_FRONT_ARC) {
            return false;
        }
        if (facing(owner).dot(flat.reverse()) < OWNER_LOOK_ARC) {
            return false;
        }

        return this.companion.getSensing().hasLineOfSight(owner);
    }

    /**
     * Para onde a entidade esta virada, no plano XZ.
     *
     * <p>Pela cabeca e nao pelo corpo: o corpo de um mob so vira quando ele anda ou quando a cabeca
     * ja passou do limite, entao o companion parado que virou o rosto para o dono continuaria "de
     * costas" por esse teste. Num jogador os dois angulos sao o mesmo valor.
     */
    private static Vec3 facing(LivingEntity entity) {
        float yaw = entity.getYHeadRot() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
    }
}
