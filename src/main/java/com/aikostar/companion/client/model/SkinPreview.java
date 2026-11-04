package com.aikostar.companion.client.model;

import com.aikostar.companion.client.skin.ClientSkins;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.network.RequestSkinPacket;
import com.aikostar.companion.skin.JesterSkins;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

/**
 * Decides what a Jester is drawn with, and lets the customize screen show a skin on one Jester for
 * the length of a single render call without touching its data.
 *
 * <p>The customize screen draws the same entity that stands in the world behind it. Writing the
 * selected skin into the client's {@code DATA_SKIN} would show it there too, and leave it there if
 * the screen closed some unexpected way. Instead the screen wraps its own draw in
 * {@link #render}, and {@link CompanionModel} asks here first.
 *
 * <p>An uploaded skin whose image has not arrived yet — or which the world's config turned off —
 * is drawn as the default, on the default's (classic) arms.
 */
public final class SkinPreview {
    /** A skin ready to draw. */
    public record Resolved(ResourceLocation texture, boolean slim) {
    }

    private static final Resolved DEFAULT =
            new Resolved(JesterSkins.DEFAULT.texture(), JesterSkins.DEFAULT.slim());

    private static CompanionEntity target;
    private static String skinId;
    private static boolean skinSlim;

    private SkinPreview() {
    }

    /** Runs {@code draw} with the skin {@code id} standing in for {@code companion}'s own. */
    public static void render(CompanionEntity companion, String id, boolean slim, Runnable draw) {
        target = companion;
        skinId = id;
        skinSlim = slim;
        try {
            draw.run();
        } finally {
            target = null;
            skinId = null;
        }
    }

    /** What {@code companion} is drawn with right now: the preview while one is active for it. */
    static Resolved resolve(CompanionEntity companion) {
        if (companion == target && skinId != null) {
            // A skin picked on the screen is one of the player's own uploads; the one the Jester
            // already wears is fetched through the Jester, which works even if it is someone else's.
            int via = ClientSkins.inCollection(JesterSkins.customHash(skinId).orElse("")).isPresent()
                    ? RequestSkinPacket.OWN_COLLECTION
                    : companion.getId();
            return resolve(skinId, skinSlim, via);
        }
        return resolve(companion.getSkinId(), companion.isSkinSlim(), companion.getId());
    }

    /**
     * Resolves any skin id to a texture. {@code slim} is used for uploaded skins (the server's
     * verdict); presets take theirs from the registry. {@code requestVia} is where to fetch a missing
     * image from — see {@link ClientSkins#get}.
     */
    public static Resolved resolve(String id, boolean slim, int requestVia) {
        Optional<String> hash = JesterSkins.customHash(id);
        if (hash.isEmpty()) {
            JesterSkins.Preset preset = JesterSkins.resolve(id);
            return new Resolved(preset.texture(), preset.slim());
        }
        if (!ClientSkins.customAllowed()) {
            return DEFAULT;
        }
        ClientSkins.Loaded loaded = ClientSkins.get(hash.get(), requestVia);
        return loaded == null ? DEFAULT : new Resolved(loaded.texture(), slim);
    }
}
