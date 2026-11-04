package com.aikostar.companion.client.model;

import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.skin.JesterSkins;

/**
 * A skin shown on one Jester for the length of a single render call, without touching its data.
 *
 * <p>The customize screen draws the same entity that stands in the world behind it. Writing the
 * selected skin into the client's {@code DATA_SKIN} would show it there too, and leave it there if
 * the screen closed some unexpected way. Instead the screen wraps its own draw in
 * {@link #render}, and {@link CompanionModel} asks here first.
 */
public final class SkinPreview {
    private static CompanionEntity target;
    private static JesterSkins.Preset skin;

    private SkinPreview() {
    }

    /** Runs {@code draw} with {@code preview} standing in for {@code companion}'s skin. */
    public static void render(CompanionEntity companion, JesterSkins.Preset preview, Runnable draw) {
        target = companion;
        skin = preview;
        try {
            draw.run();
        } finally {
            target = null;
            skin = null;
        }
    }

    /** The skin to draw {@code companion} with: the preview while one is active for it, else its own. */
    static JesterSkins.Preset skinFor(CompanionEntity companion) {
        if (companion == target && skin != null) {
            return skin;
        }
        return JesterSkins.resolve(companion.getSkinId());
    }

    /** Same as {@link #skinFor} for the arm width. */
    static boolean slimFor(CompanionEntity companion) {
        if (companion == target && skin != null) {
            return skin.slim();
        }
        return companion.isSkinSlim();
    }
}
