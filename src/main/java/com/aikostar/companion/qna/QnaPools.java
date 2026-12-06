package com.aikostar.companion.qna;

import com.aikostar.companion.Companion;
import com.aikostar.companion.bond.BondTier;
import com.aikostar.companion.credentials.CompanionSettings;
import com.aikostar.companion.personality.Personality;
import com.aikostar.companion.personality.PersonalityPools;
import com.aikostar.companion.personality.PersonalityPools.Location;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.slf4j.Logger;

/**
 * Every answer the Q&amp;A menu can give, loaded out of {@code data/companion/qna} as a datapack.
 *
 * <p>Same posture as {@link com.aikostar.companion.speech.SpeechPools}, for the same reason: these
 * files are hand-edited by a person tuning the Jester's voice by ear, so they will occasionally be
 * broken and that must not become the player's problem. A file with bad JSON never reaches
 * {@link #apply} — the vanilla scan logs it and drops it — and an entry that arrives malformed is
 * warned about and <b>leaves in place whatever was already loaded</b>. A {@code /reload} can only
 * improve on what is loaded, never take it away, and a question with no entry asked for at runtime
 * is silence rather than an exception thrown out of a packet handler.
 *
 * <p>The one thing added on top of that posture is the roll call at the end of {@link #apply}: any
 * {@link QnaQuestion} with no file loaded is named in the log. A typo in an id — in the enum or in
 * a filename — produces no other symptom at all, and without the warning it is simply a question
 * that silently does nothing.
 *
 * <p>Translations follow the same convention as the speech pools: {@code qna/hello.json} is the
 * English answer and {@code qna/pt_br/hello.json} the Portuguese one, a language with no file for a
 * question answers in English rather than staying silent, and the roll call runs once per language
 * so a half-finished translation is named in the log instead of hiding behind the fallback.
 *
 * <p>Personalities follow the speech pools' layout too: {@code qna/shy/hello.json} and
 * {@code qna/shy/pt_br/hello.json}, the root being the Debochado. What a personality lacks is
 * reported by {@link PersonalityPools}, not by the roll call here, which covers the Debochado.
 *
 * <p>Server side. The screen never reads this class; it only sends an id.
 */
