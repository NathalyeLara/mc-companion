package com.aikostar.companion.client.screen;

import com.aikostar.companion.qna.QnaQuestion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * The scrolling list of the nineteen questions on the bond screen.
 *
 * <p>An {@link ObjectSelectionList} of its own rather than a reworked {@link ModelList}: that one
 * is built around a model slug, a provider and a context window, and bending it into something
 * generic costs more than the forty lines here.
 *
 * <p>Rows are in {@link QnaQuestion} order, which is the order of the specification — grouped by
 * tone, not alphabetically. Do not sort them.
 *
 * <p>When there is no Jester in earshot the whole list is {@code enabled == false}: rows draw grey
 * and swallow clicks. The screen puts the reason in a tooltip.
 */
public class QnaList extends ObjectSelectionList<QnaList.Row> {
    /** Every question fits on one line, so a row is a line of text plus breathing room. */
    private static final int ITEM_HEIGHT = 16;
    /** Room kept clear on the right for the scrollbar the parent draws at {@link #x1} minus six. */
    private static final int SCROLLBAR_ROOM = 8;

    private static final int BACKGROUND = 0xFF101010;
    private static final int BACKGROUND_BORDER = 0xFF373737;
    private static final int LABEL_COLOR = 0xFFFFFFFF;
    private static final int DISABLED_COLOR = 0xFF6A6A6A;

    private final Consumer<QnaQuestion> onAsk;

    /** Whether rows can be clicked at all — false with no Jester within earshot. */
    private boolean enabled = true;

    /**
     * @param onAsk handed the question the player clicks; never called while the list is disabled
     */
    public QnaList(Minecraft minecraft, int left, int top, int width, int height,
                   Consumer<QnaQuestion> onAsk) {
        super(minecraft, width, height, top, top + height, ITEM_HEIGHT);
        this.onAsk = onAsk;
        this.setLeftPos(left);
        // The panel behind this is light grey and draws its own frame; the dirt texture and the
        // fade strips the parent would otherwise paint belong to a full-screen list, not this one.
        this.setRenderBackground(false);
        this.setRenderTopAndBottom(false);

        for (QnaQuestion question : QnaQuestion.values()) {
            this.addEntry(new Row(question));
        }
    }

    /** Height of one row — what the screen sizes the list off so all nineteen fit when they can. */
    public static int rowHeight() {
        return ITEM_HEIGHT;
    }

    /** Greys the rows out and stops them answering clicks, or lets them back in. */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            this.setSelected(null);
        }
    }

    @Override
    public int getRowWidth() {
        return this.width - SCROLLBAR_ROOM;
    }

    @Override
    protected int getScrollbarPosition() {
        return this.x1 - 6;
    }

    /** The sunken dark well the rows sit in, so the labels read the same on every row. */
    @Override
    protected void renderBackground(GuiGraphics graphics) {
        graphics.fill(this.x0 - 1, this.y0 - 1, this.x1 + 1, this.y1 + 1, BACKGROUND_BORDER);
        graphics.fill(this.x0, this.y0, this.x1, this.y1, BACKGROUND);
    }

    /** One question. */
    public class Row extends ObjectSelectionList.Entry<Row> {
        private final QnaQuestion question;
        private final Component label;

        Row(QnaQuestion question) {
            this.question = question;
            this.label = Component.translatable(question.getTranslationKey());
        }

        @Override
        public Component getNarration() {
            return this.label;
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (!QnaList.this.enabled || button != 0) {
                return false;
            }
            QnaList.this.setSelected(this);
            QnaList.this.onAsk.accept(this.question);
            return true;
        }

        @Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width,
                           int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            Font font = QnaList.this.minecraft.font;
            int textY = top + (height - font.lineHeight) / 2;
            graphics.drawString(font, this.label, left, textY,
                    QnaList.this.enabled ? LABEL_COLOR : DISABLED_COLOR, false);
        }
    }
}
