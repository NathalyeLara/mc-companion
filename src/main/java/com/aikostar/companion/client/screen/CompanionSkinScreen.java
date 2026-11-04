package com.aikostar.companion.client.screen;

import com.aikostar.companion.client.model.SkinPreview;
import com.aikostar.companion.client.skin.ClientSkins;
import com.aikostar.companion.client.skin.SkinFilePicker;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.network.DeleteSkinPacket;
import com.aikostar.companion.network.ModNetwork;
import com.aikostar.companion.network.RequestSkinPacket;
import com.aikostar.companion.network.SetSkinPacket;
import com.aikostar.companion.network.UploadSkinPacket;
import com.aikostar.companion.skin.JesterSkins;
import com.aikostar.companion.skin.SkinCollection;
import com.aikostar.companion.skin.SkinImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Where the owner picks what the Jester wears: a 3D preview on the left, one card per skin on the
 * right — the presets, then the player's uploads, then "+ Upload" — and nothing put on the Jester
 * until "Apply".
 *
 * <p>The preview shows the <em>selected</em> skin through {@link SkinPreview}, which only lasts for
 * the preview's own draw call — the Jester standing in the world behind the screen keeps the skin
 * it actually has until the server says otherwise.
 *
 * <p>Uploading and deleting are not part of "Apply": a sent skin joins the collection at once and
 * stays there if the screen is cancelled, and only the trash can takes it out again.
 */
public class CompanionSkinScreen extends Screen {
    private static final int PADDING = 8;
    /** Room above the content for the title. */
    private static final int HEADER = 20;
    /** Room between the grid and the buttons for one line of feedback. */
    private static final int MESSAGE_AREA = 14;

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
    private static final int PANEL_HEIGHT = HEADER + GRID_HEIGHT + MESSAGE_AREA + BUTTON_HEIGHT + PADDING;

    /** Size of the face drawn on each card; the skin's 8×8 head scaled up. */
    private static final int FACE_SIZE = 16;
    /** Long names wrap; three lines is what a card has room for under the face. */
    private static final int MAX_NAME_LINES = 3;

    /** The trash can in an uploaded card's top-left corner. */
    private static final int TRASH_X = 2;
    private static final int TRASH_Y = 2;
    private static final int TRASH_WIDTH = 9;
    private static final int TRASH_HEIGHT = 10;

    private static final int TITLE_COLOR = 0xFF404040;
    private static final int DISABLED_TEXT = 0xFF707070;
    private static final int ERROR_COLOR = 0xFFAA0000;
    private static final int INFO_COLOR = 0xFF404040;
    private static final int INSET_DARK = 0xFF373737;
    private static final int INSET_LIGHT = 0xFFFFFFFF;
    private static final int INSET_BODY = 0xFF8B8B8B;
    private static final int CARD_BODY = 0xFFA8A8A8;
    private static final int CARD_HOVER = 0xFFBDBDBD;
    private static final int CARD_DISABLED = 0xFF959595;
    private static final int CARD_SELECTED = 0xFFFFE066;
    private static final int APPLIED_MARK = 0xFF2E7D32;
    private static final int TRASH = 0xFF8E2B2B;
    private static final int TRASH_HOVER = 0xFFC23B3B;
    private static final int TRASH_DISABLED = 0xFF7A7A7A;
    private static final int SCROLL_TRACK = 0xFF555555;
    private static final int SCROLL_THUMB = 0xFFE0E0E0;

    private enum Kind { PRESET, CUSTOM, UPLOAD }

    /** One card in the grid. {@code id} and {@code slim} are empty/false for the upload card. */
    private record Card(Kind kind, String id, Component name, boolean slim) {
        String hash() {
            return JesterSkins.customHash(this.id).orElse("");
        }
    }

    private final CompanionEntity companion;
    private final List<Card> cards = new ArrayList<>();

    private String selectedId;
    private boolean selectedSlim;
    private int scrollRow;

    /** True from the click on "+ Upload" until the dialog is closed or the server answers. */
    private boolean uploading;
    private Component message;
    private int messageColor;

    private int left;
    private int top;
    private Button apply;

    public CompanionSkinScreen(CompanionEntity companion) {
        super(Component.translatable("gui.companion.skin.title"));
        this.companion = companion;
        this.selectedId = companion.getSkinId();
        this.selectedSlim = companion.isSkinSlim();
        this.rebuildCards();
    }

