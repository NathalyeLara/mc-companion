package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/**
 * Escolhe em quem o Jester vai bater: quem machucou ele, ou quem machucou o dono.
 *
 * <p>Este goal so aponta o alvo; quem anda ate la e quem levanta o martelo e o
 * {@link SwingAttackGoal}. A divisao e a mesma do vanilla, e a mesma que a caçada ja usa entre o
 * {@link com.aikostar.companion.entity.Retaliation} e o {@link HuntGoal}.
 *
 * <p>Jogador nunca entra aqui. O que o Jester tem com jogador ja e resolvido em outro lugar — quem
 * bate nele ganha a caçada e a hitkill, e nao um golpe comum — e deixar um jogador virar alvo dos
 * dois faria os dois disputarem o mesmo corpo.
 */
public class DefendGoal extends Goal {
    /**
     * A partir de quantos blocos ele larga o alvo. Vale tambem para o que machucou o dono do outro
     * lado do mundo: sem isto ele sairia andando atras de algo que nunca viu.
     */
    private static final double GIVE_UP_DISTANCE = 24.0D;

    private final CompanionEntity companion;

    public DefendGoal(CompanionEntity companion) {
        this.companion = companion;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        LivingEntity threat = this.threat();
        if (threat == null) {
            return false;
        }

        this.companion.setTarget(threat);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.isValid(this.companion.getTarget());
    }

    @Override
    public void stop() {
        this.companion.setTarget(null);
    }

    /** O que machucou ele, ou entao o que machucou o dono. Nulo quando nao ha nada para revidar. */
    private LivingEntity threat() {
        // A caçada tem a frente: enquanto ela roda, o unico corpo que interessa e o do jogador que
        // bateu nele, e um mob no meio dela so tiraria o Jester do caminho.
        if (this.companion.getRetaliation().getTarget() != null) {
            return null;
        }

        LivingEntity own = this.companion.getLastHurtByMob();
        if (this.isValid(own)) {
            return own;
        }

        LivingEntity owner = this.companion.getOwner();
        if (owner == null) {
            return null;
        }

        LivingEntity theirs = owner.getLastHurtByMob();
        return this.isValid(theirs) ? theirs : null;
    }

    /** Se vale a pena bater nisso: vivo, no mesmo mundo, perto, e nao um jogador nem ele mesmo. */
    private boolean isValid(LivingEntity candidate) {
        if (candidate == null || candidate == this.companion || candidate instanceof Player) {
            return false;
        }
        if (!candidate.isAlive() || candidate.level() != this.companion.level()) {
            return false;
        }
        return this.companion.distanceToSqr(candidate) <= GIVE_UP_DISTANCE * GIVE_UP_DISTANCE;
    }
}
