package com.aikostar.companion.ai;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The small amount of tidying every model answer needs before it can be read.
 *
 * <p>Both readers — {@link #spokenLine} for the opening line and {@link CompanionReply} for the
 * reaction — face the same habits: the answer wrapped in a code fence, a line broken over two rows,
 * a bit of markdown around the words, an accent on a key that was asked for in plain ASCII. The
 * rules live here so the two never drift apart, and so a model quirk found against one of them is
 * fixed for both.
 */
public final class ModelText {
    /**
     * A label the opening line is no longer asked for but still occasionally arrives under, matched
     * only at the very start of the answer.
     *
     * <p>{@code FALA} is what the format used to ask for, and a model that has seen enough of that
     * shape writes it out of habit. Anchoring to the start is what keeps it safe: a line that
     * happens to contain the word later on is somebody speaking, not a label.
     */
    private static final Pattern STRAY_LABEL = Pattern.compile(
            "^[ \\t*_`\"']*(FALA|SPEECH|LINE)[ \\t*_`\"']*[:：\\-–—]",
            Pattern.CASE_INSENSITIVE);
    /** Code-fence rows, which some models wrap the whole answer in. */
    private static final Pattern FENCE = Pattern.compile("(?m)^\\s*`{3,}.*$");

    /** Any run of whitespace, so a line broken over two rows arrives as one chat line. */
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    /** Combining marks left behind once a string is decomposed, i.e. the accents themselves. */
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");

    /** Decoration models like to wrap a line in, stripped off both ends. */
    private static final String DECORATION = "*_`\"'“”«»-–— \t";

    /**
     * A rule drawn between the answer and whatever the model wanted to add about it.
     *
     * <p>Anchored to a whole row of its own, and that is the whole care taken here: {@code ---} is
     * also how a model writes a dash, so "it's a gift --- you can't refuse it" would lose half its
     * sentence to a looser pattern. A run of dashes alone on a line is never punctuation.
     */
    private static final Pattern DIVIDER = Pattern.compile("(?m)^[ \\t]*[-–—_=*]{3,}[ \\t]*$");

    /**
     * A note tacked onto the end of a finished line: a bracketed aside that starts after the
     * sentence has already closed. The sentence terminator is what makes it safe to cut — an aside
     * hanging off the end of a full stop is the model talking about the line, whereas a bracket
     * that opens mid-sentence is part of what is being said.
     *
     * <p>A dash run is allowed to sit between the two, which is what catches the note that was
     * written inline rather than under a rule of its own.
     */
    private static final Pattern TRAILING_NOTE = Pattern.compile(
            "(?<=[.!?…\"'”)\\]])[\\s\\-–—_=*]*[(\\[][^()\\[\\]]*[)\\]]\\s*$");

    private ModelText() {
    }

    /** The answer with any code fences pulled off it. */
    public static String stripFences(String raw) {
        return FENCE.matcher(raw).replaceAll("").trim();
    }

    /**
     * One whole model answer read as a single spoken line: fences off, a stray label off the front,
     * commentary off the back, whitespace collapsed.
     *
     * <p>Nothing here can fail. The opening call asks for bare text, so whatever comes back is what
     * the companion says — there is no structure left to half-parse, and an answer that ignored
     * every formatting rule still reaches the player as a line rather than as silence.
     */
    public static String spokenLine(String raw) {
        if (raw == null) {
            return "";
        }
        String content = STRAY_LABEL.matcher(stripFences(raw)).replaceFirst("");
        return clean(content);
    }

    /**
     * One chat line out of a section: the model's own commentary cut off the end, whitespace
     * collapsed, quotes and markdown pulled off.
     *
     * <p>The commentary is cut first, while the line breaks are still there to read. It has to be
     * cut somewhere, and the last option is where it lands: every other section ends at the next
     * label, but the final one runs to the end of the answer, so anything the model adds after it
     * has finished — a divider and a note explaining how well it followed the brief — is glued
     * onto the last thing the player is offered to say.
     */
    public static String clean(String text) {
        String line = WHITESPACE.matcher(trimCommentary(text)).replaceAll(" ").trim();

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
     * Everything the model wrote after it had finished the line, cut off.
     *
     * <p>Two shapes, because they turn up together and apart: a divider, after which nothing is
     * spoken, and a note in brackets hanging off the end of a closed sentence. Both are only ever
     * cut when something survives them — an answer that is <em>entirely</em> a parenthetical is a
     * model that formatted its only line oddly, and half a line is better than none.
     */
    private static String trimCommentary(String text) {
        String trimmed = text;

        Matcher divider = DIVIDER.matcher(trimmed);
        if (divider.find() && !trimmed.substring(0, divider.start()).isBlank()) {
            trimmed = trimmed.substring(0, divider.start());
        }

        String withoutNote = TRAILING_NOTE.matcher(trimmed).replaceFirst("");
        return withoutNote.isBlank() ? trimmed : withoutNote;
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
