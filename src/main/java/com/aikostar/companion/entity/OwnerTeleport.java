package com.aikostar.companion.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.util.RandomSource;

/**
 * Poe o Jester ao lado do dono quando andar ate ele deixou de ser possivel.
 *
 * <p>Existe como utilitario estatico, e nao dentro de um goal, porque os dois caminhos que precisam
 * disto sao muito diferentes: os goals de andar ate o dono ({@code MoveToOwnerGoal}) chamam isto
 * quando a navegacao nao acha rota, e o {@link DimensionRecall} chama depois de arrastar o Jester
 * para o {@code Level} do dono — onde goal nenhum tinha como rodar.
 *
 * <p>A busca e a mesma do lobo vanilla ({@code net.minecraft.world.entity.ai.goal.FollowOwnerGoal}):
 * tenta posicoes sorteadas num cubo apertado em volta do dono e exige que cada uma seja
 * {@link BlockPathTypes#WALKABLE} — o que ja descarta lava, fogo, cactos e o ar sem chao embaixo — e
 * que o corpo do Jester caiba ali sem colidir, que e o teste de sufocamento.
 */
public final class OwnerTeleport {
    /** Quantos sorteios antes de desistir do cubo em volta do dono. Igual ao vanilla. */
    private static final int ATTEMPTS = 10;

    /** Raio horizontal do sorteio, em blocos. Igual ao vanilla. */
    private static final int SPREAD = 3;

    /**
     * Quanto o sorteio pode subir ou descer. Um bloco, como no vanilla: o cubo e apertado de
     * proposito, porque "perto do dono" e o ponto — nao achar qualquer chao no chunk.
     */
    private static final int VERTICAL_SPREAD = 1;

    /**
     * Quantos blocos abaixo do dono a busca por chao desce quando o cubo nao serviu.
     *
     * <p>E o que cobre o dono no ar: de elytra, num andaime, no topo de uma torre, nenhuma das dez
     * posicoes sorteadas e chao, e sem isto o Jester ficaria para tras justamente nos casos em que
     * andar era mais impossivel. Descer ate 16 o poe no chao debaixo do voo em vez de faze-lo
     * aparecer no ar e cair. Passando disso ele acaba longe demais para ser "ao lado do dono", e a
     * espera vale mais: o dono desce em algum momento.
     */
    private static final int GROUND_SEARCH_DEPTH = 16;

    /**
     * Distancia minima do dono para uma posicao sorteada valer.
     *
     * <p>Vanilla. Aparecer em cima do jogador empurra os dois e assusta; o fallback abaixo abre mao
     * disto de proposito, porque ali a alternativa e nao ir.
     */
    private static final double MIN_DISTANCE = 2.0D;

    private OwnerTeleport() {
    }

    /**
     * Tenta por o companion ao lado de {@code owner}, no mesmo {@code Level}.
     *
     * @return se ele chegou a ser movido. Falso quer dizer que nao existe posicao boa agora — quem
     *         chamou deve esperar em vez de tentar de novo no tick seguinte.
     */
    public static boolean beside(CompanionEntity companion, Entity owner) {
        if (companion.level() != owner.level()) {
            return false;
        }

        BlockPos around = owner.blockPosition();
        RandomSource random = companion.getRandom();
        for (int i = 0; i < ATTEMPTS; i++) {
            int x = around.getX() + random.nextInt(SPREAD * 2 + 1) - SPREAD;
            int y = around.getY() + random.nextInt(VERTICAL_SPREAD * 2 + 1) - VERTICAL_SPREAD;
            int z = around.getZ() + random.nextInt(SPREAD * 2 + 1) - SPREAD;
            if (tryPlace(companion, owner, new BlockPos(x, y, z), true)) {
                return true;
            }
        }

        // Nada em volta serviu. Desce em linha reta a partir do dono procurando o primeiro chao —
        // com o dono no ar isto e a unica coisa que funciona, e com o dono num buraco de um bloco de
        // largura tambem. Sem a distancia minima: aqui a escolha e entre encostar nele e nao ir.
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int drop = 0; drop <= GROUND_SEARCH_DEPTH; drop++) {
            cursor.set(around.getX(), around.getY() - drop, around.getZ());
            if (tryPlace(companion, owner, cursor.immutable(), false)) {
                return true;
            }
        }

        return false;
    }

    /** Move o companion para {@code pos} se ele couber ali de pe. */
    private static boolean tryPlace(CompanionEntity companion, Entity owner, BlockPos pos, boolean keepDistance) {
        if (keepDistance
                && Math.abs(pos.getX() - owner.getX()) < MIN_DISTANCE
                && Math.abs(pos.getZ() - owner.getZ()) < MIN_DISTANCE) {
            return false;
        }
        if (!isSafe(companion, pos)) {
            return false;
        }

        companion.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                companion.getYRot(), companion.getXRot());
        companion.getNavigation().stop();
        return true;
    }

    /** Chao solido, corpo cabendo, e nada que machuque. */
    private static boolean isSafe(CompanionEntity companion, BlockPos pos) {
        Level level = companion.level();
        if (WalkNodeEvaluator.getBlockPathTypeStatic(level, pos.mutable()) != BlockPathTypes.WALKABLE) {
            return false;
        }
        // Folha conta como WALKABLE mas nao segura ninguem de pe: cair de dentro de uma arvore logo
        // depois de teleportar apagaria o teleporte.
        if (level.getBlockState(pos.below()).getBlock() instanceof LeavesBlock) {
            return false;
        }
        return level.noCollision(companion, companion.getBoundingBox().move(pos.subtract(companion.blockPosition())));
    }
}