    private void rebuildCards() {
        this.cards.clear();
        for (JesterSkins.Preset preset : JesterSkins.PRESETS) {
            this.cards.add(new Card(Kind.PRESET, preset.id(),
                    Component.translatable(preset.translationKey()), preset.slim()));
        }
        if (ClientSkins.customAllowed()) {
            for (SkinCollection.Entry entry : ClientSkins.collection()) {
                this.cards.add(new Card(Kind.CUSTOM, entry.id(), Component.literal(entry.name()), entry.slim()));
            }
            this.cards.add(new Card(Kind.UPLOAD, "", Component.translatable("gui.companion.skin.upload"), false));
        }
        this.scrollRow = Mth.clamp(this.scrollRow, 0, this.maxScroll());
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_WIDTH) / 2;
        this.top = (this.height - PANEL_HEIGHT) / 2;
        this.scrollRow = Mth.clamp(this.scrollRow, 0, this.maxScroll());

        int buttonY = this.contentY() + GRID_HEIGHT + MESSAGE_AREA;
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
            this.apply.active = !this.selectedId.equals(this.companion.getSkinId());
        }
    }

    private void applySkin() {
        ModNetwork.CHANNEL.sendToServer(new SetSkinPacket(this.companion.getId(), this.selectedId));
        this.onClose();
    }

    private void select(String id, boolean slim) {
        this.selectedId = id;
        this.selectedSlim = slim;
        this.updateApply();
    }

    // ---- upload / delete -------------------------------------------------------------------

    private boolean isFull() {
        return ClientSkins.collection().size() >= SkinCollection.MAX;
    }

    private boolean canUpload() {
        return !this.uploading && !this.isFull();
    }

    private void startUpload() {
        this.uploading = true;
        this.message = null;
        SkinFilePicker.pick(Component.translatable("gui.companion.skin.upload.dialog").getString(), this::onPicked);
    }

    private void onPicked(Path path) {
        // The screen may have been closed while the dialog was up; the pick goes nowhere then.
        if (this.minecraft == null || this.minecraft.screen != this) {
            return;
        }
        if (path == null) {
            this.uploading = false;
            return;
        }

        byte[] bytes;
        try {
            if (Files.size(path) > SkinImage.MAX_BYTES) {
                this.fail(SkinImage.Error.TOO_LARGE);
                return;
            }
            bytes = Files.readAllBytes(path);
        } catch (IOException e) {
            this.fail(SkinImage.Error.UNREADABLE);
            return;
        }

        SkinImage.Check check = SkinImage.check(bytes);
        if (!check.ok()) {
            this.fail(check.error());
            return;
        }

        // Registered right away, so the new card has its face the moment the server answers.
        ClientSkins.store(SkinImage.sha1(bytes), bytes);

        String name = path.getFileName().toString();
        if (name.toLowerCase(Locale.ROOT).endsWith(".png")) {
            name = name.substring(0, name.length() - 4);
        }
        // The server cuts it far shorter anyway; this only keeps a huge file name inside the packet.
        name = name.substring(0, Math.min(name.length(), SkinCollection.MAX_NAME_LENGTH * 2));
        ModNetwork.CHANNEL.sendToServer(new UploadSkinPacket(bytes, name));
        this.message = Component.translatable("gui.companion.skin.upload.sending");
        this.messageColor = INFO_COLOR;
    }

    private void fail(SkinImage.Error error) {
        this.uploading = false;
        this.message = Component.translatable(error.translationKey());
        this.messageColor = ERROR_COLOR;
    }

    /**
     * The server sent the collection again: after an upload ({@code uploaded} or {@code error} set),
     * a delete, or one of the routine syncs.
     */
    public void onCollectionChanged(String uploaded, SkinImage.Error error) {
        this.rebuildCards();

        if (error != null) {
            this.fail(error);
        } else if (uploaded != null) {
            this.uploading = false;
            this.message = null;
            ClientSkins.inCollection(uploaded).ifPresent(entry -> {
                this.select(entry.id(), entry.slim());
                this.scrollTo(entry.id());
            });
        }

        // A selected upload that is gone (deleted here, or dropped by the server) falls back to
        // what the Jester actually wears.
        boolean selectedGone = this.cards.stream().noneMatch(card -> card.id().equals(this.selectedId));
        if (selectedGone && !this.selectedId.equals(this.companion.getSkinId())) {
            this.select(this.companion.getSkinId(), this.companion.isSkinSlim());
        }
    }

    private void scrollTo(String id) {
        for (int index = 0; index < this.cards.size(); index++) {
            if (this.cards.get(index).id().equals(id)) {
                int row = index / COLUMNS;
                if (row < this.scrollRow) {
                    this.scrollRow = row;
                } else if (row >= this.scrollRow + VISIBLE_ROWS) {
                    this.scrollRow = row - VISIBLE_ROWS + 1;
                }
                this.scrollRow = Mth.clamp(this.scrollRow, 0, this.maxScroll());
                return;
            }
        }
    }

    /** The Jester never points at a file that does not exist, so the skin it wears cannot be deleted. */
    private boolean isApplied(Card card) {
        return card.id().equals(this.companion.getSkinId());
    }

    private void delete(Card card) {
        ModNetwork.CHANNEL.sendToServer(new DeleteSkinPacket(card.hash()));
    }

    // ---- drawing ---------------------------------------------------------------------------

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        Panel.draw(graphics, this.left, this.top, PANEL_WIDTH, PANEL_HEIGHT);
        graphics.drawString(this.font, this.title,
                this.left + (PANEL_WIDTH - this.font.width(this.title)) / 2, this.top + 7, TITLE_COLOR, false);

        this.renderPreview(graphics, mouseX, mouseY);
        this.renderCards(graphics, mouseX, mouseY);
        this.renderScrollbar(graphics);
        this.renderMessage(graphics);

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

    private int cardX(int slot) {
        return this.gridX() + (slot % COLUMNS) * (CARD_WIDTH + CARD_GAP);
    }

    private int cardY(int slot) {
        return this.contentY() + (slot / COLUMNS) * (CARD_HEIGHT + CARD_GAP);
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
            SkinPreview.render(this.companion, this.selectedId, this.selectedSlim, () ->
                    InventoryScreen.renderEntityInInventoryFollowsMouse(
                            graphics, centerX, feetY, scale, lookX, lookY, this.companion));
        } finally {
            dispatcher.crosshairPickEntity = crosshair;
        }
        graphics.disableScissor();
    }

    private void renderCards(GuiGraphics graphics, int mouseX, int mouseY) {
        int first = this.scrollRow * COLUMNS;
        int last = Math.min(this.cards.size(), first + VISIBLE_ROWS * COLUMNS);

        for (int index = first; index < last; index++) {
            Card card = this.cards.get(index);
            int slot = index - first;
            int x = this.cardX(slot);
            int y = this.cardY(slot);
            boolean hovered = isInside(mouseX, mouseY, x, y, CARD_WIDTH, CARD_HEIGHT);

            if (card.kind() == Kind.UPLOAD) {
                this.renderUploadCard(graphics, card, x, y, hovered);
                if (hovered && this.isFull()) {
                    this.setTooltipForNextRenderPass(Component.translatable("gui.companion.skin.upload.full"));
                }
                continue;
            }

            boolean applied = this.isApplied(card);
            boolean trashHovered = card.kind() == Kind.CUSTOM
                    && isInside(mouseX, mouseY, x + TRASH_X, y + TRASH_Y, TRASH_WIDTH, TRASH_HEIGHT);
            this.renderCard(graphics, card, x, y, hovered, card.id().equals(this.selectedId), applied);
            if (card.kind() == Kind.CUSTOM) {
                drawTrash(graphics, x + TRASH_X, y + TRASH_Y, !applied, trashHovered);
            }

            if (trashHovered) {
                this.setTooltipForNextRenderPass(Component.translatable(applied
                        ? "gui.companion.skin.delete.applied"
                        : "gui.companion.skin.delete"));
            } else if (hovered && applied) {
                this.setTooltipForNextRenderPass(Component.translatable("gui.companion.skin.applied"));
            }
        }
    }

    private void renderCard(GuiGraphics graphics, Card card, int x, int y,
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

        // The face: the head's front (8,8) with the hat layer's front (40,8) over it. An upload whose
        // image has not arrived yet shows the default face until it does.
        ResourceLocation texture = SkinPreview.resolve(card.id(), card.slim(), RequestSkinPacket.OWN_COLLECTION).texture();
        int faceX = x + (CARD_WIDTH - FACE_SIZE) / 2;
        int faceY = y + 4;
        RenderSystem.enableBlend();
        graphics.blit(texture, faceX, faceY, FACE_SIZE, FACE_SIZE, 8, 8, 8, 8, 64, 64);
        graphics.blit(texture, faceX, faceY, FACE_SIZE, FACE_SIZE, 40, 8, 8, 8, 64, 64);
        RenderSystem.disableBlend();

        this.drawName(graphics, card.name(), x, faceY + FACE_SIZE + 2, TITLE_COLOR);

        if (applied) {
            graphics.drawString(this.font, "✔", x + CARD_WIDTH - 9, y + 3, APPLIED_MARK, false);
        }
    }

    private void renderUploadCard(GuiGraphics graphics, Card card, int x, int y, boolean hovered) {
        boolean enabled = this.canUpload();
        graphics.fill(x - 1, y - 1, x + CARD_WIDTH + 1, y + CARD_HEIGHT + 1, INSET_DARK);
        graphics.fill(x, y, x + CARD_WIDTH, y + CARD_HEIGHT,
                !enabled ? CARD_DISABLED : hovered ? CARD_HOVER : CARD_BODY);

        int color = enabled ? TITLE_COLOR : DISABLED_TEXT;
        // A big plus where the face would be.
        int cx = x + CARD_WIDTH / 2;
        int cy = y + 4 + FACE_SIZE / 2;
        graphics.fill(cx - 1, cy - 7, cx + 1, cy + 7, color);
        graphics.fill(cx - 7, cy - 1, cx + 7, cy + 1, color);

        this.drawName(graphics, card.name(), x, y + 4 + FACE_SIZE + 2, color);
    }

    private void drawName(GuiGraphics graphics, Component name, int x, int textY, int color) {
        List<FormattedCharSequence> lines = this.font.split(name, CARD_WIDTH - 4);
        for (int i = 0; i < Math.min(MAX_NAME_LINES, lines.size()); i++) {
            FormattedCharSequence line = lines.get(i);
            graphics.drawString(this.font, line, x + (CARD_WIDTH - this.font.width(line)) / 2,
                    textY + i * (this.font.lineHeight + 1), color, false);
        }
    }

    /** A small pixel-art trash can: handle, lid, and a body with two grooves. */
    private static void drawTrash(GuiGraphics graphics, int x, int y, boolean enabled, boolean hovered) {
        int color = !enabled ? TRASH_DISABLED : hovered ? TRASH_HOVER : TRASH;
        graphics.fill(x + 3, y, x + 6, y + 1, color);
        graphics.fill(x, y + 1, x + 9, y + 3, color);
        graphics.fill(x + 1, y + 3, x + 8, y + 10, color);
        graphics.fill(x + 3, y + 4, x + 4, y + 9, CARD_BODY);
        graphics.fill(x + 5, y + 4, x + 6, y + 9, CARD_BODY);
    }

    private void renderMessage(GuiGraphics graphics) {
        if (this.message == null) {
            return;
        }
        List<FormattedCharSequence> lines = this.font.split(this.message, PANEL_WIDTH - 2 * PADDING);
        if (lines.isEmpty()) {
            return;
        }
        FormattedCharSequence line = lines.get(0);
        graphics.drawString(this.font, line, this.left + (PANEL_WIDTH - this.font.width(line)) / 2,
                this.contentY() + GRID_HEIGHT + 3, this.messageColor, false);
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

    // ---- input -----------------------------------------------------------------------------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int first = this.scrollRow * COLUMNS;
            int last = Math.min(this.cards.size(), first + VISIBLE_ROWS * COLUMNS);
            for (int index = first; index < last; index++) {
                int slot = index - first;
                int x = this.cardX(slot);
                int y = this.cardY(slot);
                if (!isInside(mouseX, mouseY, x, y, CARD_WIDTH, CARD_HEIGHT)) {
                    continue;
                }
                Card card = this.cards.get(index);
                if (this.click(card, mouseX - x, mouseY - y)) {
                    playClick();
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Handles a click at ({@code localX}, {@code localY}) inside {@code card}; true if it did something. */
    private boolean click(Card card, double localX, double localY) {
        switch (card.kind()) {
            case UPLOAD -> {
                if (!this.canUpload()) {
                    return false;
                }
                this.startUpload();
                return true;
            }
            case CUSTOM -> {
                if (isInside(localX, localY, TRASH_X, TRASH_Y, TRASH_WIDTH, TRASH_HEIGHT)) {
                    if (this.isApplied(card)) {
                        return false;
                    }
                    this.delete(card);
                    return true;
                }
                this.select(card.id(), card.slim());
                return true;
            }
            default -> {
                this.select(card.id(), card.slim());
                return true;
            }
        }
    }

    private static void playClick() {
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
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
        return (this.cards.size() + COLUMNS - 1) / COLUMNS;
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
