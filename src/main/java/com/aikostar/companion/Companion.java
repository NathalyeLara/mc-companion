package com.aikostar.companion;

import com.aikostar.companion.ai.FreeModels;
import com.aikostar.companion.network.ModNetwork;
import com.aikostar.companion.registry.ModCreativeTabs;
import com.aikostar.companion.registry.ModEntities;
import com.aikostar.companion.registry.ModItems;
import com.aikostar.companion.registry.ModParticles;
import com.aikostar.companion.registry.ModSounds;
import com.aikostar.companion.speech.SpeechPools;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Companion.MOD_ID)
public class Companion {
    public static final String MOD_ID = "companion";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Companion() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModEntities::registerAttributes);

        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // Queued rather than run inline: registering packets touches state the loader owns and is
        // not safe from the parallel setup thread.
        event.enqueueWork(ModNetwork::register);

        // Not queued, and nothing waits on it: this is one public GET that only decides which
        // models a failed call falls through to, and it has a baked answer until it lands.
        FreeModels.load();
        LOGGER.info("Companion loaded");
    }

    /**
     * Hooks the written lines into the server's datapack reload, which is what makes
     * {@code /reload} pick up an edited line without a rebuild — the whole reason they live in
     * {@code data/companion/speech} instead of in Java. Also fires once when a world loads, so the
     * defaults shipped in the jar are in place before anything can ask for a line.
     */
    @SubscribeEvent
    public void addReloadListeners(final AddReloadListenerEvent event) {
        event.addListener(new SpeechPools());
        event.addListener(new com.aikostar.companion.speech.WorldNames());
        event.addListener(new com.aikostar.companion.qna.QnaPools());
    }
}
