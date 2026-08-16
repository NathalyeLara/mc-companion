package com.aikostar.companion.ai;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One reactive line from the companion: what it says, plus the three replies the player could
 * give back, each under the tone the model wrote it as.
 *
 * <p>Phase 1 only ever speaks {@link #fala()} and throws the options away. They are asked for and
 * parsed anyway on purpose: by the time phase 2 puts them on screen, the output format, this
 * parser and the quality of the options themselves have already been proven against the real
 * model, instead of being debugged at the same time as the click-and-reply machinery.
 *
 * <p>Nothing here throws. A model that ignores the format entirely still gets its text through as
 * a plain spoken line, and one that writes the line but forgets an option gets through with the
 * options it did manage.
 */
public record SpeechResponse(String fala, Map<Tone, String> options) {
    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * A label followed by its separator, wherever it turns up. The shape is loose because the
     * model's formatting is: it writes {@code **FALA:**}, {@code RESPOSTA POSITIVA -}, an indented
     * label, or the line's text on the same row as the label, and all of those should still parse.
     */
    private static final Pattern LABEL = Pattern.compile(
            "(?<![\\p{L}\\p{N}])(FALA|RESPOSTA[ _\\-]*(POSITIVA|NEUTRA|NEGATIVA))"
                    + "[ \\t*_`\"']*[:：\\-–—]",
            Pattern.CASE_INSENSITIVE);

    public SpeechResponse {
        options = options.isEmpty()
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new EnumMap<>(options));
    }

    /** The fallback: everything the model said, spoken as-is, with nothing to answer it with. */
    public static SpeechResponse speechOnly(String fala) {
        return new SpeechResponse(fala, Collections.emptyMap());
    }

    /**
     * Reads the labelled format described in {@link MoodPrompt#speechFormat()}.
     *
     * <p>Labels are matched wherever they appear and each one takes everything up to the next
     * label as its text, rather than the layout being assumed — the alternative is a parser that
     * breaks the first time the model indents a label or bolds it.
     *
     * <p>No {@code FALA} label at all means the whole raw text becomes the spoken line and there
     * are no options. A missing or empty option is simply absent from the map: phase 1 does not
     * use them, and phase 2 gets to decide for itself what an incomplete set is worth.
     */
    public static SpeechResponse parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return speechOnly("");
        }

        String content = ModelText.stripFences(raw);
        List<Section> sections = split(content);

        String fala = null;
        Map<Tone, String> options = new EnumMap<>(Tone.class);
        for (Section section : sections) {
            if (section.text.isEmpty()) {
                continue;
            }
            if (section.tone == null) {
                fala = fala == null ? section.text : fala;
            } else {
                options.putIfAbsent(section.tone, section.text);
            }
        }

        if (fala == null) {
            LOGGER.warn("Model reply had no usable FALA, speaking it as-is: {}", raw);
            return speechOnly(clean(content));
        }

        return new SpeechResponse(fala, options);
    }

    /** Every label in the text, each carrying whatever was written between it and the next one. */
    private static List<Section> split(String content) {
        List<Section> sections = new ArrayList<>(4);
        Matcher matcher = LABEL.matcher(content);
        if (!matcher.find()) {
            return sections;
        }

        Tone tone = toneOf(matcher.group(1));
        int textStart = matcher.end();
        while (matcher.find()) {
            sections.add(new Section(tone, clean(content.substring(textStart, matcher.start()))));
            tone = toneOf(matcher.group(1));
            textStart = matcher.end();
        }
        sections.add(new Section(tone, clean(content.substring(textStart))));
        return sections;
    }

    /** The tone a matched label stands for, or null for {@code FALA}, which is the line itself. */
    private static Tone toneOf(String label) {
        String normalised = label.toUpperCase(Locale.ROOT).replaceAll("[ \\-]", "_");
        for (Tone tone : Tone.values()) {
            if (tone.getLabel().equals(normalised)) {
                return tone;
            }
        }
        return null;
    }

    /** One chat line out of a section: whitespace collapsed, quotes and markdown pulled off. */
    private static String clean(String text) {
        return ModelText.clean(text);
    }

    /** One label and its text, before it is known whether the parse as a whole worked out. */
    private record Section(Tone tone, String text) {
    }
}
