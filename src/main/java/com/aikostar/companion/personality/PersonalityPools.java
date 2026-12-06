package com.aikostar.companion.personality;

import com.aikostar.companion.Companion;
import com.aikostar.companion.credentials.CompanionSettings;
import com.aikostar.companion.qna.QnaPools;
import com.aikostar.companion.speech.SpeechPools;
import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Where each personality's written lines live, and whether a personality has all of them.
 *
 * <p><b>Layout.</b> The Debochado sits at the root of {@code speech/} and {@code qna/}, as it always
 * did; every other personality gets a subfolder named after its {@link Personality#id() id}, with
 * the language inside it:
 *
 * <pre>
 * speech/food.json              sassy, en_us
 * speech/pt_br/food.json        sassy, pt_br
 * speech/shy/food.json          shy,   en_us
 * speech/shy/pt_br/food.json    shy,   pt_br
 * </pre>
 *
 * <p>{@link #locate} is the one reader of that layout, shared by both loaders and by the jar scan.
 *
 * <p><b>Completeness.</b> A personality is complete when it has, in every language of
 * {@link CompanionSettings#LANGUAGES}, every pool the Debochado has. The reference list is the
 * Debochado as loaded, not a list in the code, so a new Debochado pool is demanded of everyone else
 * the moment it exists. The same rule runs over two sources: what the server loaded
 * ({@link #isComplete}, datapacks included) and the files inside the mod's own jar
 * ({@link #isCompleteInJar}, for the main menu, where there is no server and no datapack).
 */
public final class PersonalityPools {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** The two folders under {@code data/companion/} that hold lines. */
    public static final String SPEECH = "speech";
    public static final String QNA = "qna";

    /** Jar scan result, computed once: the jar does not change while the game runs. */
    private static volatile Map<Personality, List<String>> jarMissing;

    /** Reload generations of the two loaders; the report runs when both have caught up. */
    private static int speechReloads;
    private static int qnaReloads;

    private PersonalityPools() {
    }

    /**
     * Where one pool file sits: whose it is, in which language, and the name it is asked for by.
     *
     * @param name the pool name, {@code food} or {@code hello}; a foreign namespace's file keeps its
     *             full id here, colon included, and so never matches one of ours
     */
    public record Location(Personality personality, String language, String name) {
    }

    /**
     * Reads a path relative to {@code speech/} or {@code qna/}, without {@code .json}.
     *
     * <p>An optional personality segment, then an optional language segment, then the name. Both
     * sets are closed and disjoint, so {@code pt_br/food} and {@code shy/food} cannot be confused.
     */
    public static Location locate(String path) {
        Personality personality = Personality.DEFAULT;
        String rest = path;

        int slash = rest.indexOf('/');
        if (slash > 0) {
            Personality named = Personality.parse(rest.substring(0, slash));
            if (named != null) {
                personality = named;
                rest = rest.substring(slash + 1);
            }
        }

        String language = CompanionSettings.DEFAULT_LANGUAGE;
        slash = rest.indexOf('/');
        if (slash > 0 && CompanionSettings.LANGUAGES.contains(rest.substring(0, slash))) {
            language = rest.substring(0, slash);
            rest = rest.substring(slash + 1);
        }
        return new Location(personality, language, rest);
    }

    /** A foreign namespace's file: filed whole under the Debochado in English, as before. */
    public static Location foreign(String fullId) {
        return new Location(Personality.DEFAULT, CompanionSettings.DEFAULT_LANGUAGE, fullId);
    }

    /**
     * The four places a lookup tries, in order: the personality in the language, the personality
     * in English, the Debochado in the language, the Debochado in English. With complete
     * personalities only the first and third ever answer; the rest is a safety net for a broken
     * datapack.
     */
    public static List<Location> fallbacks(Personality personality, String language, String name) {
        String english = CompanionSettings.DEFAULT_LANGUAGE;
        List<Location> order = new ArrayList<>(4);
        order.add(new Location(personality, language, name));
        order.add(new Location(personality, english, name));
        order.add(new Location(Personality.DEFAULT, language, name));
        order.add(new Location(Personality.DEFAULT, english, name));
        return order;
    }

    /**
     * Server side: whether the loaded lines (jar plus datapacks) cover every Debochado pool for
     * {@code personality} in every language. The Debochado is always complete.
     */
    public static boolean isComplete(Personality personality) {
        return personality == Personality.DEFAULT || missingLoaded(personality).isEmpty();
    }

    /**
     * Client side, or anywhere without a server: the same rule over the files shipped inside the
     * mod's own jar.
     */
    public static boolean isCompleteInJar(Personality personality) {
        return personality == Personality.DEFAULT || jarMissing().get(personality).isEmpty();
    }

    /** What the loaded lines lack for {@code personality}, as {@code speech/shy/pt_br/food}. */
    public static List<String> missingLoaded(Personality personality) {
        Map<String, Set<Location>> available = Map.of(
                SPEECH, SpeechPools.locations(),
                QNA, QnaPools.locations());
        return missing(personality, available);
    }

    /**
     * The rule itself, over any source of locations: for every name the Debochado has in a folder
     * (in any language), every language must have it for {@code personality}.
     *
     * @param available per folder ({@link #SPEECH}, {@link #QNA}), the locations that exist
     * @return the missing files as paths relative to {@code data/companion/}, sorted
     */
    public static List<String> missing(Personality personality, Map<String, Set<Location>> available) {
        Set<String> missing = new TreeSet<>();
        for (Map.Entry<String, Set<Location>> folder : available.entrySet()) {
            Set<String> reference = new TreeSet<>();
            for (Location location : folder.getValue()) {
                if (location.personality() == Personality.DEFAULT && location.name().indexOf(':') < 0) {
                    reference.add(location.name());
                }
            }
            for (String name : reference) {
                for (String language : CompanionSettings.LANGUAGES) {
                    if (!folder.getValue().contains(new Location(personality, language, name))) {
                        missing.add(path(folder.getKey(), new Location(personality, language, name)));
                    }
                }
            }
        }
        return List.copyOf(missing);
    }

    /** A location written back as the file path it would have, relative to {@code data/companion/}. */
    private static String path(String folder, Location location) {
        StringBuilder path = new StringBuilder(folder).append('/');
        if (location.personality() != Personality.DEFAULT) {
            path.append(location.personality().id()).append('/');
        }
        if (!CompanionSettings.DEFAULT_LANGUAGE.equals(location.language())) {
            path.append(location.language()).append('/');
        }
        return path.append(location.name()).toString();
    }

    /** Called at the end of {@link SpeechPools}'s reload. */
    public static synchronized void speechReloaded() {
        speechReloads++;
        reportIfCaughtUp();
    }

    /** Called at the end of {@link QnaPools}'s reload. */
    public static synchronized void qnaReloaded() {
        qnaReloads++;
        reportIfCaughtUp();
    }

    /**
     * Logs, once per reload, what each incomplete personality still lacks: the to-do list of
     * whoever is writing it. Waits for both loaders, whatever order they apply in, so the list is
     * never judged against half a reload.
     */
    private static void reportIfCaughtUp() {
        if (speechReloads != qnaReloads) {
            return;
        }
        for (Personality personality : Personality.values()) {
            if (personality == Personality.DEFAULT) {
                continue;
            }
            List<String> missing = missingLoaded(personality);
            if (missing.isEmpty()) {
                LOGGER.info("Personality '{}' is complete", personality.id());
            } else {
                LOGGER.warn("Personality '{}' is incomplete ({} pool file(s) missing, the Debochado's "
                        + "lines fill in): {}", personality.id(), missing.size(), String.join(", ", missing));
            }
        }
    }

    /** The jar scan, done on first use. */
    private static Map<Personality, List<String>> jarMissing() {
        Map<Personality, List<String>> result = jarMissing;
        if (result == null) {
            Map<String, Set<Location>> available = Map.of(SPEECH, scanJar(SPEECH), QNA, scanJar(QNA));
            result = new EnumMap<>(Personality.class);
            for (Personality personality : Personality.values()) {
                result.put(personality, missing(personality, available));
            }
            jarMissing = result;
        }
        return result;
    }

    /**
     * Every pool file under {@code data/companion/<folder>/} inside this mod's own file. An empty
     * set when the mod file or the folder cannot be read, which makes every personality but the
     * Debochado incomplete — the safe answer.
     */
    private static Set<Location> scanJar(String folder) {
        Set<Location> locations = new HashSet<>();
        IModFileInfo info = ModList.get().getModFileById(Companion.MOD_ID);
        if (info == null) {
            LOGGER.warn("Cannot find the mod file of '{}' to list its {} pools", Companion.MOD_ID, folder);
            return locations;
        }
        Path root = info.getFile().findResource("data", Companion.MOD_ID, folder);
        if (!Files.isDirectory(root)) {
            LOGGER.warn("No data/{}/{} folder inside the mod file", Companion.MOD_ID, folder);
            return locations;
        }
        try (Stream<Path> files = Files.walk(root)) {
            files.filter(Files::isRegularFile).forEach(file -> {
                String relative = root.relativize(file).toString().replace('\\', '/');
                if (relative.endsWith(".json")) {
                    locations.add(locate(relative.substring(0, relative.length() - ".json".length())));
                }
            });
        } catch (IOException e) {
            LOGGER.warn("Could not list the {} pools inside the mod file: {}", folder, e.getMessage());
        }
        return locations;
    }
}
