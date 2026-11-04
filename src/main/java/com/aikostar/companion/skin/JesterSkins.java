package com.aikostar.companion.skin;

import com.aikostar.companion.Companion;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Optional;

/**
 * The skins the Jester can wear out of the box.
 *
 * <p>Common to both sides on purpose: the server checks a requested id against this list and takes
 * the slim flag from here, and the client uses the same list to draw the cards and resolve the
 * texture. Nothing in here touches {@code net.minecraft.client}.
 *
 * <p>A skin is referred to everywhere by a prefixed id — {@code "preset:<name>"} for these. The
 * prefix leaves room for a second origin (skins uploaded by the player) without changing the
 * format stored in the entity.
 *
 * <p>Adding a skin is a 64×64 png in {@code textures/entity/skins/} plus one line below and its name
 * in the lang files.
 */
public final class JesterSkins {
    public static final String PRESET_PREFIX = "preset:";
    /** Skins the owner uploaded; see {@link SkinCollection}. */
    public static final String CUSTOM_PREFIX = "custom:";

    /** One skin shipped in the jar. */
    public record Preset(String name, ResourceLocation texture, boolean slim) {
        /** The id stored on the entity and sent over the network. */
        public String id() {
            return PRESET_PREFIX + this.name;
        }

        public String translationKey() {
            return "gui.companion.skin.preset." + this.name;
        }
    }

    public static final Preset DEFAULT =
            new Preset("default", texture("companion"), false);

    // TEST ONLY — replace before release. Every preset after the default came from public skin
    // sites with no verified license: fine for local testing, not for a published jar.
    public static final List<Preset> PRESETS = List.of(
            DEFAULT,
            new Preset("black_and_blue_jester", texture("skins/black_and_blue_jester"), false),
            new Preset("black_and_red_cross_clown", texture("skins/black_and_red_cross_clown"), false),
            new Preset("horn_jester", texture("skins/horn_jester"), false),
            new Preset("colorful_clown", texture("skins/colorful_clown"), true),
            new Preset("visible_face_jester", texture("skins/visible_face_jester"), true));

    public static final String DEFAULT_ID = DEFAULT.id();

    private JesterSkins() {
    }

    private static ResourceLocation texture(String path) {
        return new ResourceLocation(Companion.MOD_ID, "textures/entity/" + path + ".png");
    }

    /** The preset behind {@code id}, if it is one that still exists. */
    public static Optional<Preset> find(String id) {
        if (id == null || !id.startsWith(PRESET_PREFIX)) {
            return Optional.empty();
        }
        String name = id.substring(PRESET_PREFIX.length());
        for (Preset preset : PRESETS) {
            if (preset.name().equals(name)) {
                return Optional.of(preset);
            }
        }
        return Optional.empty();
    }

    /** The preset behind {@code id}, falling back to the default for anything unknown. */
    public static Preset resolve(String id) {
        return find(id).orElse(DEFAULT);
    }

    /** The id of an uploaded skin: {@code "custom:<sha1>"}. */
    public static String customId(String hash) {
        return CUSTOM_PREFIX + hash;
    }

    /** The hash behind a {@code "custom:"} id, if {@code id} is one and the hash is well formed. */
    public static Optional<String> customHash(String id) {
        if (id == null || !id.startsWith(CUSTOM_PREFIX)) {
            return Optional.empty();
        }
        String hash = id.substring(CUSTOM_PREFIX.length());
        return isValidHash(hash) ? Optional.of(hash) : Optional.empty();
    }

    /**
     * Forty lower-case hex digits. Every hash that reaches a file path is checked here first, which
     * is what keeps a forged packet from naming {@code ../../something}.
     */
    public static boolean isValidHash(String hash) {
        if (hash == null || hash.length() != 40) {
            return false;
        }
        for (int i = 0; i < hash.length(); i++) {
            char c = hash.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f'))) {
                return false;
            }
        }
        return true;
    }
}
