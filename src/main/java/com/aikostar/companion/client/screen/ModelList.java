package com.aikostar.companion.client.screen;

import com.aikostar.companion.client.config.ModelCatalog.ModelInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

/**
 * The scrolling list of models on the config screen.
 *
 * <p>{@link ObjectSelectionList} because there is no dropdown in vanilla: {@code CycleButton} walks
 * one value per click, which is unusable at twenty options and absurd at four hundred. This is the
 * same widget the world-selection screen uses, and it behaves the way players already expect.
 *
 * <p>Rows come in two shapes. A model row is selectable and carries a slug, its provider and its
 * context window. A message row — "loading", "this is the offline list" — is not selectable and
 * exists so the list is never a blank rectangle that says nothing about why.
 */
public class ModelList extends ObjectSelectionList<ModelList.Row> {
    private static final int ITEM_HEIGHT = 16;
    /** Room kept clear on the right for the scrollbar the parent draws at {@link #x1} minus six. */
    private static final int SCROLLBAR_ROOM = 8;

    private static final int BACKGROUND = 0xFF101010;
    private static final int BACKGROUND_BORDER = 0xFF373737;
    private static final int ID_COLOR = 0xFFFFFFFF;
    private static final int DETAIL_COLOR = 0xFF9A9A9A;
    private static final int MESSAGE_COLOR = 0xFF9A9A9A;

    /** Gap between the slug and the provider, and between the provider and the context. */
    private static final int COLUMN_GAP = 6;

    private final Consumer<String> onSelect;

    /**
     * @param onSelect handed the slug of whichever row the player clicks; never called for a
     *                 message row
     */
    public ModelList(Minecraft minecraft, int left, int top, int width, int height,
                     Consumer<String> onSelect) {
        super(minecraft, width, height, top, top + height, ITEM_HEIGHT);
        this.onSelect = onSelect;
        this.setLeftPos(left);
        // The panel behind this is light grey and draws its own frame; the dirt texture and the
        // fade strips the parent would otherwise paint belong to a full-screen list, not this one.
        this.setRenderBackground(false);
        this.setRenderTopAndBottom(false);
    }

    /**
     * Replaces every row: an optional notice on top, then the models, with {@code selectedId}
     * highlighted and scrolled into view if it is among them.
     */
    public void setModels(List<ModelInfo> models, String selectedId, Component notice) {
        this.clearEntries();
        this.setScrollAmount(0.0D);

        if (notice != null) {
            this.addEntry(new Row(notice));
        }

        Row selected = null;
        for (ModelInfo model : models) {
            Row row = new Row(model);
            this.addEntry(row);
            if (model.id().equals(selectedId)) {
                selected = row;
            }
        }

        this.setSelected(selected);
        if (selected != null) {
            this.centerScrollOn(selected);
        }
    }

    /** Replaces every row with a single unselectable line — "loading", or an empty search. */
    public void setMessage(Component message) {
        this.clearEntries();
        this.setScrollAmount(0.0D);
        this.setSelected(null);
        this.addEntry(new Row(message));
    }

    @Override
    public int getRowWidth() {
        return this.width - SCROLLBAR_ROOM;
    }

    @Override
    protected int getScrollbarPosition() {
        return this.x1 - 6;
    }

    /** The sunken dark well the rows sit in, so white text reads the same on every row. */
    @Override
    protected void renderBackground(GuiGraphics graphics) {
        graphics.fill(this.x0 - 1, this.y0 - 1, this.x1 + 1, this.y1 + 1, BACKGROUND_BORDER);
        graphics.fill(this.x0, this.y0, this.x1, this.y1, BACKGROUND);
    }

    /** One line of the list: a model to pick, or a note about the list itself. */
    public class Row extends ObjectSelectionList.Entry<Row> {
        private final ModelInfo model;
        private final Component message;

        Row(ModelInfo model) {
            this.model = model;
            this.message = null;
        }

        Row(Component message) {
            this.model = null;
            this.message = message;
        }

        @Override
        public Component getNarration() {
            return this.model == null ? this.message : Component.literal(this.model.id());
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (this.model == null || button != 0) {
                return false;
            }
            ModelList.this.setSelected(this);
            ModelList.this.onSelect.accept(this.model.id());
            return true;
        }

        @Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width,
                           int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            Font font = ModelList.this.minecraft.font;
            int textY = top + (height - font.lineHeight) / 2;
            if (this.model == null) {
                graphics.drawString(font, this.message, left, textY, MESSAGE_COLOR, false);
                return;
            }

            String context = this.model.contextLabel();
            String provider = this.model.provider();
            int contextWidth = font.width(context);
            int providerWidth = font.width(provider);

            graphics.drawString(font, context, left + width - contextWidth, textY, DETAIL_COLOR,
                    false);
            graphics.drawString(font, provider,
                    left + width - contextWidth - COLUMN_GAP - providerWidth, textY, DETAIL_COLOR,
                    false);

            int idRoom = width - contextWidth - providerWidth - 2 * COLUMN_GAP;
            graphics.drawString(font, ellipsize(this.model.id(), idRoom), left, textY, ID_COLOR,
                    false);
        }

        /** The slug, cut with a trailing ellipsis when it does not fit the space left for it. */
        private String ellipsize(String text, int room) {
            Font font = ModelList.this.minecraft.font;
            if (room <= 0) {
                return "";
            }
            if (font.width(text) <= room) {
                return text;
            }
            return font.plainSubstrByWidth(text, Math.max(0, room - font.width("…"))) + "…";
        }
    }
}
