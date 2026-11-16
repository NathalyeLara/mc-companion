package com.aikostar.companion.ai;

import com.aikostar.companion.Config;
import com.aikostar.companion.bond.BondTier;
import com.aikostar.companion.credentials.CompanionCredentials;
import com.aikostar.companion.credentials.CredentialStore;
import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;
import com.aikostar.companion.personality.Personality;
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
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Talks to OpenRouter's chat completions endpoint for the companion's dialogue. */
public final class OpenRouterClient {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final URI ENDPOINT = URI.create("https://openrouter.ai/api/v1/chat/completions");

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private OpenRouterClient() {
    }

    /**
     * Resolves with a world-triggered line: the words the companion says out loud, and nothing
     * else.
     *
     * <p>Unlike {@link #chat}, a failure here <em>fails the future</em> instead of resolving with
     * something printable. An automatic trigger has nobody asking for an answer, so the caller has
     * to be able to tell a line apart from an outage and swallow the outage — the alternative is
     * the companion announcing every network hiccup in the owner's chat.
     *
     * @param systemPrompt the prompt from {@link MoodPrompt#buildSpeech}
     * @param ownerId      whose key pays for the call, per {@link #resolve}
     */
    public static CompletableFuture<String> speak(String systemPrompt, String userMessage,
                                                  UUID ownerId) {
        return request(systemPrompt, userMessage, ownerId).thenApply(ModelText::spokenLine);
    }

    /**
     * Resolves with the companion's reaction to what its owner typed back: what it says, plus the
     * mood deltas it reported.
     *
     * <p>Fails the future on any trouble, exactly like {@link #speak} and unlike {@link #chat}. An
     * answer to an open dialogue is closer to a trigger than to a typed command: the player
     * answered a line, they did not ask for a status report on the network.
     *
     * @param systemPrompt the prompt from {@link MoodPrompt#buildReaction}
     * @param ownerId      whose key pays for the call, per {@link #resolve}
     */
    public static CompletableFuture<CompanionReply> react(String systemPrompt, String userMessage,
                                                          UUID ownerId) {
        return request(systemPrompt, userMessage, ownerId).thenApply(CompanionReply::parse);
    }

    /**
     * Resolves with the companion's reply to a typed message: what it says, plus the mood deltas
     * it reported. Failures resolve with an error message safe to show the player and no deltas.
     *
     * @param mood     the companion's current mood, injected into the system prompt so the model
     *                 can match its tone to how the companion actually feels
     * @param personality the owner's personality for this Jester
     * @param bond        the owner's bond tier, null with the owner offline
     * @param language the English name of the language to speak in, from {@link SpeechLanguage}
     * @param ownerId  whose key pays for the call, per {@link #resolve}
     */
    public static CompletableFuture<CompanionReply> chat(String playerMessage, MoodState mood,
                                                         Personality personality, BondTier bond,
                                                         String language, UUID ownerId) {
        return request(MoodPrompt.build(mood, personality, bond, language), playerMessage, ownerId)
                .thenApply(OpenRouterClient::parseReply)
                .exceptionally(error -> CompanionReply.speechOnly("(" + reason(error) + ")"));
    }

    /**
     * One completion, as raw model text. Every way this can go wrong — missing key, dead network,
     * an error object from OpenRouter, a body in a shape we don't know — arrives at the caller the
     * same way: the future fails with a {@link ModelException} whose message is short enough to
     * print and specific enough to debug from.
     */
    private static CompletableFuture<String> request(String systemPrompt, String userMessage,
                                                     UUID ownerId) {
        CompanionCredentials credentials = resolve(ownerId);
        if (!credentials.hasKey()) {
            return CompletableFuture.failedFuture(new ModelException(
                    "no API key — set one in Mods > Companion > Config"));
        }

        // Free by design and a no-op once it has landed, so the cheapest place to retry a catalog
        // fetch that failed at startup is right before the call that would use it.
        FreeModels.load();

        JsonObject systemMessage = new JsonObject();
        systemMessage.addProperty("role", "system");
        systemMessage.addProperty("content", systemPrompt);

        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", userMessage);

        JsonArray messages = new JsonArray();
        messages.add(systemMessage);
        messages.add(message);

        JsonObject body = new JsonObject();
        applyModels(body, credentials.model());
        body.add("messages", messages);
        body.add("reasoning", excludeReasoning());

        HttpRequest request = HttpRequest.newBuilder(ENDPOINT)
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer " + credentials.apiKey())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                .build();

        return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .handle((response, error) -> {
                    if (error != null) {
                        LOGGER.error("OpenRouter request failed", error);
                        throw new ModelException("couldn't reach OpenRouter");
                    }
                    return extractContent(response);
                });
    }

