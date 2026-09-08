package com.aikostar.companion.client.gui;

import com.aikostar.companion.Companion;
import com.aikostar.companion.client.ClientRecovery;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.satiety.SatietyStage;
import com.aikostar.companion.satiety.SatietyState;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/**
 * Two bars — how full the companion is and how hurt he is — shown only while the player is close
 * and looking straight at him.
 *
 * <p>Entirely client side. The question here is just "is the crosshair on him right now", which the
 * client already answered for itself in order to draw the crosshair: {@code crosshairPickEntity} is
 * that answer. The server-side ray in {@link com.aikostar.companion.speech.StareSpeech} solves a
 * different problem — whether a sustained look deserves a reply — and reusing it here would be
 * paying for three gates and a coin to find out something already known.
 *
 * <p>Both bars come for free once the overlay exists, which is why they are one task: satiety
 * arrives through the entity's synced data, health is vanilla-synced, and the expensive part —
 * detection, placement, fade, render — is the same for both.
 */
public final class CompanionHudOverlay implements IGuiOverlay {
    private static final ResourceLocation FOOD_ICON =
            new ResourceLocation(Companion.MOD_ID, "textures/gui/food_hud.png");
    private static final ResourceLocation HEALTH_ICON =
            new ResourceLocation(Companion.MOD_ID, "textures/gui/health_hud.png");

    /** Past this many blocks the bars fade out, crosshair or no crosshair. */
    private static final double MAX_DISTANCE = 12.0D;

    private static final int ICON_SIZE = 16;
    private static final int BAR_WIDTH = 62;
    private static final int BAR_HEIGHT = 5;
    private static final int ICON_GAP = 3;
    private static final int ROW_GAP = 2;
    /** Distance from the top and right edges of the screen. */
    private static final int SCREEN_MARGIN = 6;

    /**
     * How much of the way the fade travels each frame. Short on purpose: without any fade at all, a
     * small turn of the camera makes the bars flicker on and off.
     */
    private static final float FADE_STEP = 0.18F;

    /**
     * Below this the overlay is simply not drawn, so a finished fade costs nothing.
     *
     * <p>Cut off well short of invisible on purpose. An exponential fade has a long tail, and how
     * long that tail <em>reads</em> depends on what is being faded: the pale food icon is gone by
     * eye while the dark outline of the health icon is still legible against the sky, so the two
     * rows appear to disappear one after the other even though they share one alpha. Ending the
     * fade while there is still something left to see costs a barely visible step and makes the
     * whole overlay leave together.
     */
    private static final float MIN_ALPHA = 0.14F;

    private static final int BACKDROP_RGB = 0x101010;
    private static final int HEALTH_RGB = 0xD8382F;

    /** A cor da contagem: o roxo do Jester, claro o bastante para ler contra o ceu. */
    private static final int RECOVERY_RGB = 0xFFC9A6F0;

    private float alpha;

