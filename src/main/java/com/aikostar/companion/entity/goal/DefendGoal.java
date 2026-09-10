package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * Escolhe em quem o Jester vai bater: quem machucou ele, quem machucou o dono, ou — nao havendo
 * nenhum dos dois — o monstro mais proximo do dono dentro do {@link #SCAN_RADIUS}.
 *
 * <p>A ordem importa e e essa: primeiro o troco, depois a defesa, e so entao a varredura. Quem ja
 * bateu tem preferencia sobre quem so esta por perto, senao um zumbi encostado no dono roubaria a
 * vez do esqueleto que acabou de acerta-lo.
 *
 * <p>Este goal so aponta o alvo; quem anda ate la e quem levanta o martelo e o
 * {@link HeavyAttackGoal}. A divisao e a mesma do vanilla, e a mesma que a caçada ja usa entre o
 * {@link com.aikostar.companion.entity.Retaliation} e o {@link HuntGoal}.
 *
 * <p>O modo defensivo e a porta das duas ultimas fontes, nao da primeira: o troco por uma pancada ja
 * levada sai com o modo desligado tambem.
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

    /**
     * Raio, em volta do <b>dono</b>, da varredura por monstro que ainda nao machucou ninguem.
     *
     * <p>Do dono e nao do Jester porque o modo defensivo e sobre onde o dono esta: e ele que precisa
     * do espaco limpo, e o Jester vai atras. Doze blocos e menos que o {@link #GIVE_UP_DISTANCE} de
     * proposito — o que ele escolhe ir buscar tem de caber com folga dentro do que ele aguenta
     * perseguir, senao ele largaria o alvo no meio do caminho e escolheria o mesmo de novo.
     */
    private static final double SCAN_RADIUS = 12.0D;

    /**
     * Ticks entre duas varreduras. Meio segundo, no mesmo espirito do intervalo que os goals de alvo
     * do vanilla usam: a busca e a unica parte cara daqui — uma consulta de caixa a cada tick, para
     * um alvo que nao vai aparecer em nove tiques entre dez — e um monstro nao atravessa doze blocos
     * nesse tempo. As outras duas fontes de alvo nao passam por isto: ler o {@code lastHurtByMob} e
     * de graca, e o troco tem de ser imediato.
     */
    private static final int SCAN_INTERVAL = 10;

    private final CompanionEntity companion;

    /** Ticks que faltam para a proxima varredura; 0 ou menos quando ja pode. */
    private int scanCooldown;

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

        this.standUp();
        this.companion.setTarget(threat);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.isValid(this.companion.getTarget())) {
            return false;
        }

        // Tambem aqui, e nao so no canUse: mandar sentar no meio da briga deixaria o Jester com o
        // alvo ainda apontado e o HeavyAttackGoal recusando por estar sentado — a cabeca virada para
        // o zumbi e nada acontecendo. Enquanto houver o que revidar ele fica de pe; o dono consegue
        // senta-lo assim que a ameaca sai de cena.
        this.standUp();
        return true;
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

        // O troco vale sempre, com o modo defensivo ligado ou nao. Revidar uma pancada ja levada nao
        // e perseguir monstro por conta propria: o mob veio ate ele e mordeu, e para responder a isso
        // ninguem precisa pedir. O vanilla apaga o lastHurtByMob sozinho cem tiques depois da ultima
        // pancada, entao o troco se fecha junto com a briga em vez de virar uma perseguicao.
        LivingEntity own = this.companion.getLastHurtByMob();
        if (this.isValid(own)) {
            return own;
        }

        // Daqui para baixo e iniciativa dele, e ai sim o modo defensivo e a porta: defender o dono e
        // varrer monstro que ainda nao machucou ninguem so acontecem quando o dono pede por "Save me".
        if (!this.companion.isDefending()) {
            return null;
        }

        LivingEntity owner = this.companion.getOwner();
        if (owner == null) {
            return null;
        }

        LivingEntity theirs = owner.getLastHurtByMob();
        if (this.isValid(theirs)) {
            return theirs;
        }

        // E, por ultimo, o que ainda nao machucou ninguem. Sem isto o modo defensivo so respondia a
        // pancada ja levada: o dono pedia "Save me" cercado de zumbis parados e o Jester ficava do
        // lado dele esperando o primeiro deles morder. Ligado o modo, ele vai atras.
        if (--this.scanCooldown > 0) {
            return null;
        }
        this.scanCooldown = this.adjustedTickDelay(SCAN_INTERVAL);
        return this.nearestMonsterTo(owner);
    }

    /**
     * O monstro vivo mais proximo do dono, dentro do {@link #SCAN_RADIUS}.
     *
     * <p>O mais proximo e nao o primeiro que a lista devolver: a ordem do {@code getEntitiesOfClass}
     * e a das secoes do chunk, entao sem ordenar ele largaria um zumbi encostado no dono para ir
     * buscar um esqueleto do outro lado do raio.
     *
     * <p>Mesmo {@code Enemy} que o ataque especial usa para escolher os condenados, de proposito: o
     * que o golpe de uma vez derruba e o que o modo defensivo vai perseguir sao a mesma definicao de
     * "monstro", e um aldeao ou uma vaca no meio nao viram alvo por estarem perto.
     */
    private LivingEntity nearestMonsterTo(LivingEntity owner) {
        AABB box = owner.getBoundingBox().inflate(SCAN_RADIUS);
        List<LivingEntity> found = this.companion.level().getEntitiesOfClass(
                LivingEntity.class, box, candidate -> candidate instanceof Enemy
                        && candidate.distanceToSqr(owner) <= SCAN_RADIUS * SCAN_RADIUS
                        && this.isValid(candidate));

        return found.stream()
                .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(owner)))
                .orElse(null);
    }

    /**
     * Tira do chao quem estava sentado, porque ha algo para revidar.
     *
     * <p>Sentado ele nao briga: o {@link SitGoal} segura o {@link Flag#MOVE} e o
     * {@link HeavyAttackGoal} recusa por conta propria. Apontar o alvo sem levantar daria o pior dos
     * dois — o Jester encarando o zumbi, sentado, indefinidamente. Levantar aqui e a mesma leitura
     * que o {@code hurt} da entidade ja faz quando a pancada e nele: a ordem era esperar, e quem
     * interrompeu a espera nao foi ele.
     *
     * <p>Com ele ja de pe nao faz nada — o {@code setSitting} ignora o valor que ja esta ligado.
     */
    private void standUp() {
        this.companion.setSitting(false);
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
