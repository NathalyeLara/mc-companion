package com.aikostar.companion.client;

import com.aikostar.companion.Companion;
import com.aikostar.companion.client.config.SettingsFile;
import com.aikostar.companion.client.screen.CompanionWelcomeScreen;
import com.aikostar.companion.client.screen.PersonalityScreen;
import com.aikostar.companion.credentials.CompanionSettings;
import com.aikostar.companion.personality.Personality;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Puts {@link CompanionWelcomeScreen} over the main menu the first time the game runs with the mod.
 *
 * <p>For a player who already went through it before personalities existed, the same spot shows
 * {@link PersonalityScreen} once instead, as the introduction to the new choice. The welcome screen
 * marks that introduction as seen on Start, so a new install never gets both.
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
        CompanionSettings settings = SettingsFile.load();
        Screen menu = event.getScreen();
        if (!settings.welcomeSeen()) {
            offered = true;
            Minecraft.getInstance().setScreen(new CompanionWelcomeScreen(menu));
            return;
        }
        if (!settings.personalityIntroSeen()) {
            offered = true;
            Minecraft.getInstance().setScreen(new PersonalityScreen(menu,
                    Component.translatable("gui.companion.personality.title.intro"),
                    Personality.DEFAULT,
                    chosen -> markIntroSeen(chosen.id()),
                    () -> markIntroSeen(SettingsFile.load().personality())));
        }
    }

    /**
     * Closes the one-time introduction for good. Confirm and Cancel both land here — the point is
     * that the player has seen the choice exists, not that they made one — and only Confirm moves
     * the personality.
     */
    private static void markIntroSeen(String personality) {
        CompanionSettings previous = SettingsFile.load();
        SettingsFile.save(new CompanionSettings(previous.language(), previous.aiEnabled(),
                previous.welcomeSeen(), personality, true));
    }
}
