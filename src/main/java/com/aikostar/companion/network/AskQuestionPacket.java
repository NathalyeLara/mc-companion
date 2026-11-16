package com.aikostar.companion.network;

import com.aikostar.companion.bond.Bond;
import com.aikostar.companion.bond.BondTier;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.qna.QnaEffects;
import com.aikostar.companion.qna.QnaQuestion;
import com.aikostar.companion.qna.QnaResponse;
import com.aikostar.companion.speech.LocalSpeech;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

/**
 * A question was clicked in the bond screen: the Jester answers, and the first answer of a chain
 * pays {@code +1} bond.
 *
 * <p><b>The packet carries the question id and nothing else</b> — not the line, not the chain
 * index. Who decides what comes out is the server, which is the only side holding the bond and the
 * chains. A client that sent the line would be picking the Jester's own answers.
 *
 * <p>Everything the screen checked before drawing is checked again here. The greying out of the
 * buttons when no Jester is near is a visual hint, not security: a modified client exists, and an
 * unknown id has to be dropped in silence rather than thrown on the server thread.
 */
public class AskQuestionPacket {
    /**
     * O maior alcance que alguma pergunta tem, que e ate onde vale procurar um Jester.
     *
     * <p>Quem diz se a pergunta que chegou alcanca de fato e o {@link QnaQuestion#getReach()}
     * dela, checado depois de achar o Jester — so <i>"Come to me"</i> passa dos dezesseis blocos.
     */
    private static final double SEARCH_RANGE = QnaQuestion.SHOUT_RANGE;

    private final String questionId;

    public AskQuestionPacket(QnaQuestion question) {
        this(question.getId());
    }

    private AskQuestionPacket(String questionId) {
        this.questionId = questionId;
    }

    public static void encode(AskQuestionPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.questionId);
    }

    public static AskQuestionPacket decode(FriendlyByteBuf buf) {
        return new AskQuestionPacket(buf.readUtf());
    }

    public static void handle(AskQuestionPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }

            QnaQuestion question = QnaQuestion.byId(packet.questionId);
            if (question == null) {
                return;
            }

            CompanionEntity companion = findCompanion(player);
            if (companion == null) {
                return;
            }

            // O alcance e da pergunta, nao da tela: conversa pede dezesseis blocos, e a chamada
            // vai ate um grito de distancia. A tela ja apaga as linhas fora do alcance delas;
            // isto aqui e a checagem que vale, porque a tela e do cliente.
            if (!question.isInReachAt(player.distanceTo(companion))) {
                return;
            }

            int bond = Bond.get(player);

            // As tres ordens so valem do MID para cima. A tela ja desenha essas linhas apagadas e
            // nao deixa clicar; isto aqui e a checagem que vale, porque a tela e do cliente.
            if (!question.isUnlockedAt(BondTier.of(bond))) {
                return;
            }

            QnaResponse response = QnaResponse.resolve(companion, player, question, bond);
            if (response == null) {
                return;
            }

            // The line first, the bond after. If anything goes wrong adding it up, the player at
            // least heard the answer.
            LocalSpeech.say(companion, response.line(), player);

            if (response.givesBond()) {
                // Bond.add is what sends the sync packet back; nothing to do here for the screen.
                Bond.add(player, QnaResponse.QUESTION_GAIN);
            }

            // Depois da fala, e nao no lugar dela: mesmo ponto de engate do comando de debug. Sem
            // isto o botao da tela — que e o caminho real do jogador — responde e nao faz nada.
            QnaEffects.apply(companion, player, question.getEffect(), response, BondTier.of(bond));
        });
        ctx.setPacketHandled(true);
    }

    /**
     * The companion that answers: the player's own if one is in range, otherwise the closest one.
     *
     * <p>Same ordering as {@code /companion qna} and the rest of the commands, and the same range
     * the screen searches in, so the button and the packet cannot disagree about who is listening.
     * Se esse Jester esta perto o bastante para a pergunta que chegou, quem decide e o chamador.
     */
    private static CompanionEntity findCompanion(ServerPlayer player) {
        List<CompanionEntity> nearby = player.level().getEntitiesOfClass(
                CompanionEntity.class, player.getBoundingBox().inflate(SEARCH_RANGE));

        return nearby.stream()
                .min(Comparator
                        .comparing((CompanionEntity c) -> !player.getUUID().equals(c.getOwnerUUID()))
                        .thenComparingDouble(player::distanceToSqr))
                .orElse(null);
    }
}