    /**
     * The instruction to keep the model's private working out of the answer.
     *
     * <p>Every model in the free chain thinks before it speaks, and a provider that has no separate
     * field for that thinking puts it in {@code content} — which is how a chain-of-thought line, or
     * a self-check row like {@code player safety: safe}, ends up spoken in the owner's chat. This
     * is the cheap half of stopping it: OpenRouter drops the reasoning tokens for the providers
     * that support the flag, and ignores it for the rest.
     *
     * <p>The expensive half is {@link ModelText#stripThoughts}, which is what handles the rest.
     * Neither is enough on its own: this one is only honoured where the provider cooperates, and
     * the other can only clean up what it recognises.
     */
    private static JsonObject excludeReasoning() {
        JsonObject reasoning = new JsonObject();
        reasoning.addProperty("exclude", true);
        return reasoning;
    }

    /**
     * Names the model, or the list of them, in {@code body}.
     *
     * <p>A chain goes in as {@code models} and no {@code model} at all: OpenRouter walks the array
     * in order, moving on whenever an entry rate-limits, errors or is simply down, and prices the
     * call as whichever one answered. It is one request either way — the fallback costs no extra
     * round trip and no extra time beyond what the failing entries took to refuse.
     *
     * <p>A single model keeps the plain {@code model} field. Sending a one-entry array would work,
     * but the request stops saying what it means.
     */
    private static void applyModels(JsonObject body, String primary) {
        List<String> chain = FreeModels.chainFor(primary);
        if (chain.size() == 1) {
            body.addProperty("model", chain.get(0));
            return;
        }

        JsonArray models = new JsonArray();
        for (String model : chain) {
            models.add(model);
        }
        body.add("models", models);
    }

    /**
     * Whose key and which model this call uses. The one place the question is answered, so there is
     * a single precedence to explain rather than one per call site.
     *
     * <p>There is no precedence left to explain: the player's own credential is the only source
     * there is. The COMMON config used to stand behind it, back when the screen that fills the
     * credential in did not exist; now an empty credential is an error path and not an alternative
     * one, and the player is told so on every login.
     */
    private static CompanionCredentials resolve(UUID ownerId) {
        return CredentialStore.get(ownerId).credentials();
    }

    /** What the model actually wrote, or a {@link ModelException} saying why there is nothing. */
    private static String extractContent(HttpResponse<String> response) {
        JsonObject json;
        try {
            json = JsonParser.parseString(response.body()).getAsJsonObject();
        } catch (RuntimeException e) {
            LOGGER.error("OpenRouter returned unparseable body: {}", response.body(), e);
            throw new ModelException("bad response from OpenRouter");
        }

        if (json.has("error")) {
            // The whole object, not just the message: the useful half of an OpenRouter error is
            // the code and the metadata under it, which name the provider that actually refused.
            // With a fallback chain in play this is the only record of what the chain ran into.
            LOGGER.warn("OpenRouter refused the call: {}", json.get("error"));
            throw new ModelException("OpenRouter error: " + errorMessage(json.get("error")));
        }

        String content;
        try {
            content = json.getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString()
                    .trim();
        } catch (RuntimeException e) {
            LOGGER.error("Unexpected OpenRouter response shape: {}", response.body(), e);
            throw new ModelException("unexpected response from OpenRouter");
        }

        // Which model answered, not which one was asked for: with a chain in the request these are
        // routinely different, and a reply that reads oddly is worth being able to pin on the
        // entry that produced it rather than on the one at the top of the list.
        LOGGER.debug("OpenRouter reply from {}: {}", answeringModel(json), content);
        return content;
    }

    /** Which model the response says produced it, or {@code "unknown"} when it did not say. */
    private static String answeringModel(JsonObject json) {
        JsonElement model = json.get("model");
        return model == null || !model.isJsonPrimitive() ? "unknown" : model.getAsString();
    }

