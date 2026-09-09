package com.aikostar.companion.speech;

import com.aikostar.companion.Companion;
import com.aikostar.companion.credentials.CompanionSettings;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.slf4j.Logger;

/**
 * Every written line the companion owns, loaded out of {@code data/companion/speech} as a datapack.
 *
 * <p>The lines are a datapack and not a constant in Java for one reason: there are around three
 * hundred of them, and no amount of reading them on the page tells you whether they land. They get
 * tuned by ear — hear one in the game, decide it is a beat too long, change it, hear it again.
 * Behind a rebuild that loop costs minutes and nobody runs it; behind {@code /reload} it costs
 * seconds and the world stays open. Shipping them in the jar as defaults and letting a world's own
 * datapack override them falls out of the same choice for free.
 *
 * <p>Which means a human hand-edits these files, so this class assumes they will occasionally be
 * broken and refuses to make that the player's problem. A file with bad JSON never reaches
 * {@link #apply} at all — the vanilla scan logs it and drops it — and a pool that arrives empty or
 * malformed is warned about and left at whatever it held before. A reload can therefore only
 * improve on what is loaded, never take it away, and an unknown pool asked for at runtime is
 * {@link List#of() nothing to say} rather than an exception thrown out of a mob's tick.
 *
 * <p>The file schema is an object, not a bare array, so that a line list can carry notes to the
 * person editing it:
 *
 * <pre>{@code
 * { "comment": "Bored — pure absurdity.", "lines": ["Birds are just fish with legs."] }
 * }</pre>
 *
 * <p>Unknown keys are ignored on purpose; {@code comment} is only the one we happen to write.
 *
 * <p><b>Translations live in a subfolder named after the language.</b> {@code speech/neutral.json}
 * is the English pool and {@code speech/pt_br/neutral.json} is the same pool in Portuguese; the
 * vanilla scan already walks subdirectories, so the only thing added here is reading that first
 * path segment as a language rather than as part of the pool's name. A language with no file for a
 * pool falls back to English at lookup time instead of at load time, so translating one pool at a
 * time is a working state and not a half-broken one.
 */
