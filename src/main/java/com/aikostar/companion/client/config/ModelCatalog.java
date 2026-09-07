package com.aikostar.companion.client.config;

import com.aikostar.companion.ai.BakedModels;
import com.aikostar.companion.ai.FreeModels;
import com.aikostar.companion.ai.ModelJson;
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
 * The list of models the config screen offers, fetched live from OpenRouter.
 *
 * <p>The catalog turns over every week or two, so a list baked into the jar would be wrong within a
 * month. {@code GET /api/v1/models} is public — no key, nothing to pay — so the screen can just
 * ask. What ships in the jar is only the {@linkplain #FALLBACK fallback}, for the player whose
 * network is down at the moment they open the screen.
 *
 * <p>Fetched once, off the network thread, and held in memory afterwards: the response runs to
 * around 700 KB and nothing about it belongs anywhere near a render frame. A fetch that failed is
 * asked again the next time the screen opens, so a player who was offline once is not held to the
 * built-in list for the rest of the run.
 *
 * <p>No GUI here. This only fetches, parses and hands back a list; the screen decides what to do
 * with each {@link State}.
 *
 * <p>Client only.
 */
public final class ModelCatalog {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final URI ENDPOINT = URI.create("https://openrouter.ai/api/v1/models");

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /** OpenRouter's own router over whatever is free today — free without wearing the suffix. */
    private static final String FREE_ROUTER = FreeModels.ROUTER;

    /**
     * The list used while the fetch is in flight, and for good if it comes back badly.
     *
     * <p>Short on purpose: it exists so the screen is usable offline, not so it can stand in for
     * the real catalog. The slugs are {@link BakedModels}, the same ones the fallback chain walks —
     * the router first here because it is the safe pick, last there because it is the last resort.
     */
    private static final List<ModelInfo> FALLBACK = buildFallback();

    /** Written from the network thread, read from the render thread — hence all three volatile. */
    private static volatile boolean started;
    private static volatile State state = State.LOADING;
    private static volatile List<ModelInfo> models = FALLBACK;

    private ModelCatalog() {
    }

    /** The built-in list as rows: the router on top, then the baked models in their own order. */
    private static List<ModelInfo> buildFallback() {
        List<ModelInfo> rows = new ArrayList<>(BakedModels.MODELS.size() + 1);
        rows.add(new ModelInfo(FREE_ROUTER, BakedModels.ROUTER_NAME, BakedModels.ROUTER_CONTEXT,
                true));
        for (BakedModels.Baked model : BakedModels.MODELS) {
            rows.add(new ModelInfo(model.id(), model.name(), model.contextLength(), true));
        }
        return List.copyOf(rows);
    }

    /** How far the one fetch of this game run got. */
    public enum State {
        /** Asked, no answer yet. Whatever is on screen is a placeholder. */
        LOADING,
        /** The live catalog is in {@link #models()}. */
        READY,
        /** The fetch failed; {@link #models()} is the list baked into the jar. */
        FAILED
    }

    /**
     * One entry of the catalog.
     *
     * @param id            the slug sent as {@code model} in a completion request
     * @param name          OpenRouter's display name, e.g. {@code "NVIDIA: Nemotron 3 Super"}
     * @param contextLength tokens the model accepts, or 0 when the catalog did not say
     * @param free          whether calling it costs nothing, per {@link #isFree}
     */
    public record ModelInfo(String id, String name, int contextLength, boolean free) {
        /** The vendor part of the slug — what goes in the middle column of a row. */
        public String provider() {
            int slash = id.indexOf('/');
            return slash <= 0 ? id : id.substring(0, slash);
        }

        /** The context window at a glance: {@code 1M}, {@code 128k}, or blank when unknown. */
        public String contextLabel() {
            if (contextLength <= 0) {
                return "";
            }
            if (contextLength >= 1_000_000) {
                return Math.round(contextLength / 1_000_000.0D) + "M";
            }
            if (contextLength >= 1_000) {
                return Math.round(contextLength / 1_000.0D) + "k";
            }
            return String.valueOf(contextLength);
        }

        /** Whether an already-lowercased search term appears in the slug or the display name. */
        public boolean matches(String lowercaseQuery) {
            return id.toLowerCase(Locale.ROOT).contains(lowercaseQuery)
                    || name.toLowerCase(Locale.ROOT).contains(lowercaseQuery);
        }
    }

    /**
     * Kicks off the one fetch this game run gets, if it has not been kicked off already. Cheap to
     * call again — every screen opening after the first is a no-op.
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
                        fail("couldn't reach OpenRouter: " + error.getMessage());
                    } else if (response.statusCode() != 200) {
                        fail("OpenRouter answered " + response.statusCode());
                    } else {
                        accept(response.body());
                    }
                });
    }

    /** Where the one fetch stands. Safe from any thread. */
    public static State state() {
        return state;
    }

    /** The catalog, sorted by id — live once {@link #state()} is READY, the fallback until then. */
    public static List<ModelInfo> models() {
        return models;
    }

    /** The entry for a slug, or null when the catalog has never heard of it. */
    public static ModelInfo byId(String id) {
        for (ModelInfo model : models) {
            if (model.id().equals(id)) {
                return model;
            }
        }
        return null;
    }

    /** Takes a good response, or falls back if it turns out not to be one after all. */
    private static void accept(String body) {
        List<ModelInfo> parsed;
        try {
            parsed = parse(body);
        } catch (RuntimeException e) {
            fail("unexpected shape in the model list: " + e.getMessage());
            return;
        }

        if (parsed.isEmpty()) {
            fail("the model list came back empty");
            return;
        }

        models = List.copyOf(parsed);
        state = State.READY;
        LOGGER.debug("Loaded {} models from OpenRouter", parsed.size());
    }

    /**
     * Keeps the fallback in place and says why, once, at warn.
     *
     * <p>Also opens {@link #load} back up, so the next opening of the screen asks again. Without
     * that, whoever happened to open it while the network was down would be stuck with the built-in
     * list until they restarted the game. It is not a retry loop: {@code load} is only called when
     * the screen opens, never per frame.
     */
    private static void fail(String reason) {
        models = FALLBACK;
        state = State.FAILED;
        started = false;
        LOGGER.warn("Using the built-in model list: {}", reason);
    }

    /** The {@code data} array as {@link ModelInfo}s, skipping anything without a usable id. */
    private static List<ModelInfo> parse(String body) {
        JsonObject root = JsonParser.parseString(body).getAsJsonObject();
        JsonArray data = root.getAsJsonArray("data");

        List<ModelInfo> parsed = new ArrayList<>(data.size());
        for (JsonElement element : data) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject model = element.getAsJsonObject();

            String id = ModelJson.string(model, "id");
            if (id.isEmpty()) {
                continue;
            }

            String name = ModelJson.string(model, "name");
            parsed.add(new ModelInfo(id, name.isEmpty() ? id : name,
                    ModelJson.contextLength(model), isFree(id, model)));
        }

        parsed.sort(Comparator.comparing(ModelInfo::id));
        return parsed;
    }

    /**
     * Whether this model costs nothing to call.
     *
     * <p>Zero pricing alone is not enough: a handful of entries charge per second of audio or per
     * image and so report zero for both <em>token</em> prices. Everything actually free to chat
     * with either carries the {@code :free} suffix or is the free router, so requiring that on top
     * of the zero prices drops the false positives without hand-maintaining a blocklist.
     */
    private static boolean isFree(String id, JsonObject model) {
        return FreeModels.isFree(id) && ModelJson.isZeroPriced(model);
    }
}
