package com.aikostar.companion.qna;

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
     * <p>Quinze das dezenove perguntas sao {@link QnaEffect#NONE} e caem fora aqui mesmo — o caso
     * comum e nao fazer nada, e vale ele ser a primeira linha.
     *
     * <p>O {@code player} e quem perguntou, e nao o dono: e em volta dele que o
     * {@link QnaEffect#DEFEND_MODE} procura os monstros do golpe especial.
     *
     * @return true quando alguma coisa de fato mudou no Jester
     */
    public static boolean apply(CompanionEntity companion, ServerPlayer player, QnaEffect effect) {
        switch (effect) {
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
}
