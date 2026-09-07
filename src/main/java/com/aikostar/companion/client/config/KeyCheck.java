package com.aikostar.companion.client.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/**
 * Answers the one question a player has after pasting a key: is it any good?
 *
 * <p>{@code GET /api/v1/key} costs nothing and spends no tokens, so the Test button can be mashed
 * without consequence. The response describes the player's <em>account</em> — its label, its
 * spending, its limits — which is why nothing here ever logs a body, not even on the paths where
 * something went wrong and a body would be useful.
 *
 * <p>Client only.
 */
public final class KeyCheck {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final URI ENDPOINT = URI.create("https://openrouter.ai/api/v1/key");

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private KeyCheck() {
    }

    /** What OpenRouter made of the key. */
    public enum Status {
        /** The key works. */
        VALID,
        /** The key was understood and refused. */
        REJECTED,
        /** Nothing came back — no network, a timeout, or an answer we can't read. */
        OFFLINE
    }

    /**
     * The verdict on one key.
     *
     * @param status what to tell the player
     * @param credit remaining credit formatted to two decimals, or null when the answer did not
     *               include a limit — a pay-as-you-go account has no remaining balance to quote
     */
    public record Result(Status status, String credit) {
    }

    /**
     * Asks OpenRouter about {@code apiKey}, off the render thread.
     *
     * <p>Never fails the future: every way this can go wrong is already one of the three
     * {@link Status} values, and the caller has a label to show for each of them.
     */
    public static CompletableFuture<Result> run(String apiKey) {
        HttpRequest request;
        try {
            request = HttpRequest.newBuilder(ENDPOINT)
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Accept", "application/json")
                    .GET()
                    .build();
        } catch (RuntimeException e) {
            // A key with a newline or a control character in it cannot go in a header at all.
            return CompletableFuture.completedFuture(new Result(Status.REJECTED, null));
        }

        return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .handle((response, error) -> {
                    if (error != null) {
                        LOGGER.debug("Key check could not reach OpenRouter: {}", error.getMessage());
                        return new Result(Status.OFFLINE, null);
                    }
                    return read(response);
                });
    }

    /** The verdict for one response, by status code first and body second. */
    private static Result read(HttpResponse<String> response) {
        int status = response.statusCode();
        if (status == 401 || status == 403) {
            return new Result(Status.REJECTED, null);
        }
        if (status != 200) {
            LOGGER.debug("Key check got HTTP {}", status);
            return new Result(Status.OFFLINE, null);
        }
        // A 200 already settles the question; the credit is a bonus, so a body we can't read
        // downgrades to a plain "valid" rather than throwing the good news away.
        return new Result(Status.VALID, credit(response.body()));
    }

    /**
     * Remaining credit out of the {@code data} object, or null when there is none to state.
     *
     * <p>{@code limit_remaining} is the answer when it is there. Otherwise a {@code limit} minus
     * what has been spent gets to the same number. An account with no limit at all — pay as you go
     * — has no balance, and gets null.
     */
    private static String credit(String body) {
        JsonObject data;
        try {
            JsonObject root = JsonParser.parseString(body).getAsJsonObject();
            if (!root.has("data") || !root.get("data").isJsonObject()) {
                return null;
            }
            data = root.getAsJsonObject("data");
        } catch (RuntimeException e) {
            LOGGER.debug("Key check answered 200 with a body we can't read");
            return null;
        }

        Double remaining = number(data, "limit_remaining");
        if (remaining == null) {
            Double limit = number(data, "limit");
            if (limit == null) {
                return null;
            }
            Double usage = number(data, "usage");
            remaining = limit - (usage == null ? 0.0D : usage);
        }

        return String.format(Locale.ROOT, "%.2f", Math.max(0.0D, remaining));
    }

    /** A numeric field, or null when it is missing, null, or not a number. */
    private static Double number(JsonObject json, String field) {
        if (!json.has(field) || !json.get(field).isJsonPrimitive()) {
            return null;
        }
        try {
            return json.get(field).getAsDouble();
        } catch (RuntimeException e) {
            return null;
        }
    }
}
