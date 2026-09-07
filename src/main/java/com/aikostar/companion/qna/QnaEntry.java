package com.aikostar.companion.qna;

import com.aikostar.companion.bond.BondTier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * One loaded file of {@code data/companion/qna/}: everything one question can say.
 *
 * <p>One file per question rather than one per tier — nineteen files instead of seventy-six —
 * because the schema keeps together everything that changes together: retuning how the Jester
 * answers <i>"I love you"</i> means reading its four tiers and its chain side by side.
 *
 * @param tiers        the four written answers of each tier. Empty for {@code _generic}, which has
 *                     no tiers at all
 * @param chain        the repetition chain, in order. Empty when the question has none written,
 *                     in which case the generic pool takes over from index 1
 * @param chainHighBond lines appended to the end of {@code chain} only in {@link BondTier#HIGH}
 *                     and {@link BondTier#MAX}
 */
public record QnaEntry(Map<BondTier, List<String>> tiers, List<String> chain, List<String> chainHighBond) {
    /** The four answers written for {@code tier}, or nothing when the file carries none. */
    public List<String> tier(BondTier tier) {
        return this.tiers.getOrDefault(tier, List.of());
    }

    /**
     * The chain as it stands at {@code tier}: the written chain, plus the bond-high lines when the
     * tier earns them.
     *
     * <p><b>{@link #chainHighBond} only enters at {@code HIGH} and {@code MAX}.</b> Below that the
     * chain ends earlier and falls through to the generic pool. A <i>"...You missed me that much?"</i>
     * out of a Jester at bond 20 destroys the arc the written text spends four tiers building.
     */
    public List<String> chain(BondTier tier) {
        if (!tier.isHighBond() || this.chainHighBond.isEmpty()) {
            return this.chain;
        }

        List<String> full = new ArrayList<>(this.chain.size() + this.chainHighBond.size());
        full.addAll(this.chain);
        full.addAll(this.chainHighBond);
        return full;
    }

    /** Whether every tier carries at least one line — what a question file needs to be usable. */
    public boolean hasEveryTier() {
        for (BondTier tier : BondTier.values()) {
            if (tier(tier).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
