package com.aikostar.companion.qna;

import com.aikostar.companion.Companion;
import com.aikostar.companion.bond.BondTier;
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
 * <p>Server side. The screen never reads this class; it only sends an id.
 */
public final class QnaPools extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Subdirectory under {@code data/<namespace>/} that holds one file per question. */
    private static final String DIRECTORY = "qna";

    /** Name of the entry holding the generic insistence pool, which has a chain and no tiers. */
    public static final String GENERIC = "_generic";

    private static final Gson GSON = new Gson();

    /**
     * The loaded entries, keyed by question id plus {@link #GENERIC}.
     *
     * <p>Replaced wholesale on reload rather than mutated, so a lookup racing a {@code /reload}
     * sees the old map or the new one and never a half-built one. Volatile because the reload
     * pipeline hands the result over from its own thread.
     */
    private static volatile Map<String, QnaEntry> entries = Map.of();

    public QnaPools() {
        super(GSON, DIRECTORY);
    }

    /**
     * The entry for {@code id}, or {@code null} when nothing is loaded under that name.
     *
     * <p>Null is a legitimate answer and not an error to report here: the caller took the id from
     * a client packet, and the one place that knows which question was asked does the logging.
     */
    public static QnaEntry entry(String id) {
        return entries.get(id);
    }

    /** The entry for {@code question}, or {@code null} when its file is missing or was rejected. */
    public static QnaEntry entry(QnaQuestion question) {
        return entry(question.getId());
    }

    /**
     * The generic insistence pool's lines, or nothing when {@code _generic.json} is missing.
     *
     * <p>Empty means the fall-through at the end of a chain has nothing to say, which is silence —
     * the same outcome as an unknown question, and for the same reason.
     */
    public static List<String> generic() {
        QnaEntry entry = entry(GENERIC);
        return entry == null ? List.of() : entry.chain();
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        // Starting from what is already loaded is what "a broken file changes nothing" means: a
        // file that failed to parse simply is not in `files`, so the old entry survives untouched.
        Map<String, QnaEntry> loaded = new HashMap<>(entries);
        int replaced = 0;

        for (Map.Entry<ResourceLocation, JsonElement> file : files.entrySet()) {
            ResourceLocation id = file.getKey();
            String name = name(id);
            QnaEntry entry;
            try {
                entry = parse(file.getValue());
            } catch (RuntimeException e) {
                LOGGER.warn("Q&A entry '{}' is malformed ({}) - keeping the entry already loaded",
                        id, e.getMessage());
                continue;
            }

            if (GENERIC.equals(name)) {
                if (entry.chain().isEmpty()) {
                    LOGGER.warn("Q&A entry '{}' has no usable chain - keeping the entry already loaded", id);
                    continue;
                }
            } else if (!entry.hasEveryTier()) {
                LOGGER.warn("Q&A entry '{}' is missing lines in at least one tier - keeping the entry already loaded",
                        id);
                continue;
            }

            loaded.put(name, entry);
            replaced++;
        }

        entries = Map.copyOf(loaded);
        LOGGER.info("Loaded {} Q&A entries ({} of {} files accepted)", entries.size(), replaced, files.size());
        reportMissing();
    }

    /**
     * Names in the log every question of the enum with nothing loaded behind it, and the generic
     * pool if it too is absent.
     *
     * <p>This is the only symptom a mistyped id produces. Without it the question just answers
     * nothing, and the log says at most "unknown pool" from somewhere far away from the cause.
     */
    private static void reportMissing() {
        List<String> missing = new ArrayList<>();
        for (QnaQuestion question : QnaQuestion.values()) {
            if (!entries.containsKey(question.getId())) {
                missing.add(question.getId());
            }
        }
        if (!missing.isEmpty()) {
            LOGGER.warn("No Q&A file loaded for {} question(s): {} - those questions will stay silent",
                    missing.size(), String.join(", ", missing));
        }
        if (!entries.containsKey(GENERIC)) {
            LOGGER.warn("No '{}' Q&A file loaded - a chain that runs out will have nothing to fall back on",
                    GENERIC);
        }
    }

    /**
     * The name an entry is asked for by.
     *
     * <p>Our own files drop the namespace, so the id in the packet is {@code i_love_you} rather
     * than {@code companion:i_love_you}. A file from anywhere else keeps its namespace, which costs
     * nothing and means another mod's {@code qna/hello.json} cannot quietly take over ours -
     * overriding an entry is a thing datapacks do by filename, in our namespace, on purpose.
     */
    private static String name(ResourceLocation id) {
        return Companion.MOD_ID.equals(id.getNamespace()) ? id.getPath() : id.toString();
    }

    /**
     * One file's worth of answers.
     *
     * <p>{@code tiers} is optional at this level even though every question needs it, because
     * {@code _generic} legitimately has none; {@link #apply} is where the two shapes are told apart
     * and the wrong one is refused. Unknown keys are ignored on purpose - {@code comment} is only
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

        return new QnaEntry(Map.copyOf(tiers), array(object, "chain"), array(object, "chain_high_bond"));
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
