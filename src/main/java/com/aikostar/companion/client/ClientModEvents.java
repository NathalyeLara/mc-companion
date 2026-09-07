package com.aikostar.companion.client;

import com.aikostar.companion.Companion;
import com.aikostar.companion.client.gui.CompanionHudOverlay;
import com.aikostar.companion.client.renderer.CompanionRenderer;
import com.aikostar.companion.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Mod bus, client only. */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    /** One instance, because the overlay carries the fade between frames. */
    private static final CompanionHudOverlay HUD = new CompanionHudOverlay();

    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.COMPANION.get(), CompanionRenderer::new);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("companion_hud", HUD);
    }
}
