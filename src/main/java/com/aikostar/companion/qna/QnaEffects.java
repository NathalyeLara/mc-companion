package com.aikostar.companion.qna;

import com.aikostar.companion.bond.BondTier;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.server.level.ServerPlayer;

/**
 * O que cada {@link QnaEffect} faz com o Jester.
 *
 * <p>Uma classe so, e nao um {@code switch} dentro de quem responde a pergunta, porque quem pergunta
 * sao dois: o pacote da tela de bond, que e o caminho do jogador, e o comando de debug. Os dois
 * mandam o mesmo efeito para {@link #apply}, e a diferenca entre os dois caminhos fica sendo so quem
 * digitou.
 *
 * <p>O efeito sai <b>junto com a fala e nao no lugar dela</b>. Perguntar <i>"Sit down"</i> pela
 * quinta vez ainda anda a corrente e ainda responde <i>"Still sitting."</i>; o que muda e que a
 * ordem ja estava dada e aplicar de novo nao faz nada. Estados sao idempotentes de proposito.
 *
 * <p>Servidor apenas.
 */
public final class QnaEffects {
    private QnaEffects() {
    }

    /**
     * Aplica o efeito de uma pergunta ao companion, se ela tiver algum.
     *
     * <p>Catorze das dezenove perguntas sao {@link QnaEffect#NONE} e caem fora aqui mesmo — o caso
     * comum e nao fazer nada, e vale ele ser a primeira linha.
     *
     * <p>O {@code player} e quem perguntou, e nao o dono: e em volta dele que o
     * {@link QnaEffect#DEFEND_MODE} procura os monstros do golpe especial.
     *
     * @param response a resposta que acabou de sair; o {@link QnaEffect#PERFORM} so age na primeira
     *                 da corrente
     * @param tier     o tier de bond de quem perguntou
     * @return true quando alguma coisa de fato mudou no Jester
     */
    public static boolean apply(CompanionEntity companion, ServerPlayer player, QnaEffect effect,
                                QnaResponse response, BondTier tier) {
        switch (effect) {
            case PERFORM -> {
                // As falas do low sao recusas ("Nao.", "Me convenca."), e a corrente e ele negando
                // bis: nos dois casos dancar desmentiria o que ele acabou de dizer. Levanta antes,
                // porque o numero e de pe — pedir um numero e pedir que ele saia do lugar.
                if (!response.first() || tier == BondTier.LOW || companion.isPerformingAction()) {
                    return false;
                }
                companion.setSitting(false);
                companion.playPerformance();
                return true;
            }
            case COME -> {
                companion.summonToOwner();
                return true;
            }
            case SIT -> {
                // Nao e um toggle. "Sit down" com ele ja sentado e insistencia, e a corrente escrita
                // responde a isso; levantar aqui faria o botao de sentar levantar o Jester.
                if (companion.isSitting()) {
                    return false;
                }
                companion.setSitting(true);
                return true;
            }
            case DEFEND_MODE -> {
                // Duas coisas de uma vez, e as duas a cada pedido. O modo defensivo e o estado que
                // dura e so muda na primeira vez; o golpe especial e o agora, e sai de novo toda vez
                // que o dono insiste — descansado, de pe e com monstro por perto. E o unico efeito
                // que faz alguma coisa com o botao apertado pela segunda vez, e de proposito: quem
                // repete "Save me" no meio de uma briga esta pedindo o golpe, nao o estado.
                boolean entered = !companion.isDefending();
                if (entered) {
                    companion.setDefending(true);
                }

                // Recusa em silencio: a fala do QnA ja saiu e o modo defensivo ja esta ligado, entao
                // um pedido que nao vira golpe ainda deixa o Jester brigando do jeito comum.
                boolean struck = companion.getHelpStrike().request(player);
                return entered || struck;
            }
            case CALM -> {
                if (!companion.isDefending()) {
                    return false;
                }
                companion.setDefending(false);
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    /** Ate onde "vem ca" conta como ja cumprido: perto o bastante para "Eu ja estou aqui." ser verdade. */
    private static final double ARRIVED_DISTANCE = 4.0D;

    /**
     * Se a ordem de {@code effect} ja esta valendo — o Jester sentado para o "senta", parado ao lado
     * de quem chamou para o "vem ca".
     *
     * <p>A corrente dessas duas descreve um estado (<i>"Ainda sentado."</i>, <i>"Eu ja estou
     * aqui."</i>), e o clique conta mesmo quando o estado mudou no meio: sentar, ser chamado e mandar
     * sentar de novo andaria a corrente e responderia <i>"Eu nao me mexi."</i>. Quando a ordem nao
     * esta valendo, quem responde reinicia a corrente e a pergunta volta a ser uma ordem nova.
     *
     * <p>Verdadeiro para todo o resto: so essas duas tem corrente que afirma um estado.
     */
    public static boolean isInForce(CompanionEntity companion, ServerPlayer player, QnaEffect effect) {
        return switch (effect) {
            case SIT -> companion.isSitting();
            case COME -> !companion.isSitting() && companion.distanceTo(player) <= ARRIVED_DISTANCE;
            default -> true;
        };
    }
}
