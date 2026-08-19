package com.aikostar.companion.ai;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Resolves which language the companion should speak in, from the language the owner's client
 * reports to the server.
 *
 * <p>Forge patches {@link ServerPlayer#getLanguage()} into vanilla, so the code ({@code pt_br},
 * {@code en_us}, …) arrives with the client settings packet — no packet and no client code of our
 * own. The mapping is deliberately small: it covers the languages people actually play in, and
 * anything unrecognised falls back to {@link #DEFAULT} rather than feeding the model a raw locale
 * code it would have to guess at.
 *
 * <p><b>Nothing calls {@link #of} right now, and that is not an oversight.</b> The companion writes
 * in {@code Config.speechLanguage}, fixed at {@link #DEFAULT}, because the written local pools are
 * English only and following the client would make it bilingual — a line in Portuguese, the next one
 * in English, for no reason the player could see. Translate the pools through
 * {@code assets/companion/lang/} and the option can point back here, one line of change. A config
 * option and a class left standing are worth more than the decision being unmakeable.
 */
public final class SpeechLanguage {
    /** What the companion speaks when the owner's language is unknown or unmapped. */
    public static final String DEFAULT = "English";

    /** Full locale codes whose language name depends on the region half. */
    private static final Map<String, String> BY_LOCALE = new HashMap<>();

    /** Language halves, used when the full code isn't listed above. */
    private static final Map<String, String> BY_LANGUAGE = new HashMap<>();

    static {
        BY_LOCALE.put("pt_br", "Brazilian Portuguese");
        BY_LOCALE.put("pt_pt", "European Portuguese");
        BY_LOCALE.put("es_mx", "Latin American Spanish");
        BY_LOCALE.put("es_ar", "Latin American Spanish");
        BY_LOCALE.put("zh_cn", "Simplified Chinese");
        BY_LOCALE.put("zh_tw", "Traditional Chinese");

        BY_LANGUAGE.put("en", DEFAULT);
        BY_LANGUAGE.put("pt", "Portuguese");
        BY_LANGUAGE.put("es", "Spanish");
        BY_LANGUAGE.put("fr", "French");
        BY_LANGUAGE.put("de", "German");
        BY_LANGUAGE.put("it", "Italian");
        BY_LANGUAGE.put("nl", "Dutch");
        BY_LANGUAGE.put("pl", "Polish");
        BY_LANGUAGE.put("ru", "Russian");
        BY_LANGUAGE.put("uk", "Ukrainian");
        BY_LANGUAGE.put("tr", "Turkish");
        BY_LANGUAGE.put("sv", "Swedish");
        BY_LANGUAGE.put("da", "Danish");
        BY_LANGUAGE.put("nb", "Norwegian");
        BY_LANGUAGE.put("no", "Norwegian");
        BY_LANGUAGE.put("fi", "Finnish");
        BY_LANGUAGE.put("cs", "Czech");
        BY_LANGUAGE.put("hu", "Hungarian");
        BY_LANGUAGE.put("ro", "Romanian");
        BY_LANGUAGE.put("el", "Greek");
        BY_LANGUAGE.put("ja", "Japanese");
        BY_LANGUAGE.put("ko", "Korean");
        BY_LANGUAGE.put("zh", "Chinese");
        BY_LANGUAGE.put("id", "Indonesian");
        BY_LANGUAGE.put("vi", "Vietnamese");
        BY_LANGUAGE.put("th", "Thai");
        BY_LANGUAGE.put("ar", "Arabic");
        BY_LANGUAGE.put("he", "Hebrew");
        BY_LANGUAGE.put("hi", "Hindi");
    }

    private SpeechLanguage() {
    }

    /** The language {@code owner}'s client is set to, or {@link #DEFAULT} when there is no owner. */
    public static String of(ServerPlayer owner) {
        return owner == null ? DEFAULT : byCode(owner.getLanguage());
    }

    /**
     * The English name of the language a Minecraft locale code stands for, or {@link #DEFAULT}
     * for anything unmapped. Accepts both {@code pt_br} and {@code pt-BR} spellings.
     */
    public static String byCode(String code) {
        if (code == null || code.isBlank()) {
            return DEFAULT;
        }

        String normalised = code.trim().toLowerCase(Locale.ROOT).replace('-', '_');
        String named = BY_LOCALE.get(normalised);
        if (named != null) {
            return named;
        }

        int separator = normalised.indexOf('_');
        String language = separator < 0 ? normalised : normalised.substring(0, separator);
        return BY_LANGUAGE.getOrDefault(language, DEFAULT);
    }
}
