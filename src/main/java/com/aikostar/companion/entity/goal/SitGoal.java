package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Mantem o Jester parado onde foi mandado sentar.
 *
 * <p>Ele nao faz nada: existe para <em>segurar as flags</em>. Enquanto roda, ele ocupa
 * {@link Flag#MOVE} e {@link Flag#JUMP}, e todo goal de prioridade mais baixa que precisa se mover
 * — seguir o dono, se aproximar feliz, pegar item do chao, investigar, vagar de tedio, passear —
 * simplesmente nao pode comecar. E o mesmo desenho do {@code SitWhenOrderedToGoal} do lobo, e e
 * preferivel a espalhar um {@code if (isSitting())} por seis goals que teriam de ser lembrados um a
 * um sempre que um setimo aparecesse.
 *
 * <p>Ocupa tambem {@link Flag#LOOK}, e essa e a parte que nao veio do lobo. Sem ela o Jester
 * sentado continuaria encarando quem passa — o {@code LookAtPlayerGoal}, o {@code StareBackGoal} e
 * o {@code RandomLookAroundGoal} estao todos abaixo daqui e todos giram a cabeca, que depois de um
 * certo angulo arrasta o corpo junto: o boneco sentado rodaria no lugar atras de cada aldeao que
 * andasse perto. Sentado ele olha para a frente e mais nada, e a cabeca fica sendo so os keyframes
 * do idle sentado — o lado do cliente disso esta no {@code CompanionModel.applyHeadTracking}.
 *
 * <p><b>O que continua passando por cima dele</b>, por estar em prioridade menor: boiar na agua
 * (senao ele afundaria sentado) e a caçada, que ja e a coisa que ignora tudo. O medo tambem, por
 * estar registrado antes dele no mesmo nivel — um Jester que ficasse sentado esperando um creeper
 * explodir seria obediencia demais.
 *
 * <p>Nao ha limite de tempo. A ordem sai por outra ordem — <i>"Come to me"</i> — ou por algo
 * acontecendo com ele: uma pancada ({@code CompanionEntity.hurt}) e um alvo para revidar
 * ({@link DefendGoal}) tiram ele do chao. O que nao existe e levantar sozinho: um Jester que se
 * cansasse depois de dez minutos desmentiria as falas da corrente de {@code sit_down}, que estao
 * escritas assumindo que ele fica.
 */
public class SitGoal extends Goal {
    private final CompanionEntity companion;

    public SitGoal(CompanionEntity companion) {
        this.companion = companion;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.companion.isSitting();
    }

    @Override
    public boolean canContinueToUse() {
        return this.companion.isSitting();
    }

    @Override
    public void start() {
        // O que ele estivesse indo fazer morre aqui. Sem isto ele terminaria o caminho que ja tinha
        // pedido antes de sentar, e sentaria a dez blocos de onde estava quando o dono pediu.
        this.companion.getNavigation().stop();
    }
}
