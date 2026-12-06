package com.aikostar.companion.client.screen;

import com.aikostar.companion.personality.Personality;
import com.aikostar.companion.personality.PersonalityPools;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Picks a personality: the list on the left, and on the right the selected one's name, description
 * and a sample line — the sample is what sells a stereotype, more than any description.
 *
 * <p>The screen does not know where the choice goes. It is handed the starting selection and what
 * to do on Confirm and on Cancel, which is what lets the welcome screen, the config screen, the
 * one-time introduction and the Edit World button all open the same thing.
 *
 * <p>Only personalities complete <em>inside the mod's jar</em> are listed
 * ({@link PersonalityPools#isCompleteInJar}): in the main menu there is no server and no datapack to
 * ask. The Debochado is always complete, so the list is never empty.
 *
 * <p>Every text on it goes through {@link Component#translatable}, so {@code ModLanguage} shows it
 * in the mod's interface language, samples included.
 */
public class PersonalityScreen extends Screen {
    private static final int PANEL_WIDTH = 320;
    private static final int PADDING = 10;
    private static final int WIDGET_HEIGHT = 20;
    private static final int BUTTON_GAP = 8;
    private static final int BUTTON_WIDTH = 90;
    private static final int COLUMN_GAP = 6;

    private static final int LIST_WIDTH = 96;
    private static final int ROW_HEIGHT = 14;
    private static final int BOX_Y = 24;
    private static final int BOX_HEIGHT = 112;
    /** Inner margin of the two boxes. */
    private static final int INSET = 5;
    private static final int LINE_HEIGHT = 10;
    private static final int BUTTONS_Y = BOX_Y + BOX_HEIGHT + BUTTON_GAP;
    private static final int PANEL_HEIGHT = BUTTONS_Y + WIDGET_HEIGHT + PADDING;

    private static final int TEXT_COLOR = 0xFF404040;
    private static final int SAMPLE_COLOR = 0xFF5A5A5A;
    private static final int SELECTED_FILL = 0xFF9E9E9E;
    private static final int HOVER_FILL = 0xFFB4B4B4;
    private static final int INSET_DARK = 0xFF555555;
    private static final int INSET_LIGHT = 0xFFFFFFFF;

    private final Screen parent;
    private final Consumer<Personality> onConfirm;
    private final Runnable onCancel;
    private final List<Personality> available = new ArrayList<>();

    /** Held on the screen, not on a widget, so a resize re-running {@link #init} keeps it. */
    private Personality selected;
    /** Confirm or Cancel already ran; Esc after either must not run the other. */
    private boolean answered;

    /**
     * @param title     what the screen is for: the next Jester, the player's own Jester, or the
     *                  one-time introduction
     * @param initial   the starting selection; anything not in the list falls back to the default
     * @param onConfirm told the chosen personality, before the screen goes back to {@code parent}
     * @param onCancel  run on Cancel and on Esc, before the screen goes back to {@code parent}
     */
    public PersonalityScreen(Screen parent, Component title, Personality initial,
                             Consumer<Personality> onConfirm, Runnable onCancel) {
        super(title);
        this.parent = parent;
        this.onConfirm = onConfirm;
        this.onCancel = onCancel;
        for (Personality personality : Personality.values()) {
            if (PersonalityPools.isCompleteInJar(personality)) {
                this.available.add(personality);
            }
        }
        this.selected = this.available.contains(initial) ? initial : Personality.DEFAULT;
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int buttonsLeft = left + (PANEL_WIDTH - 2 * BUTTON_WIDTH - BUTTON_GAP) / 2;

        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.personality.cancel"),
                        button -> this.onClose())
                .bounds(buttonsLeft, top + BUTTONS_Y, BUTTON_WIDTH, WIDGET_HEIGHT)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.personality.confirm"),
                        button -> this.confirm())
                .bounds(buttonsLeft + BUTTON_WIDTH + BUTTON_GAP, top + BUTTONS_Y, BUTTON_WIDTH,
                        WIDGET_HEIGHT)
                .build());
    }

    private void confirm() {
        if (!this.answered) {
            this.answered = true;
            this.onConfirm.accept(this.selected);
        }
        this.back();
    }

    /** Esc and Cancel both land here. */
    @Override
    public void onClose() {
        if (!this.answered) {
            this.answered = true;
            this.onCancel.run();
        }
        this.back();
    }

    private void back() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    /** The row under the mouse, or -1. */
    private int rowAt(double mouseX, double mouseY) {
        int listLeft = (this.width - PANEL_WIDTH) / 2 + PADDING;
        int listTop = (this.height - PANEL_HEIGHT) / 2 + BOX_Y + INSET;
        if (mouseX < listLeft || mouseX >= listLeft + LIST_WIDTH || mouseY < listTop) {
            return -1;
        }
        int row = (int) ((mouseY - listTop) / ROW_HEIGHT);
        return row < this.available.size() ? row : -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int row = this.rowAt(mouseX, mouseY);
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && row >= 0) {
            this.select(this.available.get(row));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Up and down move through the list, so the screen works without the mouse too. */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int index = this.available.indexOf(this.selected);
        if (keyCode == GLFW.GLFW_KEY_UP && index > 0) {
            this.select(this.available.get(index - 1));
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_DOWN && index < this.available.size() - 1) {
            this.select(this.available.get(index + 1));
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void select(Personality personality) {
        if (personality != this.selected && this.minecraft != null) {
            this.minecraft.getSoundManager().play(
                    SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
        this.selected = personality;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        Panel.draw(graphics, left, top, PANEL_WIDTH, PANEL_HEIGHT);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, top + 8, TEXT_COLOR);

        int listLeft = left + PADDING;
        int boxTop = top + BOX_Y;
        inset(graphics, listLeft, boxTop, LIST_WIDTH, BOX_HEIGHT);

        int hovered = this.rowAt(mouseX, mouseY);
        for (int i = 0; i < this.available.size(); i++) {
            Personality personality = this.available.get(i);
            int rowTop = boxTop + INSET + i * ROW_HEIGHT;
            boolean isSelected = personality == this.selected;
            if (isSelected || i == hovered) {
                graphics.fill(listLeft + 1, rowTop, listLeft + LIST_WIDTH - 1, rowTop + ROW_HEIGHT,
                        isSelected ? SELECTED_FILL : HOVER_FILL);
            }
            Component name = Component.literal(isSelected ? "▸ " : "  ")
                    .append(Component.translatable(personality.nameKey()));
            graphics.drawString(this.font, name, listLeft + INSET, rowTop + (ROW_HEIGHT - 8) / 2,
                    TEXT_COLOR, false);
        }

        int detailLeft = listLeft + LIST_WIDTH + COLUMN_GAP;
        int detailWidth = PANEL_WIDTH - 2 * PADDING - LIST_WIDTH - COLUMN_GAP;
        inset(graphics, detailLeft, boxTop, detailWidth, BOX_HEIGHT);

        int textLeft = detailLeft + INSET;
        int textWidth = detailWidth - 2 * INSET;
        int y = boxTop + INSET + 1;
        graphics.drawString(this.font,
                Component.translatable(this.selected.nameKey()).withStyle(ChatFormatting.BOLD),
                textLeft, y, TEXT_COLOR, false);
        y += LINE_HEIGHT + 4;
        y = this.drawWrapped(graphics, Component.translatable(this.selected.descriptionKey()),
                textLeft, y, textWidth, TEXT_COLOR);
        y += LINE_HEIGHT / 2;
        Component sample = Component.literal("\"")
                .append(Component.translatable(this.selected.sampleKey()))
                .append("\"")
                .withStyle(ChatFormatting.ITALIC);
        this.drawWrapped(graphics, sample, textLeft, y, textWidth, SAMPLE_COLOR);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    /** Draws {@code text} wrapped to {@code width} and returns the y below its last line. */
    private int drawWrapped(GuiGraphics graphics, Component text, int x, int y, int width, int color) {
        for (FormattedCharSequence line : this.font.split(text, width)) {
            graphics.drawString(this.font, line, x, y, color, false);
            y += LINE_HEIGHT;
        }
        return y;
    }

    /** A sunken well: the panel's bevel turned inside out, so the boxes read as set into it. */
    private static void inset(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + 1, INSET_DARK);
        graphics.fill(x, y, x + 1, y + height, INSET_DARK);
        graphics.fill(x, y + height - 1, x + width, y + height, INSET_LIGHT);
        graphics.fill(x + width - 1, y, x + width, y + height, INSET_LIGHT);
    }
}
