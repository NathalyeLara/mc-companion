package com.aikostar.companion.client.screen;

import com.aikostar.companion.client.model.SkinPreview;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.network.ModNetwork;
import com.aikostar.companion.network.SetSkinPacket;
import com.aikostar.companion.skin.JesterSkins;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import java.util.List;

/**
 * Where the owner picks what the Jester wears: a 3D preview on the left, one card per skin on the
 * right, and nothing sent to the server until "Apply".
 *
 * <p>The preview shows the <em>selected</em> skin through {@link SkinPreview}, which only lasts for
 * the preview's own draw call — the Jester standing in the world behind the screen keeps the skin
 * it actually has until the server says otherwise.
 */
public class CompanionSkinScreen extends Screen {
    private static final int PADDING = 8;
    /** Room above the content for the title. */
    private static final int HEADER = 20;

    private static final int PREVIEW_WIDTH = 90;

    private static final int COLUMNS = 3;
    private static final int VISIBLE_ROWS = 2;
    private static final int CARD_WIDTH = 62;
    private static final int CARD_HEIGHT = 53;
    private static final int CARD_GAP = 4;
    private static final int GRID_WIDTH = COLUMNS * CARD_WIDTH + (COLUMNS - 1) * CARD_GAP;
    private static final int GRID_HEIGHT = VISIBLE_ROWS * CARD_HEIGHT + (VISIBLE_ROWS - 1) * CARD_GAP;
    private static final int SCROLLBAR_WIDTH = 4;
    /** Space between the grid and its scrollbar. */
    private static final int SCROLLBAR_GAP = 2;

    private static final int BUTTON_WIDTH = 80;
    private static final int BUTTON_HEIGHT = 20;

    private static final int PANEL_WIDTH =
            PADDING + PREVIEW_WIDTH + PADDING + GRID_WIDTH + SCROLLBAR_GAP + SCROLLBAR_WIDTH + PADDING;
    private static final int PANEL_HEIGHT = HEADER + GRID_HEIGHT + PADDING + BUTTON_HEIGHT + PADDING;

    /** Size of the face drawn on each card; the skin's 8×8 head scaled up. */
    private static final int FACE_SIZE = 16;
    /** Long names wrap; three lines is what a card has room for under the face. */
    private static final int MAX_NAME_LINES = 3;

    private static final int TITLE_COLOR = 0xFF404040;
    private static final int INSET_DARK = 0xFF373737;
    private static final int INSET_LIGHT = 0xFFFFFFFF;
    private static final int INSET_BODY = 0xFF8B8B8B;
    private static final int CARD_BODY = 0xFFA8A8A8;
    private static final int CARD_HOVER = 0xFFBDBDBD;
    private static final int CARD_SELECTED = 0xFFFFE066;
    private static final int APPLIED_MARK = 0xFF2E7D32;
    private static final int SCROLL_TRACK = 0xFF555555;
    private static final int SCROLL_THUMB = 0xFFE0E0E0;

    private final CompanionEntity companion;
    private final List<JesterSkins.Preset> skins = JesterSkins.PRESETS;

    private JesterSkins.Preset selected;
    private int scrollRow;

    private int left;
    private int top;
    private Button apply;

    public CompanionSkinScreen(CompanionEntity companion) {
        super(Component.translatable("gui.companion.skin.title"));
        this.companion = companion;
        this.selected = JesterSkins.resolve(companion.getSkinId());
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_WIDTH) / 2;
        this.top = (this.height - PANEL_HEIGHT) / 2;
        this.scrollRow = Mth.clamp(this.scrollRow, 0, this.maxScroll());

