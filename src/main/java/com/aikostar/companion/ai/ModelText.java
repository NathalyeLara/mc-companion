package com.aikostar.companion.ai;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The small amount of tidying every model answer needs before it can be read.
 *
 * <p>Both parsers — {@link SpeechResponse} for the opening line and {@link CompanionReply} for the
 * reaction — face the same habits: the answer wrapped in a code fence, a line broken over two rows,
 * a bit of markdown around the words, an accent on a key that was asked for in plain ASCII. The
 * rules live here so the two never drift apart, and so a model quirk found against one of them is
 * fixed for both.
 */
public final class ModelText {
    /** Code-fence rows, which some models wrap the whole answer in. */
    private static final Pattern FENCE = Pattern.compile("(?m)^\\s*`{3,}.*$");

    /** Any run of whitespace, so a line broken over two rows arrives as one chat line. */
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    /** Combining marks left behind once a string is decomposed, i.e. the accents themselves. */
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");

    /** Decoration models like to wrap a line in, stripped off both ends. */
    private static final String DECORATION = "*_`\"'“”«»-–— \t";

    private ModelText() {
    }

    /** The answer with any code fences pulled off it. */
    public static String stripFences(String raw) {
        return FENCE.matcher(raw).replaceAll("").trim();
    }

    /** One chat line out of a section: whitespace collapsed, quotes and markdown pulled off. */
    public static String clean(String text) {
        String line = WHITESPACE.matcher(text).replaceAll(" ").trim();

        int start = 0;
        int end = line.length();
        while (start < end && DECORATION.indexOf(line.charAt(start)) >= 0) {
            start++;
        }
        while (end > start && DECORATION.indexOf(line.charAt(end - 1)) >= 0) {
            end--;
        }
        return line.substring(start, end);
    }

    /**
     * A key as written by the model reduced to the plain ASCII spelling the enums use:
     * {@code Confiança} and {@code CONFIANCA} both come back as {@code confianca}.
     */
    public static String normaliseKey(String key) {
        String decomposed = Normalizer.normalize(key.trim(), Normalizer.Form.NFD);
        return MARKS.matcher(decomposed).replaceAll("").toLowerCase(Locale.ROOT);
    }
}
