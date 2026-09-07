package com.aikostar.companion.client.screen;

import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.network.GiveGiftPacket;
import com.aikostar.companion.network.ModNetwork;
import com.aikostar.companion.network.RequestHelpPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The little panel that comes up when the player right-clicks the companion.
 *
 * <p>One entry today; the point of it is that the second one is a line in {@link #init}. Nothing
 * here decides anything — each button only asks the server for the thing behind it.
 */
public class CompanionActionScreen extends Screen {
    private static final int PANEL_WIDTH = 132;
    private static final int BUTTON_WIDTH = PANEL_WIDTH - 16;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 4;
    /** Room above the first button for the companion's name. */
    private static final int HEADER = 20;
    private static final int PADDING = 8;

    private final CompanionEntity companion;

    private int left;
    private int top;
    private int panelHeight;

    public CompanionActionScreen(CompanionEntity companion) {
        super(companion.getDisplayName());
        this.companion = companion;
    }

    @Override
    protected void init() {
        int buttons = 2;
        this.panelHeight = HEADER + buttons * BUTTON_HEIGHT + (buttons - 1) * BUTTON_GAP + PADDING;
        this.left = (this.width - PANEL_WIDTH) / 2;
        this.top = (this.height - this.panelHeight) / 2;

        int y = this.top + HEADER;
        Button gift = Button.builder(
                        Component.translatable("gui.companion.menu.gift"), button -> this.giveGift())
                .bounds(this.left + PADDING, y, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        // The present comes off the main hand, so an empty hand has nothing to press this for.
        gift.active = this.minecraft != null && !this.minecraft.player.getMainHandItem().isEmpty();
        if (!gift.active) {
            gift.setTooltip(Tooltip.create(Component.translatable("gui.companion.menu.gift.empty_hand")));
        }
        this.addRenderableWidget(gift);

        y += BUTTON_HEIGHT + BUTTON_GAP;
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.menu.help"), button -> this.requestHelp())
                .bounds(this.left + PADDING, y, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());
    }

    /**
     * Hands over one item off the main hand and gets out of the way. The menu closes on the press
     * rather than on the server's answer: waiting would leave the panel hanging over a companion
     * that has already reacted, and there is nothing left to choose here either way.
     */
    private void giveGift() {
        ModNetwork.CHANNEL.sendToServer(new GiveGiftPacket(this.companion.getId()));
        this.onClose();
    }

    /**
     * Pede o hit kill em area: o Jester derruba os monstros em volta de quem apertou.
     *
     * <p>Este botao e o lugar provisorio do pedido. O destino dele e a tela de bond
     * (planos/bond/tasks/06), que ainda nao existe — quando existir, o que muda e de onde o
     * {@link com.aikostar.companion.network.RequestHelpPacket} sai, e nada do lado do servidor.
     *
     * <p>Sempre habilitado. Se o Jester nao puder atender — descansando, no meio de outra animacao,
     * longe demais, ou sem monstro nenhum por perto — quem responde e o servidor, com a frase do
     * motivo; o cliente nao sabe nenhuma dessas coisas com confianca.
     */
    private void requestHelp() {
        ModNetwork.CHANNEL.sendToServer(new RequestHelpPacket(this.companion.getId()));
        this.onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        Panel.draw(graphics, this.left, this.top, PANEL_WIDTH, this.panelHeight);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.top + 7, 0xFF404040);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    /** A menu over a mob standing in the world: pausing single player behind it would be wrong. */
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
