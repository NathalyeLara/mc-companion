package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Mantem o Jester parado onde renasceu enquanto ele esta se recompondo.
 *
 * <p>Mesmo desenho do {@link SitGoal}, e pelo mesmo motivo: nao faz nada, existe para segurar
 * {@link Flag#MOVE} e {@link Flag#JUMP} e assim tirar do ar todo goal de prioridade menor que
 * precisa andar. O {@code MoveToOwnerGoal} ja se recusa a levantar sozinho com a flag ligada, mas
 * ele nao e o unico que anda — sem isto, o tedio ou a curiosidade tirariam o Jester do spawnpoint
 * no meio do minuto, e quem fosse ate la conferir nao acharia ninguem.
 *
 * <p><b>Nao ocupa {@link Flag#LOOK}</b>, ao contrario do sentar: ele esta se recompondo, nao
 * obedecendo. Olhar em volta e o que mostra que ele voltou vivo.
 *
 * <p>Continua passando por cima daqui, por estar em prioridade menor: boiar na agua, a caçada e o
 * medo. E ele continua podendo apanhar e morrer de novo — morrer durante a recomposicao so recomeca
 * o ciclo.
 */
public class RecoverGoal extends Goal {
    private final CompanionEntity companion;

    public RecoverGoal(CompanionEntity companion) {
        this.companion = companion;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return this.companion.isRecovering();
    }

    @Override
    public boolean canContinueToUse() {
        return this.companion.isRecovering();
    }

    @Override
    public void start() {
        this.companion.getNavigation().stop();
    }
}
