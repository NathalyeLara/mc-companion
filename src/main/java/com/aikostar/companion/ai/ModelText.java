package com.aikostar.companion.ai;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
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

    /** The tag names a reasoning model wraps its private working in. */
    private static final String THOUGHT_TAGS = "think|thinking|thought|reasoning|analysis|scratchpad";

    /** A whole thinking block, opened and closed. The common shape, and the cheapest to cut. */
    private static final Pattern THOUGHT_BLOCK = Pattern.compile(
            "(?is)<\\s*(" + THOUGHT_TAGS + ")\\s*>.*?<\\s*/\\s*\\1\\s*>");

    /**
     * A closing thought tag with no opening one, which is what a provider that trimmed the front of
     * the answer leaves behind: everything up to and including the tag was working, and the spoken
     * line is whatever follows it.
     */
    private static final Pattern DANGLING_CLOSE = Pattern.compile(
            "(?is)^.*<\\s*/\\s*(?:" + THOUGHT_TAGS + ")\\s*>");

    /**
     * An opening thought tag with no closing one, which is a model that ran out of room mid-thought:
     * everything from the tag on is working, and none of it was ever meant to be said out loud.
     */
    private static final Pattern DANGLING_OPEN = Pattern.compile(
            "(?is)<\\s*(?:" + THOUGHT_TAGS + ")\\s*>.*$");

    /** Bare channel markers of the harmony-style formats, e.g. {@code <|channel|>}. */
    private static final Pattern CHANNEL_MARKER = Pattern.compile("<\\|[^|>]{0,40}\\|>");

    /**
     * The last message marker of a harmony-style answer, after which the spoken text begins.
     *
     * <p>Cutting at the marker rather than only deleting the markers themselves is what keeps the
     * routing words out: the shape is {@code <|start|>assistant<|channel|>final<|message|>...}, so
     * stripping the tags alone leaves {@code assistant final} sitting in front of the line.
     */
    private static final Pattern MESSAGE_MARKER = Pattern.compile("(?is)^.*<\\|message\\|>");

    /**
     * One row of machinery: a short {@code key: value} line with nothing else on it.
     *
     * <p>The shape on its own is not proof — "Look at you: soaked through" is a row too — so the
     * value is held to no sentence punctuation and both halves to a handful of words, and what to
     * do about a match is left to the two callers below rather than decided here. Spoken lines are
     * sentences; these are fields.
     */
    private static final Pattern METADATA_ROW = Pattern.compile(
            "^[ \\t*_>#\\-]*(\\p{L}[\\p{L}\\p{N} _\\-]{0,30}?)[ \\t*_`\"']*[:：]"
                    + "[ \\t*_`\"']*([^.!?…\\n]{1,40}?)[ \\t*_`\"']*$");

    /** How many words either half of a {@link #METADATA_ROW} may hold and still read as a field. */
    private static final int MAX_ROW_WORDS = 5;

    /**
     * Words that mark a {@link #METADATA_ROW} key as the model's own scaffolding rather than
     * anything Jester would say.
     *
     * <p>Not exhaustive, and it does not need to be: this list is only half the defence. It is what
     * lets a preamble be cut off the front of a real line. A row whose key is not in it still gets
     * caught by {@link #isAllMetadata}, when the <em>whole</em> answer turns out to be rows — which
     * is the case that actually reached the owner's chat.
     */
    private static final Set<String> MACHINERY_KEYS = Set.of(
            "safety", "safe", "unsafe", "policy", "policies", "compliance", "moderation",
            "classification", "classifier", "category", "flag", "flagged", "verdict", "check",
            "analysis", "reasoning", "thought", "thinking", "channel", "final", "assistant",
            "system", "user", "role", "status", "confidence", "score", "rating", "note", "notes",
            "output", "response", "format", "instructions", "instruction", "language",
            "violation", "refusal", "allowed", "disallowed", "harm", "risk", "sensitive");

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
     * The answer with the model's private working pulled off it: thinking blocks, the half-blocks
     * left by a cut-off or truncated answer, and any bare channel markers.
     *
     * <p>Every model in the fallback chain reasons before it answers, and how much of that reaches
     * {@code content} is up to the provider rather than to us. The request asks for it to be left
     * out; this is what happens when it arrives anyway.
     */
    public static String stripThoughts(String raw) {
        String content = THOUGHT_BLOCK.matcher(raw).replaceAll(" ");

        // Order matters: a leftover close tag means the thinking ran up to it, so the tail is what
        // survives. Only then can a leftover open tag mean the thinking ran to the end.
        String afterClose = DANGLING_CLOSE.matcher(content).replaceFirst("");
        if (!afterClose.isBlank()) {
            content = afterClose;
        }
        String beforeOpen = DANGLING_OPEN.matcher(content).replaceFirst("");
        if (!beforeOpen.isBlank()) {
            content = beforeOpen;
        }

        String afterMessage = MESSAGE_MARKER.matcher(content).replaceFirst("");
        if (!afterMessage.isBlank()) {
            content = afterMessage;
        }

        return CHANNEL_MARKER.matcher(content).replaceAll(" ").trim();
    }

    /**
     * One whole model answer read as a single spoken line: working off, fences off, a stray label
     * off the front, machinery off the front, commentary off the back, whitespace collapsed.
     *
     * <p>This can now come back empty, where before it never did. An answer that is nothing but
     * the model's own scaffolding is not a line spoken badly, it is no line at all, and both
     * callers already treat an empty answer as a reason to stay quiet — which is the right outcome
     * for a companion that was never asked a question in the first place.
     */
    public static String spokenLine(String raw) {
        if (raw == null) {
            return "";
        }
        String content = stripThoughts(stripFences(raw));
        return speech(STRAY_LABEL.matcher(content).replaceFirst(""));
    }

    /**
     * A block read as words somebody says out loud: a machinery preamble dropped off the front,
     * and the empty string when what is left is not speech at all.
     *
     * <p>The two rules are deliberately different in how sure they need to be. Cutting a preamble
     * off the front of a real line is safe, so it is allowed on a guess — a key from
     * {@link #MACHINERY_KEYS}. Throwing an answer away entirely is not, so it takes the whole thing
     * being rows and no prose, which no line of dialogue has ever looked like.
     */
    public static String speech(String text) {
        if (text == null) {
            return "";
        }

        String body = dropMachineryPreamble(text);
        return isAllMetadata(body) ? "" : clean(body);
    }

    /**
     * Everything from the first line that is not the model's own scaffolding onwards.
     *
     * <p>Leading rows only. A row further down is either part of what is being said or the tail of
     * an answer that is entirely rows, and {@link #isAllMetadata} is what handles the latter.
     */
    private static String dropMachineryPreamble(String text) {
        String[] lines = text.split("\n", -1);
        int start = 0;
        while (start < lines.length) {
            String line = lines[start];
            if (!line.isBlank() && !isMachineryRow(line)) {
                break;
            }
            start++;
        }

        if (start == 0 || start >= lines.length) {
            return text;
        }
        return String.join("\n", java.util.Arrays.asList(lines).subList(start, lines.length));
    }

    /**
     * Whether the whole block is the model's machinery rather than anything anybody says.
     *
     * <p>Every line has to be a {@link #METADATA_ROW}, and then one of two things has to be true:
     * there are several of them, or the single one names machinery outright.
     *
     * <p>That second condition is doing real work. "One rule: never look down" is a row by shape —
     * a short key, a short value, no full stop — and it is also exactly the sort of thing Jester
     * says. One row alone is far more likely to be a line with a colon in it than a leaked field,
     * so a lone row is only thrown away when its key says what it is. Several rows in a column
     * never are: that is a form, and nobody speaks in forms.
     */
    private static boolean isAllMetadata(String text) {
        int rows = 0;
        boolean machinery = false;
        for (String line : text.split("\n")) {
            if (line.isBlank()) {
                continue;
            }
            if (metadataRow(line) == null) {
                return false;
            }
            rows++;
            machinery |= isMachineryRow(line);
        }
        return rows > 1 || (rows == 1 && machinery);
    }

    /** Whether a line is a metadata row whose key names part of the model's own machinery. */
    private static boolean isMachineryRow(String line) {
        String key = metadataRow(line);
        if (key == null) {
            return false;
        }
        for (String word : normaliseKey(key).split("[ _\\-]+")) {
            if (MACHINERY_KEYS.contains(word)) {
                return true;
            }
        }
        return false;
    }

    /** The key of the metadata row this line is, or null when the line is not one. */
    private static String metadataRow(String line) {
        Matcher row = METADATA_ROW.matcher(line.strip());
        if (!row.matches()) {
            return null;
        }
        return words(row.group(1)) <= MAX_ROW_WORDS && words(row.group(2)) <= MAX_ROW_WORDS
                ? row.group(1)
                : null;
    }

    /** How many words a half of a row holds. */
    private static int words(String text) {
        String trimmed = text.strip();
        return trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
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
