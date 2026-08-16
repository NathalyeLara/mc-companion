package com.aikostar.companion.ai;

import com.aikostar.companion.Config;
import com.google.gson.JsonArray;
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
import java.util.concurrent.CompletableFuture;

/** Talks to OpenRouter's chat completions endpoint for the companion's dialogue. */
public final class OpenRouterClient {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final URI ENDPOINT = URI.create("https://openrouter.ai/api/v1/chat/completions");
    private static final String SYSTEM_PROMPT =
            "You are a small companion creature following a Minecraft player. "
                    + "Reply in at most two short sentences. "
                    + "Always reply in English, never in any other language, "
                    + "even if the player's message is short or ambiguous.";

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private OpenRouterClient() {
    }

    /** Resolves with the companion's reply text, or an error message safe to show the player. */
    public static CompletableFuture<String> chat(String playerMessage) {
        String apiKey = Config.openrouterApiKey;
        if (apiKey == null || apiKey.isBlank()) {
            return CompletableFuture.completedFuture(
                    "(no API key configured — set openrouterApiKey in config/companion-common.toml)");
        }

        JsonObject systemMessage = new JsonObject();
        systemMessage.addProperty("role", "system");
        systemMessage.addProperty("content", SYSTEM_PROMPT);

        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty("content", playerMessage);

        JsonArray messages = new JsonArray();
        messages.add(systemMessage);
        messages.add(userMessage);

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
                .thenApply(OpenRouterClient::extractReply)
                .exceptionally(error -> {
                    LOGGER.error("OpenRouter request failed", error);
                    return "(couldn't reach OpenRouter)";
                });
    }

    private static String extractReply(HttpResponse<String> response) {
        JsonObject json;
        try {
            json = JsonParser.parseString(response.body()).getAsJsonObject();
        } catch (RuntimeException e) {
            LOGGER.error("OpenRouter returned unparseable body: {}", response.body(), e);
            return "(bad response from OpenRouter)";
        }

        if (json.has("error")) {
            String message = json.getAsJsonObject("error").get("message").getAsString();
            LOGGER.warn("OpenRouter error: {}", message);
            return "(OpenRouter error: " + message + ")";
        }

        try {
            return json.getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString()
                    .trim();
        } catch (RuntimeException e) {
            LOGGER.error("Unexpected OpenRouter response shape: {}", response.body(), e);
            return "(unexpected response from OpenRouter)";
        }
    }
}
