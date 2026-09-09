package com.aikostar.companion.client.screen;

import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

/**
 * Draws an API key with its middle blacked out.
 *
 * <p>Masking happens at render time only, which is the whole point: the {@code EditBox} still holds
 * the real key, so paste, selection and the cursor all keep working without any of them being
 * reimplemented.
 *
 * <p>Its own class because two screens ask the same thing of the same field — the config screen and
 * the welcome screen — and a key that masks differently between them would look like a bug in one
 * of the two.
 */
public final class KeyMask {
    /** What stands in for a masked character. */
    private static final char MASK = '•';
    /** Enough of the tail to tell two keys apart, not enough to be worth stealing off a stream. */
    private static final int VISIBLE_TAIL = 4;
    /** A revealed prefix is only ever a scheme like {@code sk-or-v1-}, so it cannot run long. */
    private static final int PREFIX_SCAN = 12;
    /** Below this many hidden characters the masking is decoration, so the whole key goes dark. */
    private static final int MIN_MASKED = 4;

    private KeyMask() {
    }

    /**
     * Masks the slice of {@code full} the box is about to draw.
     *
     * <p>The formatter only sees what is visible plus where it starts, so the decision is made
     * against the full value at the absolute index — otherwise a scrolled field would mask by the
     * wrong offsets.
     *
     * @param full    everything in the field, not only what fits on screen
     * @param visible the slice being drawn
     * @param offset  where that slice starts inside {@code full}
     */
    public static FormattedCharSequence apply(String full, String visible, int offset) {
        int hideFrom = prefixLength(full);
        int hideTo = full.length() - VISIBLE_TAIL;
        if (hideTo - hideFrom < MIN_MASKED) {
            hideFrom = 0;
            hideTo = full.length();
        }

        char[] shown = visible.toCharArray();
        for (int i = 0; i < shown.length; i++) {
            int absolute = offset + i;
            if (absolute >= hideFrom && absolute < hideTo) {
                shown[i] = MASK;
            }
        }
        return FormattedCharSequence.forward(new String(shown), Style.EMPTY);
    }

    /** How much of the head stays readable: the key's scheme, up to its last dash near the start. */
    private static int prefixLength(String key) {
        int limit = Math.min(key.length(), PREFIX_SCAN);
        if (limit == 0) {
            return 0;
        }
        int dash = key.lastIndexOf('-', limit - 1);
        return dash < 0 ? 0 : dash + 1;
    }
}
