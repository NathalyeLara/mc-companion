package com.aikostar.companion.ai;

import com.aikostar.companion.Config;
import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;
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
import java.util.Map;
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
     * Resolves with a world-triggered line: what the companion says, plus the three replies the
     * player could give back.
     *
     * <p>Unlike {@link #chat}, a failure here <em>fails the future</em> instead of resolving with
     * something printable. An automatic trigger has nobody asking for an answer, so the caller has
     * to be able to tell a line apart from an outage and swallow the outage — the alternative is
     * the companion announcing every network hiccup in the owner's chat.
     *
     * @param systemPrompt the prompt from {@link MoodPrompt#buildSpeech}
     */
    public static CompletableFuture<SpeechResponse> speak(String systemPrompt, String userMessage) {
        return request(systemPrompt, userMessage).thenApply(SpeechResponse::parse);
    }

    /**
     * Resolves with the companion's reaction to the option its owner clicked: what it says back,
     * plus the mood deltas it reported.
     *
     * <p>Fails the future on any trouble, exactly like {@link #speak} and unlike {@link #chat}. A
     * clicked option is closer to a trigger than to a typed message: the player picked a line, they
     * did not ask for a status report on the network.
     *
     * @param systemPrompt the prompt from {@link MoodPrompt#buildReaction}
     */
    public static CompletableFuture<CompanionReply> react(String systemPrompt, String userMessage) {
        return request(systemPrompt, userMessage).thenApply(CompanionReply::parse);
    }

    /**
     * Resolves with the companion's reply to a typed message: what it says, plus the mood deltas
     * it reported. Failures resolve with an error message safe to show the player and no deltas.
     *
     * @param mood     the companion's current mood, injected into the system prompt so the model
     *                 can match its tone to how the companion actually feels
     * @param language the English name of the language to speak in, from {@link SpeechLanguage}
     */
    public static CompletableFuture<CompanionReply> chat(String playerMessage, MoodState mood,
                                                         String language) {
        return request(MoodPrompt.build(mood, language), playerMessage)
                .thenApply(OpenRouterClient::parseReply)
                .exceptionally(error -> CompanionReply.speechOnly("(" + reason(error) + ")"));
    }

    /**
     * One completion, as raw model text. Every way this can go wrong — missing key, dead network,
     * an error object from OpenRouter, a body in a shape we don't know — arrives at the caller the
     * same way: the future fails with a {@link ModelException} whose message is short enough to
     * print and specific enough to debug from.
     */
    private static CompletableFuture<String> request(String systemPrompt, String userMessage) {
        String apiKey = Config.openrouterApiKey;
        if (apiKey == null || apiKey.isBlank()) {
            return CompletableFuture.failedFuture(new ModelException(
                    "no API key configured — set openrouterApiKey in config/companion-common.toml"));
        }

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
        body.addProperty("model", Config.openrouterModel);
        body.add("messages", messages);

        HttpRequest request = HttpRequest.newBuilder(ENDPOINT)
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer " + apiKey)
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
            String message = json.getAsJsonObject("error").get("message").getAsString();
            LOGGER.warn("OpenRouter error: {}", message);
            throw new ModelException("OpenRouter error: " + message);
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

        LOGGER.debug("OpenRouter raw reply: {}", content);
        return content;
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
    static CompanionReply parseReply(String content) {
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
