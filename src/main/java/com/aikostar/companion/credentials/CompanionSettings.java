package com.aikostar.companion.credentials;

import com.aikostar.companion.personality.Personality;

import java.util.Set;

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
 * @param personality the {@link Personality#id()} the player wants their next Jester born with;
 *                    only read at the moment a mask summons one, so changing it never touches a
 *                    Jester that already exists. Anything unknown falls back to the default
 * @param personalityIntroSeen whether the one-time screen presenting personalities to players who
 *                    already had the mod has run; the welcome screen sets it too, so nobody sees both
 */
public record CompanionSettings(String language, boolean aiEnabled, boolean welcomeSeen, String personality,
                                boolean personalityIntroSeen) {
    public static final String DEFAULT_LANGUAGE = "en_us";

    /**
     * Every language the mod ships written lines in.
     *
     * <p>The one list, so that the settings screen, the packet and the datapack loaders cannot
     * drift apart: a {@code speech/pt_br/} folder is only read as a translation because
     * {@code pt_br} is named here, and a code the player somehow sends that is not on this list
     * falls back to {@link #DEFAULT_LANGUAGE} rather than sending the loaders looking for a folder
     * nobody wrote.
     */
    public static final Set<String> LANGUAGES = Set.of(DEFAULT_LANGUAGE, "pt_br");

    /** Nothing configured yet: default language, AI on, welcome screen not seen. */
    public static final CompanionSettings DEFAULT =
            new CompanionSettings(DEFAULT_LANGUAGE, true, false, Personality.DEFAULT.id(), false);

    public CompanionSettings {
        if (!LANGUAGES.contains(language)) {
            language = DEFAULT_LANGUAGE;
        }
        personality = Personality.byId(personality).id();
    }
}
