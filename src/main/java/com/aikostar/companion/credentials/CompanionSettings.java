package com.aikostar.companion.credentials;

/**
 * One player's own preferences for the mod: language, whether the AI is on, and whether the
 * welcome screen has already run.
 *
 * <p>Deliberately free of any {@code net.minecraft.client} type, same as {@link CompanionCredentials}
 * — the file this lives in on disk is the client's business
 * ({@link com.aikostar.companion.client.config.SettingsFile}), but the value crosses to the server.
 *
 * <p>Kept in its own file, {@code settings.json}, sitting beside {@code credentials.json} rather than
 * inside it: {@code credentials.json} is a secret, this is not, and a player sharing this config
 * should never risk shipping their key along with it.
 *
 * @param language   short code, {@code en_us} or {@code pt_br}; anything else falls back to
 *                   {@link #DEFAULT_LANGUAGE}
 * @param aiEnabled  whether the AI is on; defaults to {@code true} so a fresh install without a key
 *                   is not silently treated as "no AI" — the welcome screen decides that explicitly
 * @param welcomeSeen whether the welcome screen has already saved once
 */
public record CompanionSettings(String language, boolean aiEnabled, boolean welcomeSeen) {
    public static final String DEFAULT_LANGUAGE = "en_us";

    /** Nothing configured yet: default language, AI on, welcome screen not seen. */
    public static final CompanionSettings DEFAULT =
            new CompanionSettings(DEFAULT_LANGUAGE, true, false);

    public CompanionSettings {
        if (!DEFAULT_LANGUAGE.equals(language) && !"pt_br".equals(language)) {
            language = DEFAULT_LANGUAGE;
        }
    }
}
