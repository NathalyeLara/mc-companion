package com.aikostar.companion.client;

import com.aikostar.companion.Companion;
import com.aikostar.companion.client.config.SettingsFile;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FormattedCharSequence;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;

/**
 * Makes every line the mod draws on screen follow the language the player picked <em>in the mod</em>,
 * not the one Minecraft itself runs in.
 *
 * <p>The two are separate settings on purpose — a player can run the game in English and want the
 * Jester in Portuguese — and until now only half the mod honoured that. The Jester's own voice did,
 * because the server picks those lines out of {@code data/companion/speech} by the code the client
 * sent at login. Everything drawn as a widget did not: item names, tooltips, the bond screen, the
 * HUD, all of it goes through {@link net.minecraft.network.chat.Component#translatable}, which
 * resolves against {@link Language#getInstance()} — the <em>client's</em> language, chosen in
 * Minecraft's own options. So the mask and the bell kept describing themselves in English to a
 * player who had asked for Portuguese everywhere the mod offered the choice.
 *
 * <p>The fix is to sit in front of that lookup rather than to change every call site that reaches
 * it. This is a {@link Language} that answers <em>our</em> keys out of
 * {@code assets/companion/lang/<mod language>.json} and passes everything else to the language
 * Minecraft loaded. {@link Language#inject} puts it in place. Keys from vanilla and from other mods
 * are untouched — the overlay only ever holds what our own lang file has in it — so nothing outside
 * the mod can notice this is here.
 *
 * <p>It goes back on after every resource reload, because that is when {@code LanguageManager}
 * builds a fresh {@code ClientLanguage} and injects it over whatever was there, and again whenever
 * {@link SettingsFile} writes, which is the only way the choice can change. Re-applying unwraps
 * first, so the chain never grows past one layer deep.
 *
 * <p>Three things deliberately stay on the client's language, being Minecraft's to draw and not
 * ours: sound subtitles, the death message, and the two chat lines the <em>server</em> builds
 * ({@code message.companion.gift_busy} and {@code message.companion.not_owner}) — a dedicated
 * server has no assets to read a translation out of, so those travel as a key and are resolved by
 * whichever client receives them.
 *
 * <p>Client only.
 */
public final class ModLanguage extends Language {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** The language file inside our own assets, {@code lang/pt_br.json} and the like. */
    private static final String PATH = "lang/%s.json";

    /** The language Minecraft loaded, which answers everything the overlay does not. */
    private final Language delegate;

    /** Our keys in the mod's chosen language. Never holds a key from anywhere else. */
    private final Map<String, String> overrides;

    private ModLanguage(Language delegate, Map<String, String> overrides) {
        this.delegate = delegate;
        this.overrides = overrides;
    }

    /**
     * Puts the overlay back over whatever language is currently loaded.
     *
     * <p>Safe to call at any time and as often as anything likes: it builds a whole new overlay off
     * the unwrapped language each time, so calling it twice leaves exactly one layer, and calling it
     * after a reload picks up the newly loaded translations underneath.
     */
    public static void apply(ResourceManager resources) {
        Language current = unwrap(Language.getInstance());
        String language = SettingsFile.load().language();

        Map<String, String> overrides = read(resources, language);
        if (overrides.isEmpty()) {
            // Nothing to overlay is a normal outcome and not a failure: it is what a language with
            // no file of ours looks like. Injecting the bare language is still the right move — it
            // is what clears an overlay left over from a previous choice.
            Language.inject(current);
            return;
        }

        Language.inject(new ModLanguage(current, overrides));
        LOGGER.debug("Companion interface language set to {} ({} keys)", language, overrides.size());
    }

    /** The same, off the client's own resource manager. For callers with no reload in hand. */
    public static void apply() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getResourceManager() == null) {
            // Before the client is up there is no loaded language to sit in front of, and the
            // reload that comes later calls this again anyway.
            return;
        }
        apply(minecraft.getResourceManager());
    }

    /** The language underneath, so re-applying replaces the overlay instead of stacking on it. */
    private static Language unwrap(Language language) {
        return language instanceof ModLanguage overlay ? overlay.delegate : language;
    }

    /**
     * Our lang file for {@code language}, or an empty map when there is not one.
     *
     * <p>Read through the resource manager rather than off the classpath, so a resource pack that
     * overrides our translations still wins: {@code getResourceStack} hands the packs over in order
     * and the last one to write a key keeps it, which is the rule {@code ClientLanguage} itself
     * plays by. {@link Language#loadFromJson} does the parsing for the same reason — it is what
     * turns a {@code %d} into the {@code %s} the chat formatter can survive.
     */
    private static Map<String, String> read(ResourceManager resources, String language) {
        ResourceLocation file = new ResourceLocation(Companion.MOD_ID, String.format(PATH, language));
        Map<String, String> loaded = new HashMap<>();

        for (Resource resource : resources.getResourceStack(file)) {
            try (InputStream stream = resource.open()) {
                Language.loadFromJson(stream, loaded::put);
            } catch (Exception e) {
                // One unreadable pack must not cost the player every other translation, and must
                // certainly not take the client down over a tooltip.
                LOGGER.warn("Skipped companion translations for {} from pack {}: {}",
                        language, resource.sourcePackId(), e.toString());
            }
        }
        return loaded;
    }

    @Override
    public String getOrDefault(String key, String fallback) {
        String override = this.overrides.get(key);
        return override != null ? override : this.delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean has(String key) {
        return this.overrides.containsKey(key) || this.delegate.has(key);
    }

    @Override
    public boolean isDefaultRightToLeft() {
        return this.delegate.isDefaultRightToLeft();
    }

    @Override
    public FormattedCharSequence getVisualOrder(FormattedText text) {
        return this.delegate.getVisualOrder(text);
    }

    /**
     * Everything both halves know, ours winning where they overlap. Forge hands this map to
     * anything that wants to walk the translations rather than ask for one key.
     */
    @Override
    public Map<String, String> getLanguageData() {
        Map<String, String> data = new HashMap<>(this.delegate.getLanguageData());
        data.putAll(this.overrides);
        return data;
    }
}
