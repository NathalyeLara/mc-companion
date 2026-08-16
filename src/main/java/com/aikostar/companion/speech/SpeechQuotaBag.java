package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import net.minecraft.util.RandomSource;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.List;

/**
 * The 2-in-5 quota, as a bag of shuffled tokens.
 *
 * <p>The bag holds {@link Config#speechQuotaSize} tokens, {@link Config#speechQuotaHits} of them
 * {@code true}, in random order. Every eligible trigger draws one; an empty bag refills and
 * reshuffles. Over each bagful the companion speaks exactly twice — never five silences in a row,
 * never five lines in a row.
 *
 * <p>That is the whole point of drawing instead of rolling a 40% chance: the cost is predictable
 * for the server owner and the rhythm is still unpredictable for the player.
 */
public class SpeechQuotaBag {
    /** The tokens not drawn yet, in the order they will come out. */
    private final Deque<Boolean> tokens = new ArrayDeque<>();

    /**
     * Draws the next token, refilling the bag first when it ran out.
     *
     * @return true when this trigger gets to speak
     */
    public boolean draw(RandomSource random) {
        if (this.tokens.isEmpty()) {
            this.refill(random);
        }
        Boolean token = this.tokens.pollFirst();
        return token != null && token;
    }

    /** Puts a fresh, shuffled bagful back in place, sized by the current config. */
    private void refill(RandomSource random) {
        int size = Math.max(1, Config.speechQuotaSize);
        int hits = Math.max(0, Math.min(Config.speechQuotaHits, size));

        List<Boolean> fresh = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            fresh.add(i < hits);
        }

        // Fisher-Yates against the level's RandomSource; Collections.shuffle wants a java.util.Random.
        for (int i = fresh.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Boolean swap = fresh.get(i);
            fresh.set(i, fresh.get(j));
            fresh.set(j, swap);
        }

        this.tokens.addAll(fresh);
    }

    /** The tokens still in the bag, in draw order. Written to NBT as-is (Task 7). */
    public List<Boolean> remaining() {
        return new ArrayList<>(this.tokens);
    }

    /** Restores a bag read back from NBT. An empty list simply means "reshuffle on the next draw". */
    public void restore(Collection<Boolean> saved) {
        this.tokens.clear();
        this.tokens.addAll(saved);
    }

    public boolean isEmpty() {
        return this.tokens.isEmpty();
    }

    public int size() {
        return this.tokens.size();
    }
}
