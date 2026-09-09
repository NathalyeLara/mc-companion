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

    /**
     * A partir de quantos blocos o teleporte deixa de esperar pela navegacao.
     *
     * <p>Passando disto o dono ja esta fora do alcance em que uma rota vale alguma coisa — o
     * pathfinder so enxerga ate o {@code FOLLOW_RANGE} do Jester, e o que ele acha perto do limite e
     * rota parcial que morre no primeiro paredao. Aqui o teleporte entra mesmo com rota montada.
     */
    private static final float LOST_DISTANCE = 40.0F;

    /**
     * Quanto tempo longe sem chegar mais perto antes de considerar que andar nao vai resolver.
     *
     * <p>E o caso da caverna e o da montanha, e o motivo de o teleporte antigo nunca disparar neles:
     * a navegacao acha rota — ela so nao chega no dono. Sobe meio morro e para na parede, ou vai ate
     * o fim do tunel que nao liga com a caverna de baixo. Como {@code moveTo} devolveu verdadeiro, o
     * teste de "nao consegui montar rota" nunca reprova e o Jester passa a vida repetindo o mesmo
     * trecho. Cinco segundos sem nenhuma aproximacao nova e tempo de sobra para uma rota boa mostrar
     * servico, e curto o bastante para o dono nao dar pela falta.
     */
    private static final int STALL_TICKS = 100;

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

    /**
     * A menor distancia (ao quadrado) que ele alcancou desde que ficou longe, e ha quantos ticks ela
     * nao melhora.
     *
     * <p>Nao e zerado no {@link #start()} de proposito: o goal para e recomeca toda vez que a
     * navegacao termina uma rota — varias vezes por segundo justamente quando ele esta preso — e
     * zerar ali apagaria a unica evidencia de que ele nao esta progredindo.
     */
    private double closestApproachSqr = Double.MAX_VALUE;
    private int stallTicks;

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
        this.trackProgress();
        if (--this.repathCooldown > 0) {
            return;
        }
        this.repathCooldown = this.adjustedTickDelay(REPATH_INTERVAL);

        // A resposta do moveTo e o teste de "da para andar ate la": ele devolve falso quando nao
        // conseguiu montar rota nenhuma — dono longe demais para o pathfinder, do outro lado de um
        // portal de agua, no ar, atras de um vao que o Jester nao atravessa. So ai o teleporte
        // entra, e por isso ele nunca aparece numa sala aberta: ali a rota existe e ele anda.
        boolean pathed = this.companion.getNavigation().moveTo(this.owner, this.speedModifier);
        if (!this.isLost(pathed) || !this.mayTeleport()) {
            return;
        }

        // Cooldown na tentativa e nao no sucesso: e a busca que custa, e e a falha que se repetiria.
        this.teleportCooldown = TELEPORT_COOLDOWN;
        this.forgetProgress();
        if (OwnerTeleport.beside(this.companion, this.owner)) {
            this.companion.getNavigation().moveTo(this.owner, this.speedModifier);
        }
    }

    /**
     * Se andar ainda e um plano.
     *
     * @param pathed o que a navegacao respondeu nesta repathada; falso quer dizer que nao existe
     *               rota nenhuma ate o dono.
     */
    private boolean isLost(boolean pathed) {
        if (!this.isFartherThan(this.owner, TELEPORT_DISTANCE)) {
            return false;
        }
        return !pathed
                || this.stallTicks >= STALL_TICKS
                || this.isFartherThan(this.owner, LOST_DISTANCE);
    }

    /**
     * Conta ha quanto tempo ele esta longe sem encostar mais perto do que ja esteve.
     *
     * <p>So corre enquanto ele esta alem da distancia de teleporte: perto do dono, parar de se
     * aproximar e o que se espera dele, e nao sintoma de estar preso.
     */
    private void trackProgress() {
        if (!this.isFartherThan(this.owner, TELEPORT_DISTANCE)) {
            this.forgetProgress();
            return;
        }
        double distanceSqr = this.companion.distanceToSqr(this.owner);
        if (distanceSqr < this.closestApproachSqr) {
            this.closestApproachSqr = distanceSqr;
            this.stallTicks = 0;
        } else {
            ++this.stallTicks;
        }
    }

    /** Recomeca a contagem: ou ele voltou para perto, ou acabou de tentar o teleporte. */
    private void forgetProgress() {
        this.closestApproachSqr = Double.MAX_VALUE;
        this.stallTicks = 0;
    }
}
