package com.aikostar.companion.credentials;

/**
 * One player's own OpenRouter credential: the key they pay with and the model they picked.
 *
 * <p>Deliberately free of any {@code net.minecraft.client} type. The file this lives in on disk is
 * the client's business ({@link com.aikostar.companion.client.config.CredentialsFile}), but the
 * value itself crosses to the server and sits in {@link CredentialStore}, so a dedicated server has
 * to be able to load this class.
 *
 * @param apiKey the player's OpenRouter key, never logged and never written to a world save
 * @param model  the model slug to call; blank falls back to {@link #DEFAULT_MODEL}
 */
public record CompanionCredentials(String apiKey, String model) {
    /** What the toml has shipped as the default model since before any of this existed. */
    public static final String DEFAULT_MODEL = "nvidia/nemotron-3-super-120b-a12b:free";

    /** Nothing configured: no key, and the default model waiting for one. */
    public static final CompanionCredentials EMPTY = new CompanionCredentials("", DEFAULT_MODEL);

    public CompanionCredentials {
        apiKey = apiKey == null ? "" : apiKey.trim();
        model = model == null || model.isBlank() ? DEFAULT_MODEL : model.trim();
    }

    /** Whether there is a key here worth trying at all. */
    public boolean hasKey() {
        return !apiKey.isBlank();
    }
}
