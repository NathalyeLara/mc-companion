package com.aikostar.companion.client;

import com.aikostar.companion.Companion;
import com.aikostar.companion.client.config.SettingsFile;
import com.aikostar.companion.client.screen.CompanionWelcomeScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Puts {@link CompanionWelcomeScreen} over the main menu the first time the game runs with the mod.
 *
 * <p>The main menu is the only place this can happen: the two questions the screen asks — language
 * and whether the AI is on — are both answered before a world exists, and asking them mid-game
 * would be asking about a session already underway.
 *
 * <p>{@link ScreenEvent.Init.Post} fires after any {@code Screen.init()} has finished, so the menu
 * behind is fully built by the time a new screen is put in front of it and nothing is left
 * half-constructed.
 *
 * <p>Forge bus, client only.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT)
public final class WelcomeScreenHook {
    /**
     * Whether this game run has already offered the screen.
     *
     * <p>The flag on disk is not enough on its own: "Not now" deliberately leaves it unwritten, and
     * closing the screen rebuilds the title screen underneath — which fires this event again. Two
     * unwritten flags and one event would be a menu the player cannot get out of.
     */
    private static boolean offered;

    private WelcomeScreenHook() {
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (offered || !(event.getScreen() instanceof TitleScreen)) {
            return;
        }
        if (SettingsFile.load().welcomeSeen()) {
            return;
        }

        offered = true;
        Screen menu = event.getScreen();
        Minecraft.getInstance().setScreen(new CompanionWelcomeScreen(menu));
    }
}
