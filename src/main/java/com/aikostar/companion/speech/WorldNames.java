package com.aikostar.companion.speech;

import com.aikostar.companion.Companion;
import com.aikostar.companion.credentials.CompanionSettings;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;

/**
 * The names of the places the companion talks about, in the language the owner picked.
 *
 * <p>This exists because the server has exactly one language loaded, English, and it is the server
 * that decides what a trigger says. {@link Language#getInstance()} therefore answers
 * {@code "Snowy Taiga"} however the player has their client set, and both halves of the voice were
 * repeating it: the written pools dropped an English proper noun into a Portuguese line, and the
 * prompt handed the model a quoted English name it had no reason to translate. The result was a
 * Jester speaking perfect Portuguese about the "Birch Forest".
 *
 * <p>So the names come from us, out of {@code data/companion/names}, one file per language:
 *
 * <pre>{@code
 * { "biome": { "minecraft:snowy_taiga": "Taiga Nevada" },
 *   "structure": { "minecraft:ancient_city": "Cidade Antiga" } }
 * }</pre>
 *
 * <p>Missing is the normal case and never an error. English has no file at all — the server's own
 * language already holds every vanilla biome name — and a modded biome nobody translated falls back
 * the same way, to the vanilla name and then to the id with its underscores opened up. A datapack
 * that wants its own biome named in Portuguese adds it to {@code names/pt_br.json} and nothing here
 * has to know.
 *
 * <p>Same posture as {@link SpeechPools}, which these files sit beside: a broken file keeps
 * whatever was already loaded, and {@code /reload} picks up an edit without a rebuild.
 */
public final class WorldNames extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Subdirectory under {@code data/<namespace>/} that holds one file per language. */
    private static final String DIRECTORY = "names";

    /** The kind of thing named, and the prefix of the vanilla translation key it falls back to. */
    private static final String BIOME = "biome";
    private static final String STRUCTURE = "structure";

    /** Separates the three halves of a key. Forbidden in a language code and in a namespace. */
    private static final char SEPARATOR = '|';

    private static final Gson GSON = new Gson();

    /**
     * Every translated name, keyed by {@code language|kind|id}.
     *
     * <p>Flat and replaced wholesale on reload, for the reasons {@link SpeechPools} gives for its
     * own map: one place builds the key, and a lookup racing a {@code /reload} sees one whole map
     * or the other, never a half-built one.
     */
    private static volatile Map<String, String> names = Map.of();

    public WorldNames() {
        super(GSON, DIRECTORY);
    }

    /** The name of {@code biome} in {@code language}, falling back to the English one. */
    public static String biome(String language, ResourceLocation biome) {
        return of(language, BIOME, biome);
    }

    /** The name of {@code structure} in {@code language}, falling back to the English one. */
    public static String structure(String language, ResourceLocation structure) {
        return of(language, STRUCTURE, structure);
    }

    /**
     * The translated name, or the English one when this language has nothing for it.
     *
     * <p>The English name is itself a fallback chain: the server's own translation when it has one,
     * otherwise the id path with its underscores opened up, so a modded biome still reads as
     * {@code "blooming plateau"} and never as {@code "biome.terralith.blooming_plateau"}.
     */
    private static String of(String language, String kind, ResourceLocation id) {
        String translated = names.get(key(language, kind, id));
        if (translated != null) {
            return translated;
        }

        String key = kind + "." + id.getNamespace() + "." + id.getPath();
        if (Language.getInstance().has(key)) {
            return Language.getInstance().getOrDefault(key);
        }
        return id.getPath().replace('_', ' ');
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        // Starting from what is already loaded is what "a broken file changes nothing" means.
        Map<String, String> loaded = new HashMap<>(names);
        int accepted = 0;

        for (Map.Entry<ResourceLocation, JsonElement> file : files.entrySet()) {
            ResourceLocation id = file.getKey();
            String language = id.getPath();
            if (!CompanionSettings.LANGUAGES.contains(language)) {
                // Our own file named after a language nobody can pick is a typo worth saying out
                // loud; another mod's `names/` folder is none of our business and stays quiet.
                if (Companion.MOD_ID.equals(id.getNamespace())) {
                    LOGGER.warn("Ignoring names file '{}': '{}' is not a language the mod speaks",
                            id, language);
                }
                continue;
            }

            try {
                JsonObject root = GsonHelper.convertToJsonObject(file.getValue(), "names");
                read(loaded, language, BIOME, root);
                read(loaded, language, STRUCTURE, root);
            } catch (RuntimeException e) {
                LOGGER.warn("Names file '{}' is malformed ({}) — keeping the names already loaded",
                        id, e.getMessage());
                continue;
            }
            accepted++;
        }

        names = Map.copyOf(loaded);
        LOGGER.info("Loaded {} translated world names ({} of {} files accepted)",
                names.size(), accepted, files.size());
    }

    /**
     * Reads one {@code "biome"}/{@code "structure"} block into {@code loaded}.
     *
     * <p>A file carrying only one of the two blocks is a working file, not a half-written one: the
     * mod has more biomes to name than structures, and nothing here needs both.
     */
    private static void read(Map<String, String> loaded, String language, String kind, JsonObject root) {
        if (!root.has(kind)) {
            return;
        }

        JsonObject block = GsonHelper.convertToJsonObject(root.get(kind), kind);
        for (Map.Entry<String, JsonElement> entry : block.entrySet()) {
            ResourceLocation id = ResourceLocation.tryParse(entry.getKey());
            if (id == null) {
                LOGGER.warn("Skipping {} name '{}' in {}: not a valid id", kind, entry.getKey(), language);
                continue;
            }

            String name = GsonHelper.convertToString(entry.getValue(), entry.getKey());
            if (!name.isBlank()) {
                loaded.put(key(language, kind, id), name);
            }
        }
    }

    private static String key(String language, String kind, ResourceLocation id) {
        return language + SEPARATOR + kind + SEPARATOR + id;
    }
}
