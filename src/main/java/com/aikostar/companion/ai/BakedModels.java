package com.aikostar.companion.ai;

import com.aikostar.companion.credentials.CompanionCredentials;

import java.util.ArrayList;
import java.util.List;

/**
 * The free models that ship inside the jar, and the one place they are written down.
 *
 * <p>Two things need this list and neither of them can fetch it in time: {@link FreeModels}, which
 * has to have a fallback chain ready before the first call goes out, and the client's model list,
 * which has to draw something for the player whose network is down at the moment they open the
 * screen. Written twice it would go stale twice, in different directions — the same slug carrying a
 * different name or a different context window depending on which file was edited last.
 *
 * <p>Order is the fallback order: widest context first, which is the same rough ranking
 * {@link FreeModels} sorts the live catalog by. {@link #ROUTER} is not in it — it is always last in
 * a chain and always first in the screen's list, so each side puts it where it belongs.
 *
 * <p>This is stale the moment it is written and that is fine. The free tier turns over in weeks;
 * everything here exists for the minutes before the live catalog lands, or for the run where it
 * never does.
 */
public final class BakedModels {
    /** OpenRouter's own router over whatever is free today — free without wearing the suffix. */
    public static final String ROUTER = "openrouter/free";

    /** How the router is named in a list a player reads. */
    public static final String ROUTER_NAME = "Auto (free)";

    /** The router has no context window of its own; this is a plausible one, shown as a hint. */
    public static final int ROUTER_CONTEXT = 200_000;

    /**
     * One entry of the built-in list.
     *
     * @param id            the slug sent as {@code model} in a completion request
     * @param name          OpenRouter's display name, e.g. {@code "NVIDIA: Nemotron 3 Super"}
     * @param contextLength tokens the model accepts, approximate — a hint, not a contract
     */
    public record Baked(String id, String name, int contextLength) {
    }

    /** The free models, widest context first. The router is deliberately not among them. */
    public static final List<Baked> MODELS = List.of(
            new Baked("minimax/minimax-m3:free", "MiniMax: MiniMax M3", 1_048_576),
            new Baked("thinkingmachines/inkling:free", "Thinking Machines: Inkling", 1_048_576),
            new Baked("nvidia/nemotron-3-ultra-550b-a55b:free", "NVIDIA: Nemotron 3 Ultra",
                    1_000_000),
            new Baked("nvidia/nemotron-3.5-lightning:free", "NVIDIA: Nemotron 3.5 Lightning",
                    1_000_000),
            new Baked("google/gemma-4-31b-it:free", "Google: Gemma 4 31B", 262_144),
            new Baked(CompanionCredentials.DEFAULT_MODEL, "NVIDIA: Nemotron 3 Super", 262_144),
            new Baked("minimax/minimax-m2.7:free", "MiniMax: MiniMax M2.7", 196_608));

    private BakedModels() {
    }

    /** The slugs in fallback order, with {@link #ROUTER} closing it out. */
    public static List<String> chain() {
        List<String> ids = new ArrayList<>(MODELS.size() + 1);
        for (Baked model : MODELS) {
            ids.add(model.id());
        }
        ids.add(ROUTER);
        return List.copyOf(ids);
    }
}
