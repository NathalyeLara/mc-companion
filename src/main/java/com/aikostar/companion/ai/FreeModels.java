package com.aikostar.companion.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The chain of free models a call falls through when the one in front of it will not answer.
 *
 * <p>OpenRouter's free tier is shared infrastructure, and a {@code :free} endpoint refusing with
 * "Provider returned error" is an ordinary Tuesday rather than an outage. One slug in the request
 * means one bad minute at the provider costs the companion its line; a list means OpenRouter walks
 * it for us, in one request, and prices the call as whichever entry actually answered.
 *
 * <p>Server-side by design and free of any {@code net.minecraft} type: the request is assembled
 * wherever {@link OpenRouterClient} is called from, which on a dedicated server is nowhere near the
 * client's {@code ModelCatalog}. That is also why this fetches its own catalog rather than reading
 * the client's — {@code GET /api/v1/models} is public and costs nothing, so the server can just ask.
 *
 * <p>The free tier turns over fast enough that a list baked into the jar is wrong within a month;
 * this file shipped with one that had gone stale in exactly that way. {@link #BAKED} is kept only
 * for the window before the fetch lands, and for the server whose network is down.
 */
public final class FreeModels {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final URI ENDPOINT = URI.create("https://openrouter.ai/api/v1/models");

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /** OpenRouter's own router over whatever is free today. The last resort of every chain. */
    public static final String ROUTER = BakedModels.ROUTER;

    /**
     * How many entries a chain may hold, {@link #ROUTER} included.
     *
     * <p>Three because OpenRouter says so: a longer {@code models} array is refused outright with
     * {@code "models array must have 3 items or fewer"} and a 400, which no amount of retrying
     * fixes. The limit is not in the fallback documentation — it turned up against the live API.
     *
     * <p>Three is less of a loss than it looks. The last slot is always {@link #ROUTER}, which is
     * OpenRouter routing over the whole free tier on its own, so the chain reads: the model the
     * player picked, the best alternative the catalog is offering today, then everything else.
     */
    private static final int MAX_CHAIN = 3;

    /**
     * Slug fragments that mark a free model as the wrong tool for this. Best-effort, deliberately.
     *
     * <p>Free does not mean conversational. The tier carries moderation classifiers, code models
     * and domain-tuned ones, and what the companion needs is a line of dialogue in a set JSON
     * shape — a safety classifier reached at the end of a bad chain would answer <em>something</em>,
     * which is worse than answering nothing.
     *
     * <p>Fragments rather than whole slugs on purpose: this has to keep working against a catalog
     * that turns over weekly, and a family name outlives any one version of it. It will not be
     * exhaustive, and does not need to be — the job is keeping the obvious misfits out of the first
     * few positions, not curating the tier.
     */
    private static final List<String> EXCLUDED = List.of(
            "content-safety", "guard", "moderation", "-code", "coder", "/laguna", "-fin", "-sante");

    /**
     * Where a chain comes from until the fetch lands, and for good if it never does.
     *
     * <p>Read off {@link BakedModels} rather than spelled out here: the client's model list needs
     * the same slugs, and two copies of a list that goes stale by itself go stale differently.
     */
    private static final List<String> BAKED = BakedModels.chain();

    /** Written from the network thread, read from wherever a call is assembled. */
    private static volatile boolean started;
    private static volatile List<String> chain = BAKED;

    private FreeModels() {
    }

    /**
     * Kicks off the one catalog fetch this run gets. Cheap to call again — every call after the
     * first is a no-op — and safe never to call at all, which only means {@link #BAKED} stands.
     *
     * <p>Nothing waits on this. A chain assembled while the fetch is still in flight uses the baked
     * list, which is a slightly worse chain rather than a broken one.
     */
    public static void load() {
        if (started) {
            return;
        }
        started = true;

        HttpRequest request = HttpRequest.newBuilder(ENDPOINT)
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .GET()
                .build();

        HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .whenComplete((response, error) -> {
                    if (error != null) {
                        keepBaked("couldn't reach OpenRouter: " + error.getMessage());
                    } else if (response.statusCode() != 200) {
                        keepBaked("OpenRouter answered " + response.statusCode());
                    } else {
                        accept(response.body());
                    }
                });
    }

    /** The fallback order as it stands right now: live once the fetch landed, baked until then. */
    public static List<String> chain() {
        return chain;
    }

    /**
     * Whether calling {@code model} costs nothing, read off the slug alone. Every free entry in the
     * catalog either wears the {@code :free} suffix or is {@link #ROUTER}, which is the whole rule —
     * no catalog lookup, so it holds before the fetch lands and after it fails.
     */
    public static boolean isFree(String model) {
        return model != null && (model.endsWith(":free") || model.equals(ROUTER));
    }

    /**
     * What to put in the request's {@code models} array: {@code primary} first, then the chain.
     *
     * <p>A paid primary gets a list of one. Falling from a model the player chose and pays for down
     * to the free tier would quietly swap out the thing they picked — the drop in quality is
     * invisible from inside the game, and they never asked for it. The free tier is where the
     * failures are anyway.
     */
    public static List<String> chainFor(String primary) {
        if (!isFree(primary)) {
            return List.of(primary);
        }

        List<String> models = new ArrayList<>(MAX_CHAIN);
        models.add(primary);
        for (String model : chain) {
            if (models.size() >= MAX_CHAIN) {
                break;
            }
            if (!model.equals(primary)) {
                models.add(model);
            }
        }

        // The router is what covers everything the cut and the exclusions left out, so it has to be
        // in there even when the models ahead of it used the budget up. Appended while there is
        // room, and only then written over the last entry: overwriting a chain that came back short
        // would drop the model the player actually picked.
        if (!models.contains(ROUTER)) {
            if (models.size() < MAX_CHAIN) {
                models.add(ROUTER);
            } else {
                models.set(models.size() - 1, ROUTER);
            }
        }
        return models;
    }

    /** Takes a good response, or keeps the baked chain if it turns out not to be one after all. */
    private static void accept(String body) {
        List<String> parsed;
        try {
            parsed = parse(body);
        } catch (RuntimeException e) {
            keepBaked("unexpected shape in the model list: " + e.getMessage());
            return;
        }

        if (parsed.size() <= 1) {
            keepBaked("the catalog listed no usable free model");
            return;
        }

        chain = List.copyOf(parsed);
        LOGGER.info("Free-model fallback chain, {} deep: {}", chain.size(), chain);
    }

    /**
     * Keeps the baked chain in place and says why, once, at warn.
     *
     * <p>Also opens {@link #load} back up. A fetch that failed is worth trying again — the usual
     * reason is a network that was not up yet when the server started — and re-arming it here
     * rather than on a timer means the retry costs nothing until somebody calls {@code load} again.
     */
    private static void keepBaked(String reason) {
        chain = BAKED;
        started = false;
        LOGGER.warn("Using the built-in free-model chain: {}", reason);
    }

    /**
     * The usable free models of the catalog, widest context first, {@link #ROUTER} last.
     *
     * <p>Context width is a rough stand-in for capability, and it is the only ranking the catalog
     * hands over for nothing. It does not have to be right — it only has to put the plausible
     * models near the front, and everything past the first entry is already a bad day.
     */
    private static List<String> parse(String body) {
        JsonObject root = JsonParser.parseString(body).getAsJsonObject();
        JsonArray data = root.getAsJsonArray("data");

        List<JsonObject> free = new ArrayList<>();
        for (JsonElement element : data) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject model = element.getAsJsonObject();
            String id = ModelJson.string(model, "id");
            if (isFree(id) && !id.equals(ROUTER) && !isExcluded(id)
                    && ModelJson.isZeroPriced(model)) {
                free.add(model);
            }
        }

        free.sort(Comparator.comparingInt(ModelJson::contextLength).reversed());

        List<String> ids = new ArrayList<>(free.size() + 1);
        for (JsonObject model : free) {
            ids.add(ModelJson.string(model, "id"));
        }
        ids.add(ROUTER);
        return ids;
    }

    /** Whether the slug carries any {@link #EXCLUDED} fragment. */
    private static boolean isExcluded(String id) {
        String slug = id.toLowerCase(Locale.ROOT);
        for (String fragment : EXCLUDED) {
            if (slug.contains(fragment)) {
                return true;
            }
        }
        return false;
    }

}
