package com.aikostar.companion.client;

import com.aikostar.companion.Companion;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The mod's key bindings. One so far: the one that opens the bond screen.
 *
 * <p>Its own category rather than one of vanilla's, so a player scrolling the controls screen finds
 * every Companion key in one place the day there is a second one.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CompanionKeys {
    /** Translation key of the category the bindings are filed under on the controls screen. */
    public static final String CATEGORY = "key.categories.companion";

    /**
     * Opens {@link com.aikostar.companion.client.screen.CompanionBondScreen}.
     *
     * <p>Defaults to <b>B</b>, which vanilla leaves free. In game only: the binding does nothing on
     * a screen, and saying so here is what keeps it out of the conflict list of keys that are only
     * ever pressed inside a menu.
     */
    public static final KeyMapping BOND_SCREEN = new KeyMapping(
            "key.companion.bond_screen",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_B,
            CATEGORY);

    private CompanionKeys() {
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(BOND_SCREEN);
    }
}