    /**
     * The printable half of an OpenRouter error object. Everything here is defensive on purpose:
     * this runs on the path where the response already turned out not to be what we expected, and
     * a second failure while reading the first one would replace a specific reason with a stack
     * trace from the wrong place.
     */
    private static String errorMessage(JsonElement error) {
        if (error == null || !error.isJsonObject()) {
            return "no reason given";
        }

        JsonElement message = error.getAsJsonObject().get("message");
        if (message == null || !message.isJsonPrimitive()) {
            return "no reason given";
        }
        return message.getAsString();
    }

    /**
     * A one-line reason out of whatever a failed future carries, ready to log or print. Unwraps
     * the {@link java.util.concurrent.CompletionException} the futures wrap everything in.
     */
    public static String reason(Throwable error) {
        Throwable cause = error;
        while (!(cause instanceof ModelException) && cause.getCause() != null
                && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause.getMessage() == null ? "unknown failure" : cause.getMessage();
    }

    /** A call that produced no usable text, carrying the short reason why. */
    public static class ModelException extends RuntimeException {
        public ModelException(String message) {
            super(message);
        }
    }

    /**
     * Reads the structured reply described in {@link MoodPrompt#responseFormat()}.
     *
     * <p>Nothing here throws: a model that ignores the format, drops the {@code fala} field or
     * writes nonsense into {@code deltas} still gets its text through to the player, it just
     * doesn't get to move the mood.
     */
    static CompanionReply parseReply(String raw) {
        String content = ModelText.stripThoughts(raw);
        String body = isolateJsonObject(content);
        if (body == null) {
            LOGGER.warn("Model reply was not JSON, using it as plain speech: {}", content);
            return CompanionReply.speechOnly(content);
        }

        JsonObject root;
        try {
            root = JsonParser.parseString(body).getAsJsonObject();
        } catch (RuntimeException e) {
            LOGGER.warn("Model reply had malformed JSON, using it as plain speech: {}", content);
            return CompanionReply.speechOnly(content);
        }

        String speech = readSpeech(root);
        if (speech == null) {
            LOGGER.warn("Model reply had no usable 'fala', using it as plain speech: {}", content);
            return CompanionReply.speechOnly(content);
        }

        return new CompanionReply(speech, readDeltas(root.get("deltas")));
    }

    /** The spoken line, or null when the field is missing, of the wrong type or empty. */
    private static String readSpeech(JsonObject root) {
        JsonElement fala = root.get("fala");
        if (fala == null || !fala.isJsonPrimitive()) {
            return null;
        }

        String speech = fala.getAsString().trim();
        return speech.isEmpty() ? null : speech;
    }

    /**
     * The social-axis deltas, each clamped to {@link Config#aiDeltaClamp}. Axes the model may
     * not write, unparseable numbers and plain zeroes are all dropped, so a partly broken
     * {@code deltas} object still contributes whatever it got right.
     */
    private static Map<MoodAxis, Float> readDeltas(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            return Collections.emptyMap();
        }

        float limit = (float) Config.aiDeltaClamp;
        JsonObject deltas = element.getAsJsonObject();
        Map<MoodAxis, Float> parsed = new EnumMap<>(MoodAxis.class);

        for (Map.Entry<String, JsonElement> entry : deltas.entrySet()) {
            MoodAxis axis = MoodAxis.byKey(entry.getKey());
            if (axis == null || !axis.isSocial()) {
                LOGGER.debug("Ignoring delta for axis the model may not write: {}", entry.getKey());
                continue;
            }

            float delta;
            try {
                delta = entry.getValue().getAsFloat();
            } catch (RuntimeException e) {
                LOGGER.debug("Ignoring unreadable delta for {}: {}", entry.getKey(), entry.getValue());
                continue;
            }

            if (!Float.isFinite(delta) || delta == 0.0F) {
                continue;
            }

            parsed.put(axis, Math.max(-limit, Math.min(limit, delta)));
        }

        return parsed;
    }

    /**
     * The JSON object inside a model reply, or null when there is none. Models like to wrap the
     * object in ``` fences or a line of chatter, so we take everything between the first brace
     * and the last one rather than insisting on a clean body.
     */
    private static String isolateJsonObject(String content) {
        int start = content.indexOf('{');
        int end = content.lastIndexOf('}');
        return start < 0 || end <= start ? null : content.substring(start, end + 1);
    }
}
