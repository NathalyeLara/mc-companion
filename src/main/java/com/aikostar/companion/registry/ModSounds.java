package com.aikostar.companion.registry;

import com.aikostar.companion.Companion;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Companion.MOD_ID);

    /*
     * Idle body sounds, one event per group. Each event lists its variants in sounds.json and the
     * engine picks which one plays, so the Java side only ever chooses a group.
     *
     * All of them are variable range on purpose: the range of a variable range event is derived
     * from the volume passed to playSound, which is how per-group volume doubles as per-group
     * distance. A fixed range event would keep every group audible from equally far away.
     */
    public static final RegistryObject<SoundEvent> BELL = register("bell");
    public static final RegistryObject<SoundEvent> SIGH = register("sigh");
    public static final RegistryObject<SoundEvent> BREATHING = register("breathing");
    public static final RegistryObject<SoundEvent> WHISTLING = register("whistling");
    public static final RegistryObject<SoundEvent> HUMMING = register("humming");

    /**
     * O baque do martelo, tocado no frame em que o hit kill encosta no alvo. Um evento so, com as
     * variantes listadas no sounds.json como nos grupos de idle: o Java escolhe a hora, a engine
     * escolhe qual das sete sai.
     */
    public static final RegistryObject<SoundEvent> HIT = register("hit");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Companion.MOD_ID, name)));
    }

    private ModSounds() {
    }
}