    /** The last companion aimed at, kept so the bars can fade out instead of vanishing. */
    private CompanionEntity fading;

    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick,
                       int screenWidth, int screenHeight) {
        // A contagem vem primeiro e nao depende de nada disso abaixo: ela e sobre um Jester que o
        // jogador nao esta olhando — em geral nem pode olhar. Ela empurra as barras para baixo em vez
        // de dividir o canto com elas, para o caso de o dono estar no proprio spawnpoint vendo ele se
        // recompor, que e a cena que a mecanica inteira existe para produzir.
        int top = SCREEN_MARGIN;
        if (ClientRecovery.isRecovering() && !Minecraft.getInstance().options.hideGui) {
            top += this.recovery(graphics, screenWidth, top);
        }

        CompanionEntity aimed = aimedAt();
        if (aimed != null) {
            this.fading = aimed;
        } else if (this.fading != null && !this.fading.isAlive()) {
            this.fading = null;
        }

        this.alpha += ((aimed != null ? 1.0F : 0.0F) - this.alpha) * FADE_STEP;
        if (this.fading == null || this.alpha < MIN_ALPHA) {
            this.alpha = 0.0F;
            this.fading = null;
            return;
        }

        this.draw(graphics, this.fading, screenWidth, top);
    }

    /**
     * A linha de "se recompondo", com o tempo que falta, encostada na direita.
     *
     * <p>Sem fade, ao contrario das barras: as barras respondem a onde o jogador esta olhando e
     * piscariam a cada virada de camera, e isto aqui e um estado que ou vale ou nao vale. Aparece
     * quando ele morre e sai quando ele volta, e nada entre uma coisa e outra o faz oscilar.
     *
     * @return quanta altura ela ocupou, para o que vem abaixo comecar depois dela
     */
    private int recovery(GuiGraphics graphics, int screenWidth, int top) {
        Font font = Minecraft.getInstance().font;
        int seconds = Mth.ceil(ClientRecovery.ticks() / 20.0F);
        // Zero segundos nao vira "0:00" na tela: significa que a espera acabou e ele ainda esta a
        // caminho, e um contador parado em zero pareceria travado. A frase sozinha diz a verdade.
        Component text = seconds > 0
                ? Component.translatable("hud.companion.recovering", String.format("%d:%02d", seconds / 60, seconds % 60))
                : Component.translatable("hud.companion.recovering.waiting");

        int width = font.width(text);
        int x = screenWidth - SCREEN_MARGIN - width;
        graphics.fill(x - 3, top - 2, x + width + 3, top + font.lineHeight + 1,
                FastColor.ARGB32.color(166, 0x10, 0x10, 0x10));
        graphics.drawString(font, text, x, top, RECOVERY_RGB, true);

        return font.lineHeight + ROW_GAP + 4;
    }

    /** The companion under the crosshair and within range, or null. */
    private static CompanionEntity aimedAt() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui
                || !(minecraft.crosshairPickEntity instanceof CompanionEntity companion)) {
            return null;
        }
        return minecraft.player.distanceTo(companion) <= MAX_DISTANCE ? companion : null;
    }

    /**
     * Both rows, stacked in the top right corner, out of the way of the crosshair.
     *
     * <p>{@code top} is given rather than assumed: a Jester recomposing puts a line above these, and
     * the two would otherwise be drawn on top of each other.
     */
    private void draw(GuiGraphics graphics, CompanionEntity companion, int screenWidth, int top) {
        int rowHeight = ICON_SIZE + ROW_GAP;
        int blockWidth = ICON_SIZE + ICON_GAP + BAR_WIDTH;
        int iconX = screenWidth - SCREEN_MARGIN - blockWidth;
        int barX = iconX + ICON_SIZE + ICON_GAP;

        RenderSystem.enableBlend();
        // Not inherited from whatever drew last: the icons are faded through the shader colour, and
        // a leftover blend function would decide how that alpha is read.
        RenderSystem.defaultBlendFunc();

        float fullness = companion.getSyncedSatiety();
        this.row(graphics, FOOD_ICON, iconX, top, barX,
                fullness / SatietyState.MAX, stageColour(SatietyStage.of(fullness)));

        float maxHealth = companion.getMaxHealth();
        float health = maxHealth <= 0.0F ? 0.0F : companion.getHealth() / maxHealth;
        this.row(graphics, HEALTH_ICON, iconX, top + rowHeight, barX, health, HEALTH_RGB);

        RenderSystem.disableBlend();
    }

    /** One icon plus its bar, both at the current fade. */
    private void row(GuiGraphics graphics, ResourceLocation icon, int iconX, int y, int barX,
                     float fraction, int rgb) {
        graphics.setColor(1.0F, 1.0F, 1.0F, this.alpha);
        graphics.blit(icon, iconX, y, 0.0F, 0.0F, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

        int barY = y + (ICON_SIZE - BAR_HEIGHT) / 2;
        graphics.fill(barX - 1, barY - 1, barX + BAR_WIDTH + 1, barY + BAR_HEIGHT + 1,
                this.argb(BACKDROP_RGB, 0.65F));

        int filled = Math.round(BAR_WIDTH * Mth.clamp(fraction, 0.0F, 1.0F));
        if (filled > 0) {
            graphics.fill(barX, barY, barX + filled, barY + BAR_HEIGHT, this.argb(rgb, 1.0F));
        }
    }

    /** A colour at the current fade, times {@code opacity}. */
    private int argb(int rgb, float opacity) {
        int a = Math.round(255.0F * Mth.clamp(this.alpha * opacity, 0.0F, 1.0F));
        return FastColor.ARGB32.color(a, (rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF);
    }

    /**
     * The bar's colour, following the stage. It gives the player the same three-step vocabulary the
     * rest of the system is built on, read straight off the screen.
     */
    private static int stageColour(SatietyStage stage) {
        return switch (stage) {
            case SACIADO -> 0x5FBF5F;
            case COM_FOME -> 0xE0B23C;
            case FAMINTO -> 0xD0433C;
        };
    }
}
