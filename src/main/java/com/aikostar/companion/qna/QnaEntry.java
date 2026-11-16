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
 * @param chainMaxBond lines appended after those only in {@link BondTier#MAX} — the one place a
 *                     chain may turn romantic, same rule as the {@code max} tier
 */
public record QnaEntry(Map<BondTier, List<String>> tiers, List<String> chain, List<String> chainHighBond,
                       List<String> chainMaxBond) {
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
     *
     * <p><b>{@link #chainMaxBond} only enters at {@code MAX}</b>, after the bond-high lines. Romance
     * is a {@code MAX}-only thing everywhere else in the mod — the {@code max} tier, the AI's bond
     * line — and a chain that is bond-independent cannot be the exception: <i>"I already said I
     * love you too!"</i> out of a Jester whose tier answer was <i>"You barely know me."</i> is the
     * contradiction this split exists to prevent.
     */
    public List<String> chain(BondTier tier) {
        boolean high = tier.isHighBond() && !this.chainHighBond.isEmpty();
        boolean max = tier == BondTier.MAX && !this.chainMaxBond.isEmpty();
        if (!high && !max) {
            return this.chain;
        }

        List<String> full = new ArrayList<>(
                this.chain.size() + this.chainHighBond.size() + this.chainMaxBond.size());
        full.addAll(this.chain);
        if (high) {
            full.addAll(this.chainHighBond);
        }
        if (max) {
            full.addAll(this.chainMaxBond);
        }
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
