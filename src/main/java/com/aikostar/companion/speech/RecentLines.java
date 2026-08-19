package com.aikostar.companion.speech;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * What one companion has said lately, per pool, so it does not say it again straight away.
 *
 * <p>The window is deliberately a fraction of the pool rather than a fixed number:
 * {@code min(3, size / 3)}. A pool of forty death lines can afford to rule out three; the village
 * pool has five lines in it, and ruling out three would leave two, which is not variety, it is a
 * shorter loop. Under three lines the window is zero and nothing is blocked — with that little to
 * choose from, repeating is the only thing left to do.
 *
 * <p>Kept in memory and never written to NBT. Nobody notices that the companion is repeating a
 * line it last used three sessions ago, and a saved history would only make the first line after a
 * restart worse, not better.
 */
public class RecentLines {
    /** Never rule out more than this, however big the pool gets. */
    private static final int MAX_WINDOW = 3;

    /** Newest first, one queue per pool. */
    private final Map<String, Deque<String>> spoken = new HashMap<>();

    /** How many of the most recent lines of a pool of {@code poolSize} are off the table. */
    public static int window(int poolSize) {
        return Math.min(MAX_WINDOW, poolSize / 3);
    }

    /** Whether {@code line} is inside the window for a pool of {@code poolSize}. */
    public boolean isRecent(String pool, String line, int poolSize) {
        Deque<String> recent = this.spoken.get(pool);
        if (recent == null) {
            return false;
        }

        int window = window(poolSize);
        int seen = 0;
        for (String previous : recent) {
            if (seen++ >= window) {
                return false;
            }
            if (previous.equals(line)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Files {@code line} as the newest thing said from {@code pool}.
     *
     * <p>Trimmed to {@link #MAX_WINDOW} rather than to the current window, since the pool that
     * decides the window can change size under us on a {@code /reload}.
     */
    public void record(String pool, String line) {
        Deque<String> recent = this.spoken.computeIfAbsent(pool, key -> new ArrayDeque<>());
        recent.remove(line);
        recent.addFirst(line);
        while (recent.size() > MAX_WINDOW) {
            recent.removeLast();
        }
    }

    /** The lines still blocked in {@code pool}, newest first. For the debug readout. */
    public Deque<String> of(String pool) {
        return this.spoken.getOrDefault(pool, new ArrayDeque<>());
    }

    /**
     * The pools something has come out of since the world loaded, sorted. For the debug readout,
     * which walks these rather than the loaded pool names: a pool renamed in a datapack and then
     * reloaded still has a history here, and hiding it would make the anti-repetition look like it
     * had forgotten something it is in fact still holding.
     */
    public Set<String> pools() {
        return new TreeSet<>(this.spoken.keySet());
    }
}
