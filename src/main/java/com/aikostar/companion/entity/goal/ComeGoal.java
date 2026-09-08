package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Anda ate o dono porque ele chamou, e nao porque a distancia ou o humor pediram.
 *
 * <p>E a unica das quatro respostas de comportamento que e uma <b>acao</b> e nao um estado: nada
 * disto vai para NBT, e recarregar o mundo no meio da caminhada simplesmente a cancela. Um chamado
 * que sobrevivesse ao save faria o Jester atravessar o mundo por um pedido de trinta minutos atras.
 *
 * <p>Herda o caminhar do {@link MoveToOwnerGoal}, que ja e o que o {@link FollowOwnerGoal} e o
 * {@link ApproachOwnerGoal} usam — o efeito {@code COME} nao precisava de um jeito novo de andar,
 * so de um motivo novo para comecar.
 */
public class ComeGoal extends MoveToOwnerGoal {
    /** De quao perto ele para. Mais perto do que o follow: foi chamado, nao esta so acompanhando. */
    private static final float STOP_DISTANCE = 2.0F;

    /**
     * Quanto tempo o chamado vale, em ticks.
     *
     * <p>Precisa de um fim: o dono pode chamar e sair andando, ou chamar de dentro de uma sala que
     * nao tem caminho ate ali, e sem prazo o Jester ficaria tentando para sempre e nunca voltaria a
     * vagar. Trinta segundos e mais do que suficiente para atravessar o alcance em que ele consegue
     * achar rota, e curto o bastante para o jogador nao notar que desistiu.
     */
    private static final int SUMMON_TICKS = 30 * 20;

    /**
     * Ticks restantes do chamado. Zero quando nao ha nenhum em curso.
     *
     * <p>Nao morre no {@link #stop()}: quem termina um chamado e a chegada (no {@link #tick()}), o
     * prazo acabando, ou o {@link #cancelSummon()} de uma ordem contraria. Zerar ao parar faria
     * qualquer interrupcao — o medo de um creeper, a caçada passando na frente, um tick sem rota —
     * cancelar o chamado de vez, quando o certo e ele retomar a caminhada assim que o goal de cima
     * soltar o movimento.
     */
    private int remaining;

    public ComeGoal(CompanionEntity companion, double speedModifier) {
        super(companion, speedModifier, STOP_DISTANCE);
    }

    /** Registra o chamado. Chamar de novo renova o prazo em vez de somar dois. */
    public void summon() {
        this.remaining = SUMMON_TICKS;
    }

    /**
     * Cancela o chamado em curso, se houver.
     *
     * <p>O prazo so corre dentro do {@link #tick()}, e o goal esta abaixo do sentar e do fugir na
     * prioridade: enquanto um deles segura o movimento, o chamado congela em vez de expirar. Sem
     * cancelar na hora em que a ordem e contrariada, um <i>"Come to me"</i> seguido de
     * <i>"Sit down"</i> ressuscitaria minutos depois, quando ele levantasse.
     */
    public void cancelSummon() {
        this.remaining = 0;
    }

    /** Se ha um chamado em curso. Para o comando de debug dizer o que aconteceu. */
    public boolean isSummoned() {
        return this.remaining > 0;
    }

    @Override
    public boolean canUse() {
        if (this.remaining <= 0) {
            return false;
        }

        LivingEntity candidate = this.availableOwner();
        if (candidate == null) {
            // Dono fora do mundo carregado: o chamado morre em vez de esperar por ele. Guardado, ele
            // dispararia no momento em que o dono voltasse, muito depois de ter sido pedido.
            this.remaining = 0;
            return false;
        }

        // Ja esta em cima do dono: o chamado foi atendido antes de comecar.
        if (!this.isFartherThan(candidate, STOP_DISTANCE)) {
            this.remaining = 0;
            return false;
        }

        this.owner = candidate;
        return true;
    }

    /**
     * Continua enquanto houver prazo e o dono ainda estiver longe — e <b>nao</b> enquanto houver
     * rota.
     *
     * <p>Exigir {@code !navigation.isDone()}, como faz o {@link MoveToOwnerGoal#isStillWalking()}
     * que o follow usa, mataria o chamado no primeiro tick em que o caminho falhasse: dono do outro
     * lado de uma porta, num barco, num andaime. Sao justamente os casos que o {@link #SUMMON_TICKS}
     * existe para cobrir. A classe base repathea a cada dez ticks, entao tolerar navegacao vazia e o
     * que faz ele insistir os trinta segundos em vez de desistir na hora.
     */
    @Override
    public boolean canContinueToUse() {
        return this.remaining > 0
                && this.owner != null
                && this.isFartherThan(this.owner, STOP_DISTANCE);
    }

    @Override
    public void tick() {
        super.tick();
        this.remaining--;

        // Chegou. Zerar aqui, e nao esperar o canContinueToUse, e o que faz o chamado terminar em
        // vez de sobrar prazo para ele disparar de novo assim que o dono der dois passos.
        if (this.owner != null && !this.isFartherThan(this.owner, STOP_DISTANCE)) {
            this.remaining = 0;
        }
    }
}
