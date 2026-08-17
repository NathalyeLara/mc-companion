package com.aikostar.companion.client.screen;

import net.minecraft.client.gui.GuiGraphics;

/**
 * The vanilla container look, drawn with plain rectangles instead of a texture.
 *
 * <p>The action menu is a small panel with a couple of buttons on it, which is exactly the amount
 * of chrome that is cheaper to draw than to ship as a png.
 */
public final class Panel {
    private static final int BORDER = 0xFF000000;
    private static final int HIGHLIGHT = 0xFFFFFFFF;
    private static final int SHADOW = 0xFF555555;
    private static final int BODY = 0xFFC6C6C6;

    private Panel() {
    }

    /** Draws the panel background: a black outline, a lit top-left edge and a shaded bottom-right. */
    public static void draw(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, BORDER);
        graphics.fill(x, y, x + width, y + height, BODY);
        graphics.fill(x, y, x + width, y + 1, HIGHLIGHT);
        graphics.fill(x, y, x + 1, y + height, HIGHLIGHT);
        graphics.fill(x, y + height - 1, x + width, y + height, SHADOW);
        graphics.fill(x + width - 1, y, x + width, y + height, SHADOW);
    }
}
