package com.aikostar.companion.client.config;

import com.aikostar.companion.client.ModLanguage;
import com.aikostar.companion.credentials.CompanionSettings;
import com.aikostar.companion.personality.Personality;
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
 * {@code .minecraft/companion/settings.json} — the player's preferences, not their secrets.
 *
 * <p>Sits beside {@link CredentialsFile} in the same folder, but as its own file: this is what lets
 * a player share this config without shipping their API key along with it.
 *
 * <p>Nothing here is allowed to take the client down. A missing file, an unreadable one, broken JSON
 * — all of it resolves to {@link CompanionSettings#DEFAULT} plus a warning.
 *
 * <p>Client only.
 */
public final class SettingsFile {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String LANGUAGE_FIELD = "language";
    private static final String AI_ENABLED_FIELD = "aiEnabled";
    private static final String WELCOME_SEEN_FIELD = "welcomeSeen";
    private static final String PERSONALITY_FIELD = "personality";
    private static final String PERSONALITY_INTRO_SEEN_FIELD = "personalityIntroSeen";

    /** Read once, then held: the file changes only when something writes it. */
    private static CompanionSettings cached;

    private SettingsFile() {
    }

    /** What is on disk, read the first time and remembered after. Never null. */
    public static CompanionSettings load() {
        if (cached == null) {
            cached = read();
        }
        return cached;
    }

    /**
     * Writes {@code settings} to disk and makes it what {@link #load} answers from here on.
     *
     * <p>The interface language is re-applied before anything else, and before the write is even
     * attempted: {@link ModLanguage} reads its choice from {@link #load}, so it has to be told after
     * the new value is cached, and a save that fails to reach the disk still changed what the
     * player is looking at for this session.
     *
     * @return whether it reached the disk; the caller decides what to tell the player
     */
    public static boolean save(CompanionSettings settings) {
        cached = settings;
        ModLanguage.apply();

        JsonObject json = new JsonObject();
        json.addProperty(LANGUAGE_FIELD, settings.language());
        json.addProperty(AI_ENABLED_FIELD, settings.aiEnabled());
        json.addProperty(WELCOME_SEEN_FIELD, settings.welcomeSeen());
        json.addProperty(PERSONALITY_FIELD, settings.personality());
        json.addProperty(PERSONALITY_INTRO_SEEN_FIELD, settings.personalityIntroSeen());

        Path file = path();
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, json.toString(), StandardCharsets.UTF_8);
            return true;
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not write companion settings: {}", e.getMessage());
            return false;
        }
    }

    /** Where the file is, whether or not it exists yet. */
    private static Path path() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("companion")
                .resolve("settings.json");
    }

    /** One read off the disk, with every failure landing on {@link CompanionSettings#DEFAULT}. */
    private static CompanionSettings read() {
        Path file = path();
        if (!Files.isRegularFile(file)) {
            return CompanionSettings.DEFAULT;
        }

        String body;
        try {
            body = Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read {}: {}", file, e.getMessage());
            return CompanionSettings.DEFAULT;
        }

        try {
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();
            return new CompanionSettings(
                    string(json, LANGUAGE_FIELD, CompanionSettings.DEFAULT_LANGUAGE),
                    bool(json, AI_ENABLED_FIELD, true),
                    bool(json, WELCOME_SEEN_FIELD, false),
                    personality(json, file),
                    bool(json, PERSONALITY_INTRO_SEEN_FIELD, false));
        } catch (RuntimeException e) {
            LOGGER.warn("{} is not valid JSON, ignoring it", file);
            return CompanionSettings.DEFAULT;
        }
    }

    /**
     * The personality field, as an id that exists. A missing field is simply the default; one that
     * names no personality is the default too, but with a warning, since someone typed it.
     */
    private static String personality(JsonObject json, Path file) {
        String id = string(json, PERSONALITY_FIELD, Personality.DEFAULT.id());
        if (Personality.parse(id) == null) {
            LOGGER.warn("Unknown personality '{}' in {}, using '{}'", id, file, Personality.DEFAULT.id());
            return Personality.DEFAULT.id();
        }
        return id;
    }

    /** A string field, or {@code fallback} when it is missing or is not a plain value. */
    private static String string(JsonObject json, String field, String fallback) {
        if (!json.has(field) || !json.get(field).isJsonPrimitive()) {
            return fallback;
        }
        return json.get(field).getAsString();
    }

    /** A boolean field, or {@code fallback} when it is missing or is not a plain value. */
    private static boolean bool(JsonObject json, String field, boolean fallback) {
        if (!json.has(field) || !json.get(field).isJsonPrimitive()) {
            return fallback;
        }
        return json.get(field).getAsBoolean();
    }
}
