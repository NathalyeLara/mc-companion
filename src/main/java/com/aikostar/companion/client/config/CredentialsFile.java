package com.aikostar.companion.client.config;

import com.aikostar.companion.credentials.CompanionCredentials;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * {@code .minecraft/companion/credentials.json} — where the player's key actually lives.
 *
 * <p>Its own file, outside {@code config/}: this is not a preference, it is a secret, and keeping it
 * apart is what lets a player share the rest of their config without shipping their key with it.
 *
 * <p>Nothing here is allowed to take the client down. A missing file, an unreadable one, broken JSON
 * — all of it resolves to {@link CompanionCredentials#EMPTY} plus a warning, and the key itself is
 * never written to the log under any of those paths.
 *
 * <p>Client only.
 */
public final class CredentialsFile {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String KEY_FIELD = "apiKey";
    private static final String MODEL_FIELD = "model";

    /** Read once, then held: the file changes only when the screen writes it. */
    private static CompanionCredentials cached;

    private CredentialsFile() {
    }

    /** What is on disk, read the first time and remembered after. Never null. */
    public static CompanionCredentials load() {
        if (cached == null) {
            cached = read();
        }
        return cached;
    }

    /**
     * Writes {@code credentials} to disk and makes it what {@link #load} answers from here on.
     *
     * @return whether it reached the disk; the caller decides what to tell the player
     */
    public static boolean save(CompanionCredentials credentials) {
        cached = credentials;

        JsonObject json = new JsonObject();
        json.addProperty(KEY_FIELD, credentials.apiKey());
        json.addProperty(MODEL_FIELD, credentials.model());

        Path file = path();
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, json.toString(), StandardCharsets.UTF_8);
            return true;
        } catch (IOException | RuntimeException e) {
            // The message, not the exception: a Gson or IO trace could carry the body with it.
            LOGGER.warn("Could not write companion credentials: {}", e.getMessage());
            return false;
        }
    }

    /** Where the file is, whether or not it exists yet. */
    private static Path path() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("companion")
                .resolve("credentials.json");
    }

    /** One read off the disk, with every failure landing on {@link CompanionCredentials#EMPTY}. */
    private static CompanionCredentials read() {
        Path file = path();
        if (!Files.isRegularFile(file)) {
            return CompanionCredentials.EMPTY;
        }

        String body;
        try {
            body = Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read {}: {}", file, e.getMessage());
            return CompanionCredentials.EMPTY;
        }

        try {
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();
            return new CompanionCredentials(string(json, KEY_FIELD), string(json, MODEL_FIELD));
        } catch (RuntimeException e) {
            LOGGER.warn("{} is not valid JSON, ignoring it", file);
            return CompanionCredentials.EMPTY;
        }
    }

    /** A string field, or empty when it is missing or is not a plain value. */
    private static String string(JsonObject json, String field) {
        if (!json.has(field) || !json.get(field).isJsonPrimitive()) {
            return "";
        }
        return json.get(field).getAsString();
    }
}
