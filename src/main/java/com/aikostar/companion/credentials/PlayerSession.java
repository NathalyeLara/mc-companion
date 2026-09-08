package com.aikostar.companion.credentials;

import com.aikostar.companion.ai.SpeechLanguage;

/**
 * Everything one connected player told the server about themselves: the credential to call with,
 * and the two preferences the server has to honour while they are online.
 *
 * <p>Kept together because they arrive together, in one packet, and leave together at logout.
 *
 * @param credentials the key and model to call OpenRouter with
 * @param language    the short code the player picked, {@code en_us} or {@code pt_br}
 * @param aiEnabled   whether this player wants the AI called at all
 */
public record PlayerSession(CompanionCredentials credentials, String language, boolean aiEnabled) {
    /** A player the server has heard nothing from: no key, default language, AI allowed. */
    public static final PlayerSession NONE =
            new PlayerSession(CompanionCredentials.EMPTY, CompanionSettings.DEFAULT_LANGUAGE, true);

    public PlayerSession {
        credentials = credentials == null ? CompanionCredentials.EMPTY : credentials;
        language = language == null || language.isBlank()
                ? CompanionSettings.DEFAULT_LANGUAGE
                : language;
    }

    /** The English name of {@link #language}, which is what a prompt asks for. */
    public String speechLanguage() {
        return SpeechLanguage.byCode(language);
    }
}
