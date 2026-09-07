package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

import java.util.EnumSet;
import java.util.UUID;

/**
 * Anda atras de quem bateu no Jester, ate ele estar perto o bastante para o martelo.
 *
 * <p>O goal so transporta: quem escolhe o alvo, decide quando golpear e quando a caçada acabou e o
 * {@link com.aikostar.companion.entity.Retaliation}. Aqui so existe o caminho ate la.
 *
 * <p>E a prioridade 0 por um motivo: acima do medo, do seguir o dono, do pegar item do chao. Uma
 * caçada que cedesse a vez para qualquer uma dessas nao seria uma caçada.
 */
public class HuntGoal extends Goal {
    /** Ticks entre dois recalculos de rota, para um alvo que corre continuar alcancavel. */
    private static final int REPATH_INTERVAL = 10;

    /** Quao mais rapido ele anda caçando. Um jogador correndo abre distancia num mob no passo normal. */
    private static final double HUNT_SPEED_BONUS = 0.6D;

    private static final UUID HUNT_SPEED_ID = UUID.fromString("8a3f6d21-9c47-4f18-b6d2-31c07e5a94bb");

    /**
     * A partir de quantos blocos ele para de andar e simplesmente aparece perto.
     *
     * <p>E o que torna a caçada inescapavel. Correr, montar, voar de elytra — tudo isso abre uma
     * distancia que nenhum mob a pe fecha, e sem isto bastaria dar as costas. O limite fica dentro
     * do alcance de percepcao dele, entao ele nunca teleporta para alguem que ja perdeu de vista.
     */
    private static final double TELEPORT_DISTANCE = 20.0D;

    /** Raio da procura por um lugar seguro ao lado do alvo, em blocos. */
    private static final int TELEPORT_SPREAD = 3;

    /** Quantas posicoes ele testa antes de desistir e tentar de novo no tick seguinte. */
    private static final int TELEPORT_TRIES = 12;

    private final CompanionEntity companion;
    private final AttributeModifier speedBonus =
            new AttributeModifier(HUNT_SPEED_ID, "Hunting", HUNT_SPEED_BONUS,
                    AttributeModifier.Operation.MULTIPLY_TOTAL);

    private Player target;
    private int repathCooldown;

    public HuntGoal(CompanionEntity companion) {
        this.companion = companion;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        this.target = this.companion.getRetaliation().getTarget();
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.repathCooldown = 0;
        this.applySpeedBonus(true);
    }

    @Override
    public void stop() {
        this.target = null;
        this.companion.getNavigation().stop();
        this.applySpeedBonus(false);
    }

    @Override
    public void tick() {
        this.companion.getLookControl().setLookAt(this.target, 30.0F, this.companion.getMaxHeadXRot());

        // Durante a animacao a entidade ja corta o passo sozinha. Pedir rota aqui so encheria a
        // navegacao de caminhos que seriam parados no mesmo tick.
        if (this.companion.isPerformingAction()) {
            return;
        }

        if (this.companion.distanceToSqr(this.target) > TELEPORT_DISTANCE * TELEPORT_DISTANCE) {
            this.teleportNearTarget();
            return;
        }

        // Chegou: parar de empurrar e deixar o golpe sair. Sem isto ele continuaria tentando entrar
        // dentro do alvo e o empurraria para longe enquanto a animacao comeca.
        if (this.companion.getRetaliation().isInStrikeRange()) {
            this.companion.getNavigation().stop();
            return;
        }

        if (--this.repathCooldown > 0) {
            return;
        }
        this.repathCooldown = this.adjustedTickDelay(REPATH_INTERVAL);
        this.companion.getNavigation().moveTo(this.target, 1.0D);
    }

    /** Aparece num lugar seguro ao lado do alvo. Silencioso se nao houver nenhum — tenta de novo. */
    private void teleportNearTarget() {
        BlockPos anchor = this.target.blockPosition();

        for (int attempt = 0; attempt < TELEPORT_TRIES; attempt++) {
            int x = anchor.getX() + this.randomOffset();
            int y = anchor.getY() + this.companion.getRandom().nextInt(3) - 1;
            int z = anchor.getZ() + this.randomOffset();

            if (this.canStandAt(new BlockPos(x, y, z))) {
                this.companion.moveTo(x + 0.5D, y, z + 0.5D,
                        this.companion.getYRot(), this.companion.getXRot());
                this.companion.getNavigation().stop();
                return;
            }
        }
    }

    /** Deslocamento aleatorio dentro do raio, nunca zero — ele aparece ao lado, nunca dentro. */
    private int randomOffset() {
        int offset = this.companion.getRandom().nextInt(TELEPORT_SPREAD * 2 + 1) - TELEPORT_SPREAD;
        return offset == 0 ? TELEPORT_SPREAD : offset;
    }

    /** Se da para ele ficar de pe ali: chao andavel, sem perigo, e espaco livre para o corpo. */
    private boolean canStandAt(BlockPos pos) {
        BlockPathTypes path = WalkNodeEvaluator.getBlockPathTypeStatic(this.companion.level(), pos.mutable());
        if (path != BlockPathTypes.WALKABLE) {
            return false;
        }

        return this.companion.level().noCollision(this.companion,
                this.companion.getBoundingBox().move(
                        pos.getX() + 0.5D - this.companion.getX(),
                        pos.getY() - this.companion.getY(),
                        pos.getZ() + 0.5D - this.companion.getZ()));
    }

    /** Liga ou desliga o bonus de velocidade da caçada, sempre removendo antes de somar. */
    private void applySpeedBonus(boolean hunting) {
        AttributeInstance speed = this.companion.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }

        speed.removeModifier(HUNT_SPEED_ID);
        if (hunting) {
            speed.addTransientModifier(this.speedBonus);
        }
    }
}
