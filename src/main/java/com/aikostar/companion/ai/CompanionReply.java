package com.aikostar.companion.ai;

import com.aikostar.companion.Config;
import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One parsed reply from the language model: what the companion says out loud, plus how the
 * exchange moved its social mood axes.
 *
 * <p>The deltas are already clamped to the configured per-reply limit and only ever contain
 * {@linkplain MoodAxis#isSocial() social} axes, so {@link #applyTo(MoodState)} can trust them.
 */
public record CompanionReply(String speech, Map<MoodAxis, Float> deltas) {
    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * The two labels of the reaction format, matched as loosely as {@link SpeechResponse}'s are and
     * for the same reason: the model bolds them, indents them, or writes the text on the same row.
     */
    private static final Pattern LABEL = Pattern.compile(
            "(?<![\\p{L}\\p{N}])(FALA|DELTAS)[ \\t*_`\"']*[:：\\-–—]",
            Pattern.CASE_INSENSITIVE);

    /** One line of the deltas block: a name, a separator, and a signed number. */
    private static final Pattern DELTA = Pattern.compile(
            "(?m)^[ \\t*_+\\-]*(\\p{L}[\\p{L} _]*?)[ \\t*_`\"']*[:=][ \\t*_`\"']*([+\\-]?\\d+(?:[.,]\\d+)?)");

    public CompanionReply {
        deltas = deltas.isEmpty()
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new EnumMap<>(deltas));
    }

    /** A reply that moves nothing — the fallback whenever the structured part can't be trusted. */
    public static CompanionReply speechOnly(String speech) {
        return new CompanionReply(speech, Collections.emptyMap());
    }

    /**
     * Reads the reaction format described in {@link MoodPrompt#reactionFormat()}: the spoken line
     * under {@code FALA}, then one {@code axis: value} row per social axis under {@code DELTAS}.
     *
     * <p>Nothing here throws, and every way of half-failing lands on the same side: the player
     * hears the line. A missing or unreadable {@code DELTAS} block costs the mood change and
     * nothing else, an unknown axis is skipped rather than failing the block around it, and an
     * answer that ignores the format entirely is spoken raw with the mood left where it was.
     *
     * <p>Losing deltas in silence is the accepted cost of letting the model judge the exchange
     * instead of reading a fixed table off the tone the player clicked.
     */
    public static CompanionReply parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return speechOnly("");
        }

        String content = ModelText.stripThoughts(ModelText.stripFences(raw));
        Matcher label = LABEL.matcher(content);

        String speech = null;
        String deltas = null;
        int falaStart = -1;
        int deltasStart = -1;
        while (label.find()) {
            boolean isFala = "FALA".equalsIgnoreCase(label.group(1));
            if (isFala && falaStart < 0) {
                falaStart = label.end();
            } else if (!isFala && deltasStart < 0) {
                deltasStart = label.end();
            }
        }

        if (falaStart >= 0) {
            int end = deltasStart > falaStart ? lineStartBefore(content, deltasStart) : content.length();
            speech = ModelText.speech(content.substring(falaStart, end));
        }
        if (deltasStart >= 0) {
            deltas = content.substring(deltasStart);
        }

        if (speech == null || speech.isEmpty()) {
            // Everything up to the deltas block, so a missing FALA label never makes the companion
            // read its own mood numbers out loud.
            String spoken = ModelText.speech(deltasStart < 0
                    ? content
                    : content.substring(0, lineStartBefore(content, deltasStart)));
            if (spoken.isEmpty()) {
                // Not a line the format broke — a line that was never there. What comes back on
                // this path is the model's own machinery, and the caller stays silent on an empty
                // reply, which is the only honest thing to put in the owner's chat instead.
                LOGGER.warn("Model reaction had nothing anybody could say, staying silent: {}", raw);
                return speechOnly("");
            }
            LOGGER.warn("Model reaction had no usable FALA, speaking it as-is: {}", raw);
            return speechOnly(spoken);
        }

        return new CompanionReply(speech, readDeltas(deltas));
    }

    /**
     * Where the line holding {@code index} begins, so the {@code DELTAS} label itself is not left
     * hanging off the end of the spoken line.
     */
    private static int lineStartBefore(String content, int index) {
        int newline = content.lastIndexOf('\n', Math.max(0, index - 1));
        return newline < 0 ? 0 : newline;
    }

    /**
     * The social-axis deltas out of the block, each clamped to {@link Config#aiDeltaClamp} before
     * it goes anywhere near the mood — whatever the model asked for, it does not get to move an
     * axis further than the config allows.
     *
     * <p>Axes the model may not write (fear, anxiety, boredom, curiosity and relationship), names
     * that stand for no axis at all, and plain zeroes are all dropped without complaint.
     */
    private static Map<MoodAxis, Float> readDeltas(String block) {
        Map<MoodAxis, Float> parsed = new EnumMap<>(MoodAxis.class);
        if (block == null) {
            return parsed;
        }

        float limit = (float) Config.aiDeltaClamp;
        Matcher row = DELTA.matcher(block);
        while (row.find()) {
            MoodAxis axis = axisOf(row.group(1));
            if (axis == null || !axis.isSocial()) {
                LOGGER.debug("Ignoring delta for axis the model may not write: {}", row.group(1));
                continue;
            }

            float delta;
            try {
                delta = Float.parseFloat(row.group(2).replace(',', '.'));
            } catch (NumberFormatException e) {
                LOGGER.debug("Ignoring unreadable delta for {}: {}", row.group(1), row.group(2));
                continue;
            }

            if (!Float.isFinite(delta) || delta == 0.0F) {
                continue;
            }
            parsed.putIfAbsent(axis, Math.max(-limit, Math.min(limit, delta)));
        }
        return parsed;
    }

    /**
     * The axis a written name stands for, or null for one that stands for none. Both spellings the
     * model has seen are accepted: the key it was asked for ({@code afeto}) and the English name it
     * read the current mood under ({@code affection}), accents and case aside.
     */
    private static MoodAxis axisOf(String name) {
        String normalised = ModelText.normaliseKey(name);
        for (MoodAxis axis : MoodAxis.values()) {
            if (axis.getKey().equals(normalised) || axis.getPromptName().equals(normalised)) {
                return axis;
            }
        }
        return null;
    }

    /** Adds every delta to {@code mood}. Each axis stays clamped to 0-100 by {@link MoodState}. */
    public void applyTo(MoodState mood) {
        for (Map.Entry<MoodAxis, Float> entry : this.deltas.entrySet()) {
            mood.add(entry.getKey(), entry.getValue());
        }
    }
}
