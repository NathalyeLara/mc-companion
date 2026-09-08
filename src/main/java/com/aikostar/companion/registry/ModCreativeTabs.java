package com.aikostar.companion.registry;

import com.aikostar.companion.Companion;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Companion.MOD_ID);

    public static final RegistryObject<CreativeModeTab> COMPANION_TAB = CREATIVE_MODE_TABS.register(
            "companion",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.companion"))
                    .icon(() -> new ItemStack(ModItems.COMPANION_SPAWN_EGG.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.COMPANION_SPAWN_EGG.get());
                        output.accept(ModItems.RUBBER_HAMMER.get());
                        output.accept(ModItems.JESTER_SPAWNER.get());
                        output.accept(ModItems.SMALL_BELL.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