public final class SpeechPools extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Subdirectory under {@code data/<namespace>/} that holds one file per pool. */
    private static final String DIRECTORY = "speech";

    /**
     * What separates the language from the pool name in a key. A colon cannot appear in either
     * half — {@link ResourceLocation} forbids it in a path, and a namespaced key only ever carries
     * the default language in front of it — so the first one is always the split point.
     */
    private static final char SEPARATOR = ':';

    private static final Gson GSON = new Gson();

    /**
     * The loaded pools, keyed by {@code language + ':' + name}.
     *
     * <p>One flat map rather than a map of maps: the key is only ever built in one place
     * ({@link #key}) and the fallback to English is a second lookup either way, so nesting would
     * buy nothing but a second {@code getOrDefault} to get wrong.
     *
     * <p>Replaced wholesale on reload rather than mutated, so a lookup racing a {@code /reload}
     * sees the old map or the new one and never a half-built one. Volatile because the reload
     * pipeline hands the result over from its own thread.
     */
    private static volatile Map<String, List<String>> pools = Map.of();

    public SpeechPools() {
        super(GSON, DIRECTORY);
    }

    /**
     * The lines of {@code pool} in English.
     *
     * <p>The shortcut for the callers that have no player in hand to ask a language of — the debug
     * readout, chiefly. Anything said to a player goes through
     * {@link #lines(String, String) lines(language, pool)}.
     */
    public static List<String> lines(String pool) {
        return lines(CompanionSettings.DEFAULT_LANGUAGE, pool);
    }

    /**
     * The lines of {@code pool} in {@code language}, falling back to the English ones when that
     * language has no file for this pool, and an empty list if neither exists.
     *
     * <p>The fallback is silent on purpose. A translation arrives one file at a time, and a player
     * reading Portuguese should hear an English line rather than nothing at all while the rest is
     * being written — the same instinct as "a malformed file keeps what was already loaded".
     *
     * <p>An empty list is a legitimate answer, not an error to report here: the caller is a trigger
     * that fired, and a trigger with nothing to say stays quiet. {@link LocalSpeech} does the
     * logging, once, where it also knows which trigger asked.
     */
    public static List<String> lines(String language, String pool) {
        List<String> translated = pools.get(key(language, pool));
        if (translated != null) {
            return translated;
        }
        return pools.getOrDefault(key(CompanionSettings.DEFAULT_LANGUAGE, pool), List.of());
    }

    /**
     * Every pool name currently loaded, sorted, whatever language it was loaded in. For the debug
     * command's tab-completion, which asks for a pool by name and never by language.
     */
    public static Set<String> names() {
        Set<String> names = new TreeSet<>();
        for (String key : pools.keySet()) {
            names.add(key.substring(key.indexOf(SEPARATOR) + 1));
        }
        return names;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        // Starting from what is already loaded is what "a broken file changes nothing" means: a
        // file that failed to parse simply is not in `files`, so the old lines survive untouched.
        Map<String, List<String>> loaded = new HashMap<>(pools);
        int replaced = 0;

        for (Map.Entry<ResourceLocation, JsonElement> file : files.entrySet()) {
            ResourceLocation id = file.getKey();
            String pool = key(id);
            List<String> lines;
            try {
                lines = parse(file.getValue());
            } catch (RuntimeException e) {
                LOGGER.warn("Speech pool '{}' is malformed ({}) — keeping the lines already loaded",
                        id, e.getMessage());
                continue;
            }

            if (lines.isEmpty()) {
                LOGGER.warn("Speech pool '{}' has no usable lines — keeping the lines already loaded", id);
                continue;
            }

            loaded.put(pool, List.copyOf(lines));
            replaced++;
        }

        pools = Map.copyOf(loaded);
        LOGGER.info("Loaded {} speech pools ({} of {} files accepted) — {}",
                pools.size(), replaced, files.size(), rollCall());
    }

    /**
     * How many pools each language ended up with, as {@code en_us 31, pt_br 4}.
     *
     * <p>Worth the line in the log because the failure mode of a translation is invisible
     * otherwise: a folder named wrong, or a pack that shipped without its {@code pt_br} half,
     * produces a companion that speaks perfectly good English and no complaint anywhere.
     */
    private static String rollCall() {
        Map<String, Integer> counts = new TreeMap<>();
        for (String key : pools.keySet()) {
            counts.merge(key.substring(0, key.indexOf(SEPARATOR)), 1, Integer::sum);
        }

        StringBuilder roll = new StringBuilder();
        for (Map.Entry<String, Integer> count : counts.entrySet()) {
            roll.append(roll.length() == 0 ? "" : ", ").append(count.getKey()).append(' ').append(count.getValue());
        }
        return roll.toString();
    }

    /**
     * The key a file is stored under: its language and the name it is asked for by.
     *
     * <p>Our own files drop the namespace, so the debug command takes {@code mood_bored} rather
     * than {@code companion:mood_bored}, and a leading {@code pt_br/} is read as the language of
     * an otherwise identically named pool. A file from anywhere else keeps its namespace and is
     * filed under English whole, subfolders and all: the language convention is ours, and another
     * mod's {@code speech/pt_br/mood_bored.json} means whatever that mod decided it means. It also
     * costs nothing and means another mod's {@code speech/mood_bored.json} cannot quietly take
     * over ours — overriding a pool is a thing datapacks do by filename, in our namespace, on
     * purpose.
     */
    private static String key(ResourceLocation id) {
        if (!Companion.MOD_ID.equals(id.getNamespace())) {
            return key(CompanionSettings.DEFAULT_LANGUAGE, id.toString());
        }

        String path = id.getPath();
        int slash = path.indexOf('/');
        if (slash > 0 && CompanionSettings.LANGUAGES.contains(path.substring(0, slash))) {
            return key(path.substring(0, slash), path.substring(slash + 1));
        }
        return key(CompanionSettings.DEFAULT_LANGUAGE, path);
    }

    /** The two halves of a key joined, the one place the shape of a key is decided. */
    private static String key(String language, String pool) {
        return language + SEPARATOR + pool;
    }

    /**
     * The usable lines of one file.
     *
     * <p>Skips blanks and non-strings one by one instead of rejecting the whole file: a trailing
     * empty string left behind while editing should cost that line, not the other forty.
     *
     * @throws com.google.gson.JsonSyntaxException if the file is not an object with a "lines" array
     */
    private static List<String> parse(JsonElement json) {
        JsonObject object = GsonHelper.convertToJsonObject(json, "speech pool");
        JsonArray array = GsonHelper.getAsJsonArray(object, "lines");

        List<String> lines = new ArrayList<>(array.size());
        for (JsonElement element : array) {
            if (!GsonHelper.isStringValue(element)) {
                LOGGER.warn("Ignoring a speech line that is not a string: {}", element);
                continue;
            }
            String line = element.getAsString().trim();
            if (line.isEmpty()) {
                continue;
            }
            lines.add(line);
        }
        return lines;
    }
}
