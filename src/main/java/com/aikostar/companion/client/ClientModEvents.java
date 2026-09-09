package com.aikostar.companion.client;

import com.aikostar.companion.Companion;
import com.aikostar.companion.client.gui.CompanionHudOverlay;
import com.aikostar.companion.client.particle.MoodParticle;
import com.aikostar.companion.client.renderer.CompanionRenderer;
import com.aikostar.companion.client.screen.CompanionConfigScreen;
import com.aikostar.companion.registry.ModEntities;
import com.aikostar.companion.registry.ModParticles;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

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

    /**
     * Liga cada tipo de particula ao sprite set montado a partir de
     * {@code assets/companion/particles/<nome>.json}. Sem isto o tipo existe no servidor e o
     * cliente nao sabe desenhar nada.
     */
    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.HEART.get(), MoodParticle.Provider::new);
        event.registerSpriteSet(ModParticles.ANGRY.get(), MoodParticle.Provider::new);
        event.registerSpriteSet(ModParticles.STAR.get(), MoodParticle.Provider::new);
    }

    /**
     * Re-applies the mod's own interface language after every resource reload.
     *
     * <p>A reload is exactly when {@code LanguageManager} builds a fresh language and injects it
     * over whatever was in place, so the overlay has to go back on afterwards or the first
     * {@code F3+T} — or simply loading a resource pack — quietly puts the whole interface back into
     * the client's language. Registered here so it lands after the vanilla listeners, which is what
     * makes "afterwards" true.
     */
    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(
                (ResourceManagerReloadListener) ModLanguage::apply);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("companion_hud", HUD);
    }

    /**
     * Puts a <b>Config</b> button on the mod's entry in the mod list, which is reachable from the
     * main menu — the player sets their key before there is a world to set it in.
     */
    @SubscribeEvent
    public static void registerConfigScreen(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(
                        (mc, parent) -> new CompanionConfigScreen(parent))));
    }
}
