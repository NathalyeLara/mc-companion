package com.aikostar.companion;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.DoubleValue FOLLOW_RANGE = BUILDER
            .comment("How far the companion may stray from its owner before following again")
            .defineInRange("followRange", 10.0D, 1.0D, 64.0D);

    private static final ForgeConfigSpec.ConfigValue<String> OPENROUTER_API_KEY = BUILDER
            .comment("API key from https://openrouter.ai/settings/keys. Leave empty to disable chat.")
            .define("openrouterApiKey", "");

    private static final ForgeConfigSpec.ConfigValue<String> OPENROUTER_MODEL = BUILDER
            .comment("OpenRouter model slug used for companion chat")
            .define("openrouterModel", "nvidia/nemotron-nano-9b-v2:free");

    static final ForgeConfigSpec SPEC = BUILDER.build();

    public static double followRange;
    public static String openrouterApiKey;
    public static String openrouterModel;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        followRange = FOLLOW_RANGE.get();
        openrouterApiKey = OPENROUTER_API_KEY.get();
        openrouterModel = OPENROUTER_MODEL.get();
    }
}
