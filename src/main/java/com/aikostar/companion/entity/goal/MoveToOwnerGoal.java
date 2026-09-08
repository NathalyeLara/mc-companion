package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.entity.OwnerTeleport;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Shared plumbing for the goals that walk the companion over to its owner. Subclasses decide
 * <em>when</em> to walk — because the owner drifted out of range, because the companion is in
 * too good a mood to stay away — and inherit the walking itself.
 */
public abstract class MoveToOwnerGoal extends Goal {
    /** Ticks between two path recalculations, so a moving owner stays reachable. */
    private static final int REPATH_INTERVAL = 10;

    /**
     * A partir de quantos blocos o teleporte entra em cena.
     *
     * <p>Bem mais longe do que os 12 do lobo vanilla, e de proposito: o lobo teleporta como forma de
     * acompanhar, e o Jester anda. Andar e o comportamento; o teleporte e o que existe para o dono
     * nao conseguir perde-lo. Vinte e quatro blocos e o dobro do follow padrao e ja esta fora do
     * alcance em que a navegacao acha rota confiavel, entao dentro de uma sala aberta ele nunca
     * chega perto de disparar.
     */
    private static final float TELEPORT_DISTANCE = 24.0F;

    /**
     * Quanto ele espera entre duas tentativas de teleporte.
     *
     * <p>Uma tentativa pode falhar sem que nada esteja errado — dono voando alto, dentro de um
     * barco no meio do oceano, num lugar sem um so bloco onde o Jester caiba. Sem esta pausa a busca
     * inteira (dez sorteios mais a descida) rodaria a cada tick enquanto durasse a situacao.
     */
    private static final int TELEPORT_COOLDOWN = 40;

    protected final CompanionEntity companion;
    private final double speedModifier;
    private final float stopDistance;

    /** The owner being walked to. Set by {@link #canUse()}, cleared by {@link #stop()}. */
    protected LivingEntity owner;
    private int repathCooldown;

    /**
     * Ticks que faltam para poder tentar teleportar de novo.
     *
     * <p>Campo da instancia do goal e nao da entidade porque cada goal tem a sua propria razao para
     * querer o dono; o que importa e nao repetir a busca a cada tick, e para isso um contador por
     * goal basta.
     */
    private int teleportCooldown;

    protected MoveToOwnerGoal(CompanionEntity companion, double speedModifier, float stopDistance) {
        this.companion = companion;
        this.speedModifier = speedModifier;
        this.stopDistance = stopDistance;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /**
     * The owner if one is present and worth walking to, or null.
     *
     * <p>Um Jester se recompondo nao tem dono para estes efeitos: enquanto
     * {@link CompanionEntity#isRecovering()} estiver ligado nenhum dos tres goals levanta, o que e
     * o jeito de suspender o seguir e o teleporte de uma vez so, num lugar so.
     */
    protected LivingEntity availableOwner() {
        if (this.companion.isRecovering()) {
            return null;
        }
        LivingEntity candidate = this.companion.getOwner();
        return candidate == null || candidate.isSpectator() ? null : candidate;
    }

    protected boolean isFartherThan(LivingEntity target, float distance) {
        return this.companion.distanceToSqr(target) > distance * distance;
    }

    /** True while the companion is still on its way and has not closed the gap yet. */
    protected boolean isStillWalking() {
        return this.owner != null
                && !this.companion.getNavigation().isDone()
                && this.isFartherThan(this.owner, this.stopDistance);
    }

    @Override
    public void start() {
        this.repathCooldown = 0;
    }

    /**
     * Se ele pode ser arrancado de onde esta agora.
     *
     * <p>Sentar e uma ordem: o dono que mandou sentar e foi embora espera encontrar o Jester onde o
     * deixou, e teleportar seria desobedecer sozinho. Na pratica o {@code SitGoal} esta acima destes
     * goals e ja segura o movimento, entao este teste e o que garante que continue assim se a ordem
     * das prioridades mudar.
     *
     * <p>No meio de uma acao tambem nao: uma animacao tem o passo travado e as rotacoes presas, e
     * corta-la pelo meio para reaparecer noutro lugar e exatamente o tipo de teleporte que se ve.
     * Montado, idem — quem manda no corpo e o veiculo.
     */
    private boolean mayTeleport() {
        return this.teleportCooldown <= 0
                && !this.companion.isSitting()
                && !this.companion.isRecovering()
                && !this.companion.isPerformingAction()
                && !this.companion.isPassenger()
                && !this.companion.isVehicle();
    }

    @Override
    public void stop() {
        this.owner = null;
        this.companion.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.companion.getLookControl().setLookAt(this.owner, 10.0F, this.companion.getMaxHeadXRot());
        if (this.teleportCooldown > 0) {
            --this.teleportCooldown;
        }
        if (--this.repathCooldown > 0) {
            return;
        }
        this.repathCooldown = this.adjustedTickDelay(REPATH_INTERVAL);

        // A resposta do moveTo e o teste de "da para andar ate la": ele devolve falso quando nao
        // conseguiu montar rota nenhuma — dono longe demais para o pathfinder, do outro lado de um
        // portal de agua, no ar, atras de um vao que o Jester nao atravessa. So ai o teleporte
        // entra, e por isso ele nunca aparece numa sala aberta: ali a rota existe e ele anda.
        if (this.companion.getNavigation().moveTo(this.owner, this.speedModifier)) {
            return;
        }
        if (!this.isFartherThan(this.owner, TELEPORT_DISTANCE) || !this.mayTeleport()) {
            return;
        }

        // Cooldown na tentativa e nao no sucesso: e a busca que custa, e e a falha que se repetiria.
        this.teleportCooldown = TELEPORT_COOLDOWN;
        if (OwnerTeleport.beside(this.companion, this.owner)) {
            this.companion.getNavigation().moveTo(this.owner, this.speedModifier);
        }
    }
}
