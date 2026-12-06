package com.aikostar.companion.qna;

import com.aikostar.companion.bond.BondTier;
import com.aikostar.companion.credentials.CredentialStore;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.personality.Personality;
import com.aikostar.companion.speech.RecentLines;
import com.aikostar.companion.speech.SpeechPools;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;

/**
 * One resolved answer: the exact line to say, and whether saying it pays bond.
 *
 * <p>{@link #resolve} is the rule of the whole Q&amp;A system in one place — which of the four
 * written blocks a question answers out of, and what happens when the player keeps asking.
 *
 * @param line       the line to speak, already chosen
 * @param givesBond  true only for the first answer of a chain of a question that pays at all —
 *                   see {@link QnaQuestion#givesBond()}, which leaves the three orders out
 * @param first      true when this is the tier answer (index 0) and not a rung of the chain — the
 *                   one ask an effect like {@link QnaEffect#PERFORM} answers to
 */
public record QnaResponse(String line, boolean givesBond, boolean first) {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Bond paid by the first answer of a chain. See {@code Bond} for why this number is not alone. */
    public static final int QUESTION_GAIN = 1;

    /**
     * The number of tier answers a question has, which is what {@link RecentLines} sizes its window
     * against. Four written lines give a window of one: the answer said last time is off the table,
     * and the other three are all in play.
     */
    private static final int TIER_LINES = 4;

    /**
     * What {@code question} answers right now, or {@code null} when there is nothing to say.
     *
     * <p>The rule, which the specification decides and which is easy to get subtly wrong:
     *
     * <ul>
     *   <li><b>Index 0 is drawn at random; from 1 on the order is fixed.</b> The common case is
     *       asking once, and drawing there preserves the four answers written per tier. The
     *       escalation is the opposite — an emotional progression that falls apart out of order,
     *       because <i>"You said that already."</i> has to come before <i>"Fine! I love you! Happy
     *       now?"</i></li>
     *   <li><b>The bond-high lines only enter at {@code HIGH} and {@code MAX}</b>, which
     *       {@link QnaEntry#chain(BondTier)} handles. Below that the chain ends earlier and falls
     *       through to the generic pool.</li>
     *   <li><b>The generic pool sticks on its last line</b>, it does not cycle and it does not wrap
     *       back to the start.</li>
     * </ul>
     *
     * <p>Advancing the chain is a side effect of asking, so calling this twice for one click would
     * skip a line. Nothing to say — an unknown question, a file that never loaded — is null and a
     * line in the log, never an exception: the caller is a packet handler taking an id from a
     * client.
     */
    public static QnaResponse resolve(CompanionEntity companion, ServerPlayer player, QnaQuestion question, int bond) {
        // The asker's own language: the answer goes into their chat alone, and an entry with no
        // file in that language answers in English rather than staying silent.
        String language = CredentialStore.get(player.getUUID()).language();
        Personality personality = companion.getPersonality();

        QnaEntry entry = QnaPools.entry(personality, language, question);
        if (entry == null) {
            LOGGER.warn("No Q&A entry loaded for '{}' - staying silent", question.getId());
            return null;
        }

        BondTier tier = BondTier.of(bond);
        // An order whose state no longer holds — he stood up, he wandered off — is a fresh order,
        // and must not be answered with "Still sitting." from where the last one left off.
        if (!QnaEffects.isInForce(companion, player, question.getEffect())) {
            QnaChains.restart(player, question);
        }
        int index = QnaChains.next(player, question, companion.level().getGameTime());

        if (index == 0) {
            List<String> answers = answersFor(companion, personality, language, entry, question, tier);
            if (answers.isEmpty()) {
                LOGGER.warn("Q&A entry '{}' has no lines in tier {} - staying silent", question.getId(), tier);
                return null;
            }
            return new QnaResponse(pick(companion, question, answers), question.givesBond(), true);
        }

        // index 1 is the first rung of the chain, hence the shift.
        int rung = index - 1;
        List<String> chain = entry.chain(tier);
        if (rung < chain.size()) {
            return new QnaResponse(chain.get(rung), false, false);
        }

        List<String> generic = QnaPools.generic(personality, language);
        if (generic.isEmpty()) {
            LOGGER.warn("Chain of '{}' ran out and no generic pool is loaded - staying silent", question.getId());
            return null;
        }
        // Stick on the last generic line rather than cycling: the escalation has an end, and going
        // back round to "You ask a lot of questions." would undo it.
        int step = Math.min(rung - chain.size(), generic.size() - 1);
        return new QnaResponse(generic.get(step), false, false);
    }

    /**
     * The lines the first answer is drawn from: the bond tier, except where the body has the say.
     *
     * <p><i>"Are you hungry?"</i> is the one question with a factual answer the Jester already
     * knows. The tier lines are written for a full Jester — bond decides how he says no — and while
     * he is actually hungry or starving the answer comes out of the same pool he complains from on
     * his own, so the reply never contradicts the hunger bar or the line he said a minute ago.
     */
    private static List<String> answersFor(CompanionEntity companion, Personality personality, String language,
                                           QnaEntry entry, QnaQuestion question, BondTier tier) {
        if (question == QnaQuestion.ARE_YOU_HUNGRY) {
            String pool = companion.getSatiety().stage().getPoolName();
            if (pool != null) {
                List<String> hungry = SpeechPools.lines(personality, language, pool);
                if (!hungry.isEmpty()) {
                    return hungry;
                }
            }
        }
        return entry.tier(tier);
    }

    /**
     * One of the four tier answers, avoiding the one said last time for this question.
     *
     * <p>Reuses the companion's own {@link RecentLines} under a key of its own, so a question's
     * history cannot collide with a speech pool's. With four lines the window is one — exactly the
     * "do not immediately repeat" the specification asks for, and no narrower a choice than that.
     */
    private static String pick(CompanionEntity companion, QnaQuestion question, List<String> answers) {
        String key = "qna/" + question.getId();
        RecentLines recent = companion.getRecentLines();

        List<String> candidates = new ArrayList<>(answers.size());
        for (String answer : answers) {
            if (!recent.isRecent(key, answer, TIER_LINES)) {
                candidates.add(answer);
            }
        }
        if (candidates.isEmpty()) {
            candidates = answers;
        }

        RandomSource random = companion.level().getRandom();
        String line = candidates.get(random.nextInt(candidates.size()));
        recent.record(key, line);
        return line;
    }
}
