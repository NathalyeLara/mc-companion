package com.aikostar.companion.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * O pedido de ajuda: o Jester levanta o martelo no vazio e os monstros em volta do dono caem.
 *
 * <p>Nao ha perseguicao, nao ha alvo e nao ha alcance de braco. O golpe e o mesmo hit kill do
 * {@link Retaliation} — a mesma animacao, o mesmo tipo de dano — mas quem morre nao e quem ele
 * alcancou: e quem estava perto do dono na hora em que ele pediu. O martelo aqui e um gesto, e o
 * estouro de confete sai de cada monstro, nao dele.
 *
 * <p>Nunca comeca sozinho. So o {@link #request} liga isto, e ele so e chamado a pedido do jogador —
 * o Jester nao ajuda por conta propria, mesmo com um creeper encostado no dono.
 *
 * <p>Sao dois estados: <b>parado</b>, e <b>golpeando</b>, com a lista de condenados ja escolhida e o
 * dano com hora marcada. A lista e fechada no momento do pedido e nao muda depois: um monstro que
 * chegue durante a animacao nao entra, e um que morra antes do martelo descer so sai dela.
 *
 * <p>Nada aqui persiste, como no troco. Sair do mundo e voltar zera o descanso.
 *
 * <p>Server thread apenas.
 */
public class HelpStrike {
    /** Por que um pedido de ajuda nao virou golpe — ou que virou. Vira mensagem na tela do jogador. */
    public enum Result {
        /** O martelo subiu. */
        STRUCK,
        /** Ainda descansando do golpe anterior. */
        ON_COOLDOWN,
        /** Ha uma animacao rodando: outro pedido, um swing ou o troco no proprio jogador. */
        BUSY,
        /** O Jester esta longe demais para ouvir o pedido. */
        TOO_FAR,
        /** Nao ha monstro nenhum perto do jogador. */
        NO_TARGETS
    }

    /**
     * Descanso entre dois pedidos, contado do pedido e nao do fim da animacao.
     *
     * <p>Seis segundos, e do pedido de proposito: e o numero que o jogador consegue contar. A
     * animacao come pouco menos da metade dele, entao o descanso que se ve na tela e o tempo que
     * sobra depois que o Jester volta a andar.
     */
    private static final int COOLDOWN_TICKS = 120;

    /** Raio, em blocos, em volta do <b>jogador</b> — nao do Jester — de onde saem os condenados. */
    private static final double SWEEP_RADIUS = 8.0D;

    /**
     * Quantos morrem por pedido. Tres, e os tres mais proximos do dono: o pedido e para tirar quem
     * esta em cima dele, e nao para limpar a caverna.
     */
    private static final int MAX_VICTIMS = 3;

    /** De quao longe o Jester ainda ouve o pedido. O mesmo raio que o dialogo e os comandos usam. */
    private static final double HEARING_RANGE = 16.0D;

    /** Papelzinhos do estouro em cada monstro, divididos entre as cores. */
    private static final int CONFETTI_BURST = 90;

    /**
     * Quantos ticks antes da morte o confete estoura, igual ao troco: o estouro anuncia o golpe, nao
     * acompanha o corpo caindo.
     */
    private static final int CONFETTI_LEAD_TICKS = 3;

    private final CompanionEntity companion;

    /** Ticks que faltam para poder pedir de novo. */
    private int cooldown;

    /** Ticks que faltam para a morte sair; 0 quando nao ha golpe em curso. */
    private int hitCountdown;

    /** Os condenados deste golpe, escolhidos no pedido. Vazia fora de um golpe. */
    private final List<LivingEntity> victims = new ArrayList<>();

    public HelpStrike(CompanionEntity companion) {
        this.companion = companion;
    }

    /**
     * O jogador pediu ajuda. Escolhe os condenados, toca a animacao e marca a hora da morte.
     *
     * <p>Devolve o motivo de nao ter dado certo em vez de um booleano: cada recusa tem uma frase
     * propria na tela, e "nao aconteceu nada" e a pior resposta possivel para um botao apertado no
     * meio de uma briga.
     */
    public Result request(Player player) {
        if (this.cooldown > 0) {
            return Result.ON_COOLDOWN;
        }
        if (this.hitCountdown > 0 || this.companion.isPerformingAction()) {
            return Result.BUSY;
        }
        if (player.level() != this.companion.level()
                || this.companion.distanceToSqr(player) > HEARING_RANGE * HEARING_RANGE) {
            return Result.TOO_FAR;
        }

        List<LivingEntity> found = this.monstersAround(player);
        if (found.isEmpty()) {
            return Result.NO_TARGETS;
        }

        this.victims.clear();
        this.victims.addAll(found);
        this.hitCountdown = CompanionEntity.hitKillHitTicks();
        this.cooldown = COOLDOWN_TICKS;
        // Virar antes da animacao, como no troco: o playHitKill guarda o yaw do momento e prende as
        // tres rotacoes nele ate o fim. O golpe sai no vazio, mas olhando para o primeiro da fila.
        this.faceTowards(this.victims.get(0));
        this.companion.playHitKill();
        return Result.STRUCK;
    }

    /** Corre o descanso e a contagem do golpe, e resolve as mortes quando ela zera. */
    public void tick() {
        if (this.cooldown > 0) {
            this.cooldown--;
        }

        if (this.hitCountdown <= 0) {
            return;
        }

        this.hitCountdown--;

        if (this.hitCountdown == CONFETTI_LEAD_TICKS) {
            this.spillConfetti();
        }

        if (this.hitCountdown <= 0) {
            this.strike();
        }
    }

    /** Ticks que faltam para poder pedir de novo; 0 quando ja pode. Vira o numero da mensagem. */
    public int remainingCooldown() {
        return this.cooldown;
    }

    /**
     * Os ate {@link #MAX_VICTIMS} monstros mais proximos do jogador, dentro do {@link #SWEEP_RADIUS}.
     *
     * <p>Medido do jogador porque e o jogador que esta sendo atacado. O Jester pode estar dez blocos
     * atras — o golpe dele nao e um alcance, e uma resposta ao pedido.
     */
    private List<LivingEntity> monstersAround(Player player) {
        AABB box = player.getBoundingBox().inflate(SWEEP_RADIUS);
        List<LivingEntity> found = new ArrayList<>(this.companion.level().getEntitiesOfClass(
                LivingEntity.class, box, candidate -> candidate instanceof Enemy
                        && candidate.isAlive()
                        && candidate != this.companion
                        && candidate.distanceToSqr(player) <= SWEEP_RADIUS * SWEEP_RADIUS));

        found.sort(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(player)));
        return found.size() <= MAX_VICTIMS ? found : found.subList(0, MAX_VICTIMS);
    }

    /**
     * O estouro em cima de cada condenado que ainda esta de pe.
     *
     * <p>Nos monstros e nao no Jester: o que se ve e o papel picado saindo de dentro deles, que e o
     * unico jeito de ligar o gesto no vazio as mortes do outro lado do terreno.
     */
    private void spillConfetti() {
        if (!(this.companion.level() instanceof ServerLevel level)) {
            return;
        }

        for (LivingEntity victim : this.victims) {
            if (victim.isAlive()) {
                Confetti.spill(level, victim, CONFETTI_BURST, 1.0D, 0.5D);
            }
        }
    }

    /** Mata quem sobrou da lista e a esvazia. Quem morreu no caminho apenas nao recebe nada. */
    private void strike() {
        for (LivingEntity victim : this.victims) {
            if (victim.isAlive() && victim.level() == this.companion.level()) {
                victim.hurt(HitKill.source(this.companion), HitKill.LETHAL_DAMAGE);
            }
        }
        this.victims.clear();
    }

    /** Vira o Jester para alguem, antes de a animacao comecar — virar depois nao teria efeito. */
    private void faceTowards(LivingEntity target) {
        double dx = target.getX() - this.companion.getX();
        double dz = target.getZ() - this.companion.getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;

        this.companion.setYRot(yaw);
        this.companion.setYBodyRot(yaw);
        this.companion.setYHeadRot(yaw);
    }
}
