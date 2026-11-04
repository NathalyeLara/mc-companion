package com.aikostar.companion;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Per-world settings, in {@code <world>/serverconfig/companion-server.toml}.
 *
 * <p>Separate from {@link Config} because of where they have to be true: these decide what the
 * server accepts, so they belong to the world and not to whoever happens to run the game. Forge
 * also syncs a {@code SERVER} config to every client on login, which is how the customize screen
 * knows whether to offer the upload card at all.
 */
public final class ServerConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.BooleanValue ALLOW_CUSTOM_SKINS = BUILDER
            .comment("Whether players may upload their own png as their Jester's skin.",
                    "Off: uploads are refused, and Jesters already wearing an uploaded skin are drawn with the default one.")
            .define("allowCustomSkins", true);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private ServerConfig() {
    }

    /**
     * Whether uploaded skins are allowed in the world being played.
     *
     * <p>False while no world is loaded — the spec only holds values between a server starting (or
     * the client receiving the sync) and it going away, and reading it outside that throws.
     */
    public static boolean allowCustomSkins() {
        return SPEC.isLoaded() && ALLOW_CUSTOM_SKINS.get();
    }
}