        int buttonY = this.top + HEADER + GRID_HEIGHT + PADDING;
        int center = this.left + PANEL_WIDTH / 2;
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.skin.cancel"), button -> this.onClose())
                .bounds(center - BUTTON_WIDTH - 2, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());
        this.apply = this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.skin.apply"), button -> this.applySkin())
                .bounds(center + 2, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());
        this.updateApply();
    }

    @Override
    public void tick() {
        // The Jester can die or be unloaded while the screen is open; there is nothing left to dress.
        if (this.companion.isRemoved() || !this.companion.isAlive()) {
            this.onClose();
            return;
        }
        this.updateApply();
    }

    /** Applying the skin it already wears would be a no-op round trip. */
    private void updateApply() {
        if (this.apply != null) {
            this.apply.active = !this.selected.id().equals(this.companion.getSkinId());
        }
    }

    private void applySkin() {
        ModNetwork.CHANNEL.sendToServer(new SetSkinPacket(this.companion.getId(), this.selected.id()));
        this.onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        Panel.draw(graphics, this.left, this.top, PANEL_WIDTH, PANEL_HEIGHT);
        graphics.drawString(this.font, this.title,
                this.left + (PANEL_WIDTH - this.font.width(this.title)) / 2, this.top + 7, TITLE_COLOR, false);

        this.renderPreview(graphics, mouseX, mouseY);
        this.renderCards(graphics, mouseX, mouseY);
        this.renderScrollbar(graphics);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private int previewX() {
        return this.left + PADDING;
    }

    private int contentY() {
        return this.top + HEADER;
    }

    private int gridX() {
        return this.previewX() + PREVIEW_WIDTH + PADDING;
    }

    private void renderPreview(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = this.previewX();
        int y = this.contentY();
        drawInset(graphics, x, y, PREVIEW_WIDTH, GRID_HEIGHT);

        int centerX = x + PREVIEW_WIDTH / 2;
        int feetY = y + GRID_HEIGHT - 8;
        int scale = (int) ((GRID_HEIGHT - 16) / this.companion.getBbHeight());
        // Vanilla aims the gaze at the head, about two thirds up the body.
        float lookX = centerX - mouseX;
        float lookY = feetY - scale * this.companion.getEyeHeight() - mouseY;

        graphics.enableScissor(x + 1, y + 1, x + PREVIEW_WIDTH - 1, y + GRID_HEIGHT - 1);
        // The player is most likely still looking at the Jester they just right-clicked, and a named
        // mob under the crosshair draws its name tag — floating over the preview. Hide it for the draw.
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        Entity crosshair = dispatcher.crosshairPickEntity;
        dispatcher.crosshairPickEntity = null;
        try {
            SkinPreview.render(this.companion, this.selected, () ->
                    InventoryScreen.renderEntityInInventoryFollowsMouse(
                            graphics, centerX, feetY, scale, lookX, lookY, this.companion));
        } finally {
            dispatcher.crosshairPickEntity = crosshair;
        }
        graphics.disableScissor();
    }

    private void renderCards(GuiGraphics graphics, int mouseX, int mouseY) {
        String applied = this.companion.getSkinId();
        int first = this.scrollRow * COLUMNS;
        int last = Math.min(this.skins.size(), first + VISIBLE_ROWS * COLUMNS);

        for (int index = first; index < last; index++) {
            JesterSkins.Preset skin = this.skins.get(index);
            int slot = index - first;
            int x = this.gridX() + (slot % COLUMNS) * (CARD_WIDTH + CARD_GAP);
            int y = this.contentY() + (slot / COLUMNS) * (CARD_HEIGHT + CARD_GAP);
            boolean hovered = isInside(mouseX, mouseY, x, y, CARD_WIDTH, CARD_HEIGHT);
            boolean isApplied = skin.id().equals(applied);

            this.renderCard(graphics, skin, x, y, hovered, skin == this.selected, isApplied);

            if (hovered && isApplied) {
                this.setTooltipForNextRenderPass(Component.translatable("gui.companion.skin.applied"));
            }
        }
    }

    private void renderCard(GuiGraphics graphics, JesterSkins.Preset skin, int x, int y,
                            boolean hovered, boolean selected, boolean applied) {
        int border = selected ? CARD_SELECTED : INSET_DARK;
        graphics.fill(x - 1, y - 1, x + CARD_WIDTH + 1, y + CARD_HEIGHT + 1, border);
        if (selected) {
            // A second ring, so the highlight reads at a glance and not only on close inspection.
            graphics.fill(x, y, x + CARD_WIDTH, y + CARD_HEIGHT, CARD_SELECTED);
            graphics.fill(x + 1, y + 1, x + CARD_WIDTH - 1, y + CARD_HEIGHT - 1, hovered ? CARD_HOVER : CARD_BODY);
        } else {
            graphics.fill(x, y, x + CARD_WIDTH, y + CARD_HEIGHT, hovered ? CARD_HOVER : CARD_BODY);
        }

        // The face: the head's front (8,8) with the hat layer's front (40,8) over it.
        int faceX = x + (CARD_WIDTH - FACE_SIZE) / 2;
        int faceY = y + 4;
        RenderSystem.enableBlend();
        graphics.blit(skin.texture(), faceX, faceY, FACE_SIZE, FACE_SIZE, 8, 8, 8, 8, 64, 64);
        graphics.blit(skin.texture(), faceX, faceY, FACE_SIZE, FACE_SIZE, 40, 8, 8, 8, 64, 64);
        RenderSystem.disableBlend();

        List<FormattedCharSequence> lines =
                this.font.split(Component.translatable(skin.translationKey()), CARD_WIDTH - 4);
        int textY = faceY + FACE_SIZE + 2;
        for (int i = 0; i < Math.min(MAX_NAME_LINES, lines.size()); i++) {
            FormattedCharSequence line = lines.get(i);
            graphics.drawString(this.font, line, x + (CARD_WIDTH - this.font.width(line)) / 2,
                    textY + i * (this.font.lineHeight + 1), TITLE_COLOR, false);
        }

        if (applied) {
            graphics.drawString(this.font, "✔", x + CARD_WIDTH - 9, y + 3, APPLIED_MARK, false);
        }
    }

    private void renderScrollbar(GuiGraphics graphics) {
        int max = this.maxScroll();
        if (max == 0) {
            return;
        }
        int x = this.gridX() + GRID_WIDTH + SCROLLBAR_GAP;
        int y = this.contentY();
        graphics.fill(x, y, x + SCROLLBAR_WIDTH, y + GRID_HEIGHT, SCROLL_TRACK);

        int rows = this.totalRows();
        int thumbHeight = Math.max(8, GRID_HEIGHT * VISIBLE_ROWS / rows);
        int thumbY = y + (GRID_HEIGHT - thumbHeight) * this.scrollRow / max;
        graphics.fill(x, thumbY, x + SCROLLBAR_WIDTH, thumbY + thumbHeight, SCROLL_THUMB);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int first = this.scrollRow * COLUMNS;
            int last = Math.min(this.skins.size(), first + VISIBLE_ROWS * COLUMNS);
            for (int index = first; index < last; index++) {
                int slot = index - first;
                int x = this.gridX() + (slot % COLUMNS) * (CARD_WIDTH + CARD_GAP);
                int y = this.contentY() + (slot / COLUMNS) * (CARD_HEIGHT + CARD_GAP);
                if (isInside(mouseX, mouseY, x, y, CARD_WIDTH, CARD_HEIGHT)) {
                    this.selected = this.skins.get(index);
                    this.updateApply();
                    Minecraft.getInstance().getSoundManager()
                            .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int max = this.maxScroll();
        if (max > 0) {
            this.scrollRow = Mth.clamp(this.scrollRow - (int) Math.signum(delta), 0, max);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private int totalRows() {
        return (this.skins.size() + COLUMNS - 1) / COLUMNS;
    }

    private int maxScroll() {
        return Math.max(0, this.totalRows() - VISIBLE_ROWS);
    }

    private static boolean isInside(double px, double py, int x, int y, int width, int height) {
        return px >= x && px < x + width && py >= y && py < y + height;
    }

    /** The sunken slot look vanilla uses behind the player in the inventory. */
    private static void drawInset(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, INSET_BODY);
        graphics.fill(x, y, x + width, y + 1, INSET_DARK);
        graphics.fill(x, y, x + 1, y + height, INSET_DARK);
        graphics.fill(x, y + height - 1, x + width, y + height, INSET_LIGHT);
        graphics.fill(x + width - 1, y, x + width, y + height, INSET_LIGHT);
    }

    /** Same as the action menu: a mob standing in the world, single player should keep running. */
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