public final class QnaPools extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Subdirectory under {@code data/<namespace>/} that holds one file per question. */
    private static final String DIRECTORY = PersonalityPools.QNA;

    /** Name of the entry holding the generic insistence pool, which has a chain and no tiers. */
    public static final String GENERIC = "_generic";

    private static final Gson GSON = new Gson();

    /**
     * The loaded entries, keyed by personality, language and id, the id being a question's plus
     * {@link #GENERIC}.
     *
     * <p>Replaced wholesale on reload rather than mutated, so a lookup racing a {@code /reload}
     * sees the old map or the new one and never a half-built one. Volatile because the reload
     * pipeline hands the result over from its own thread.
     */
    private static volatile Map<Location, QnaEntry> entries = Map.of();

    public QnaPools() {
        super(GSON, DIRECTORY);
    }

    /** The Debochado's English entry for {@code id}. The shortcut for a caller with nothing to ask. */
    public static QnaEntry entry(String id) {
        return entry(Personality.DEFAULT, CompanionSettings.DEFAULT_LANGUAGE, id);
    }

    /**
     * The entry for {@code id} for {@code personality} in {@code language}, in the fallback order
     * of {@link PersonalityPools#fallbacks}, and {@code null} when none is loaded.
     *
     * <p>Null is a legitimate answer and not an error to report here: the caller took the id from
     * a client packet, and the one place that knows which question was asked does the logging. The
     * fallback is silent for the reason the speech pools' is — a question translated tomorrow
     * should answer in English today, not with nothing.
     */
    public static QnaEntry entry(Personality personality, String language, String id) {
        Map<Location, QnaEntry> loaded = entries;
        for (Location location : PersonalityPools.fallbacks(personality, language, id)) {
            QnaEntry entry = loaded.get(location);
            if (entry != null) {
                return entry;
            }
        }
        return null;
    }

    /** The Debochado's English entry for {@code question}, or {@code null} when it is missing. */
    public static QnaEntry entry(QnaQuestion question) {
        return entry(question.getId());
    }

    /** The entry for {@code question} for {@code personality} in {@code language}, with fallbacks. */
    public static QnaEntry entry(Personality personality, String language, QnaQuestion question) {
        return entry(personality, language, question.getId());
    }

    /**
     * The Debochado's generic insistence pool in English, or nothing when {@code _generic.json} is
     * missing.
     */
    public static List<String> generic() {
        return generic(Personality.DEFAULT, CompanionSettings.DEFAULT_LANGUAGE);
    }

    /**
     * The generic insistence pool's lines for {@code personality} in {@code language}, with the
     * usual fallbacks, or nothing when none is loaded.
     *
     * <p>Empty means the fall-through at the end of a chain has nothing to say, which is silence —
     * the same outcome as an unknown question, and for the same reason.
     */
    public static List<String> generic(Personality personality, String language) {
        QnaEntry entry = entry(personality, language, GENERIC);
        return entry == null ? List.of() : entry.chain();
    }

    /** Every location something is loaded at. For {@link PersonalityPools}'s completeness check. */
    public static Set<Location> locations() {
        return entries.keySet();
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        // Starting from what is already loaded is what "a broken file changes nothing" means: a
        // file that failed to parse simply is not in `files`, so the old entry survives untouched.
        Map<Location, QnaEntry> loaded = new HashMap<>(entries);
        int replaced = 0;

        for (Map.Entry<ResourceLocation, JsonElement> file : files.entrySet()) {
            ResourceLocation id = file.getKey();
            Location location = locate(id);
            QnaEntry entry;
            try {
                entry = parse(file.getValue());
            } catch (RuntimeException e) {
                LOGGER.warn("Q&A entry '{}' is malformed ({}) — keeping the entry already loaded",
                        id, e.getMessage());
                continue;
            }

            if (GENERIC.equals(location.name())) {
                if (entry.chain().isEmpty()) {
                    LOGGER.warn("Q&A entry '{}' has no usable chain — keeping the entry already loaded", id);
                    continue;
                }
            } else if (!entry.hasEveryTier()) {
                LOGGER.warn("Q&A entry '{}' is missing lines in at least one tier — keeping the entry already loaded",
                        id);
                continue;
            }

            loaded.put(location, entry);
            replaced++;
        }

        entries = Map.copyOf(loaded);
        LOGGER.info("Loaded {} Q&A entries ({} of {} files accepted)", entries.size(), replaced, files.size());
        for (String language : languages()) {
            reportMissing(language);
        }
        PersonalityPools.qnaReloaded();
    }

    /**
     * Every language the Debochado has something loaded in, English always among them.
     *
     * <p>Only these are rolled call: warning about the Klingon that nobody started translating
     * would be noise, while a language one single file arrived in is exactly the half-finished
     * translation worth naming.
     */
    private static Set<String> languages() {
        Set<String> languages = new TreeSet<>();
        languages.add(CompanionSettings.DEFAULT_LANGUAGE);
        for (Location location : entries.keySet()) {
            if (location.personality() == Personality.DEFAULT) {
                languages.add(location.language());
            }
        }
        return languages;
    }

    /**
     * Names in the log every question of the enum with nothing loaded behind it for the Debochado,
     * and the generic pool if it too is absent.
     *
     * <p>This is the only symptom a mistyped id produces. Without it the question just answers
     * nothing, and the log says at most "unknown pool" from somewhere far away from the cause.
     *
     * <p>Run once per language, because a missing translation has an even quieter symptom than a
     * missing English file: the fallback answers in English and nothing looks wrong at all. The
     * wording says which of the two happened.
     *
     * @param language the language whose files are being counted
     */
    private static void reportMissing(String language) {
        boolean translation = !CompanionSettings.DEFAULT_LANGUAGE.equals(language);
        List<String> missing = new ArrayList<>();
        for (QnaQuestion question : QnaQuestion.values()) {
            if (!entries.containsKey(new Location(Personality.DEFAULT, language, question.getId()))) {
                missing.add(question.getId());
            }
        }
        if (!missing.isEmpty()) {
            LOGGER.warn("No {} Q&A file loaded for {} question(s): {} — those questions will {}",
                    language, missing.size(), String.join(", ", missing),
                    translation ? "answer in English" : "stay silent");
        }
        if (!entries.containsKey(new Location(Personality.DEFAULT, language, GENERIC))) {
            LOGGER.warn("No {} '{}' Q&A file loaded — a chain that runs out will {}",
                    language, GENERIC,
                    translation ? "fall back on the English pool" : "have nothing to fall back on");
        }
    }

    /**
     * Where an entry is stored: its personality, its language and the name it is asked for by.
     *
     * <p>Our own files drop the namespace, so the id in the packet is {@code i_love_you} rather
     * than {@code companion:i_love_you}, and leading {@code shy/} and {@code pt_br/} segments are
     * read as personality and language. A file from anywhere else keeps its namespace and is filed
     * under the Debochado in English whole, subfolders and all: the convention is ours, and another
     * mod's subfolder means whatever that mod decided it means. It also means another mod's
     * {@code qna/hello.json} cannot quietly take over ours — overriding an entry is a thing
     * datapacks do by filename, in our namespace, on purpose.
     */
    private static Location locate(ResourceLocation id) {
        if (!Companion.MOD_ID.equals(id.getNamespace())) {
            return PersonalityPools.foreign(id.toString());
        }
        return PersonalityPools.locate(id.getPath());
    }

    /**
     * One file's worth of answers.
     *
     * <p>{@code tiers} is optional at this level even though every question needs it, because
     * {@code _generic} legitimately has none; {@link #apply} is where the two shapes are told apart
     * and the wrong one is refused. Unknown keys are ignored on purpose — {@code comment} is only
     * the one we happen to write.
     *
     * @throws com.google.gson.JsonSyntaxException if the file is not an object of the right shape
     */
    private static QnaEntry parse(JsonElement json) {
        JsonObject object = GsonHelper.convertToJsonObject(json, "Q&A entry");

        Map<BondTier, List<String>> tiers = new EnumMap<>(BondTier.class);
        if (object.has("tiers")) {
            JsonObject block = GsonHelper.getAsJsonObject(object, "tiers");
            for (BondTier tier : BondTier.values()) {
                if (block.has(tier.getKey())) {
                    tiers.put(tier, lines(GsonHelper.getAsJsonArray(block, tier.getKey())));
                }
            }
        }

        return new QnaEntry(Map.copyOf(tiers), array(object, "chain"), array(object, "chain_high_bond"),
                array(object, "chain_max_bond"));
    }

    /** The lines of an optional top-level array, or nothing when the key is absent. */
    private static List<String> array(JsonObject object, String key) {
        return object.has(key) ? lines(GsonHelper.getAsJsonArray(object, key)) : List.of();
    }

    /**
     * The usable lines of one array.
     *
     * <p>Skips blanks and non-strings one by one instead of rejecting the whole file: a trailing
     * empty string left behind while editing should cost that line, not the other seventy-five.
     */
    private static List<String> lines(JsonArray array) {
        List<String> lines = new ArrayList<>(array.size());
        for (JsonElement element : array) {
            if (!GsonHelper.isStringValue(element)) {
                LOGGER.warn("Ignoring a Q&A line that is not a string: {}", element);
                continue;
            }
            String line = element.getAsString().trim();
            if (line.isEmpty()) {
                continue;
            }
            lines.add(line);
        }
        return List.copyOf(lines);
    }
}
