package com.aikostar.companion.registry;

import com.aikostar.companion.Companion;
import com.aikostar.companion.item.JesterMaskItem;
import com.aikostar.companion.item.RubberHammerItem;
import com.aikostar.companion.item.SmallBellItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Companion.MOD_ID);

    public static final RegistryObject<Item> COMPANION_SPAWN_EGG = ITEMS.register(
            "companion_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.COMPANION, 0x8B5CF6, 0xF5D0FE, new Item.Properties()));

    public static final RegistryObject<Item> RUBBER_HAMMER = ITEMS.register(
            "rubber_hammer",
            RubberHammerItem::new);

    public static final RegistryObject<Item> JESTER_SPAWNER = ITEMS.register(
            "jester_spawner",
            JesterMaskItem::new);

    public static final RegistryObject<Item> SMALL_BELL = ITEMS.register(
            "small_bell",
            SmallBellItem::new);

    private ModItems() {
    }
}
