package com.aikostar.companion.client.screen;

import com.aikostar.companion.bond.Bond;
import com.aikostar.companion.bond.BondTier;
import com.aikostar.companion.client.ClientBond;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.network.AskQuestionPacket;
import com.aikostar.companion.network.ModNetwork;
import com.aikostar.companion.qna.QnaQuestion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/**
 * The bond screen: the bar, and the nineteen questions under it.
 *
 * <p>It <b>always</b> opens — Jester close, far, dead or in an unloaded chunk. The number comes
 * from {@link ClientBond}, never from the entity, which is the whole reason the bond lives on the
 * player instead of on the companion.
 *
 * <p>Clicking a question sends it to the server and closes the panel; the answer arrives as an
 * ordinary local line, indistinguishable from anything else the Jester says.
 */
public class CompanionBondScreen extends Screen {
    /** How far a Jester may be and still count as in earshot — the range the commands use. */
    private static final double SEARCH_RANGE = 16.0D;

    private static final int PANEL_WIDTH = 216;
    private static final int PADDING = 8;
    private static final int CONTENT_WIDTH = PANEL_WIDTH - 2 * PADDING;

    /** Distance from the top of the panel to each piece, in the order they are drawn. */
    private static final int TITLE_Y = 7;
    private static final int BAR_Y = 24;
    private static final int BAR_HEIGHT = 10;
    private static final int BAR_LABEL_Y = 38;
    private static final int LIST_Y = 52;

    /** Empty space kept above and below the panel when the list is taller than the screen. */
    private static final int SCREEN_MARGIN = 20;
    /** Enough for a couple of rows: below this the panel would be a slit, better to overflow. */
    private static final int MIN_LIST_HEIGHT = 48;

    private static final int BAR_BORDER = 0xFF373737;
    private static final int BAR_TRACK = 0xFF101010;
    private static final int BAR_FILL = 0xFF3FBF5F;
    private static final int TEXT_COLOR = 0xFF404040;

    private QnaList questions;

    /** Whether a Jester was within {@link #SEARCH_RANGE} when the screen was laid out. */
    private boolean jesterNearby;

    private int left;
    private int top;
    private int panelHeight;

    public CompanionBondScreen() {
        super(Component.translatable("gui.companion.bond.title"));
    }

    @Override
    protected void init() {
        int listHeight = Math.max(MIN_LIST_HEIGHT, Math.min(
                QnaQuestion.values().length * QnaList.rowHeight(),
                this.height - 2 * SCREEN_MARGIN - LIST_Y - PADDING));

        this.panelHeight = LIST_Y + listHeight + PADDING;
        this.left = (this.width - PANEL_WIDTH) / 2;
        this.top = (this.height - this.panelHeight) / 2;

        this.jesterNearby = findNearbyCompanion() != null;

        this.questions = this.addRenderableWidget(new QnaList(this.minecraft,
                this.left + PADDING, this.top + LIST_Y, CONTENT_WIDTH, listHeight, this::ask));
        this.questions.setEnabled(this.jesterNearby);
    }

    /**
     * Sends the question to the server and closes, without waiting for an answer.
     *
     * <p>Exactly what the gift button does, and for the same reason: waiting would leave the panel
     * hanging over a Jester that has already reacted.
     *
     * <p>No cooldown and no disabling of the row afterwards. Insisting is allowed and rewarded with
     * new lines, and the client does not know where the chain is — it should not be guessing.
     */
    private void ask(QnaQuestion question) {
        ModNetwork.CHANNEL.sendToServer(new AskQuestionPacket(question));
        this.onClose();
    }

    /**
     * A companion within {@link #SEARCH_RANGE} of the player, or null.
     *
     * <p>Ownership is not part of the search: the client is never told who owns a companion, and
     * this is only a visual hint — the server revalidates the question when it arrives. A player
     * has at most one companion anyway.
     */
    private CompanionEntity findNearbyCompanion() {
        LocalPlayer player = this.minecraft == null ? null : this.minecraft.player;
        if (player == null) {
            return null;
        }
        return player.level().getEntitiesOfClass(CompanionEntity.class,
                        player.getBoundingBox().inflate(SEARCH_RANGE))
                .stream()
                .min(java.util.Comparator.comparingDouble(player::distanceToSqr))
                .orElse(null);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        Panel.draw(graphics, this.left, this.top, PANEL_WIDTH, this.panelHeight);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.top + TITLE_Y,
                TEXT_COLOR);

        this.drawBar(graphics);

        super.render(graphics, mouseX, mouseY, partialTick);

        if (!this.jesterNearby && this.questions.isMouseOver(mouseX, mouseY)) {
            this.setTooltipForNextRenderPass(
                    Component.translatable("gui.companion.bond.no_jester"));
        }
    }

    /** The track, the fill, and the "Bond 342 / 1000 — Familiar" line under them. */
    private void drawBar(GuiGraphics graphics) {
        int bond = ClientBond.get();
        BondTier tier = ClientBond.tier();

        int barLeft = this.left + PADDING;
        int barTop = this.top + BAR_Y;

        graphics.fill(barLeft - 1, barTop - 1, barLeft + CONTENT_WIDTH + 1, barTop + BAR_HEIGHT + 1,
                BAR_BORDER);
        graphics.fill(barLeft, barTop, barLeft + CONTENT_WIDTH, barTop + BAR_HEIGHT, BAR_TRACK);

        // A bond of 0 draws an empty bar rather than no bar: the track is what says there is a
        // scale at all.
        int filled = (int) ((long) CONTENT_WIDTH * bond / Bond.MAX);
        if (filled > 0) {
            graphics.fill(barLeft, barTop, barLeft + filled, barTop + BAR_HEIGHT, BAR_FILL);
        }

        // One key for the whole line, with the three values as arguments, so pt_br can reorder it.
        Component label = Component.translatable("gui.companion.bond.bar", bond, Bond.MAX,
                Component.translatable(tier.getTranslationKey()));
        graphics.drawString(this.font, label, barLeft, this.top + BAR_LABEL_Y, TEXT_COLOR, false);
    }

    /** A menu over a mob that goes on living in the world: pausing single player would be wrong. */
    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Opens the screen, from the key binding. */
    public static void open() {
        Minecraft.getInstance().setScreen(new CompanionBondScreen());
    }
}
