package com.aikostar.companion.registry;

import com.aikostar.companion.Companion;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Companion.MOD_ID);

    // Sound events go here, e.g.
    // public static final RegistryObject<SoundEvent> COMPANION_AMBIENT = SOUND_EVENTS.register(
    //         "companion_ambient",
    //         () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Companion.MOD_ID, "companion_ambient")));

    private ModSounds() {
    }
}
