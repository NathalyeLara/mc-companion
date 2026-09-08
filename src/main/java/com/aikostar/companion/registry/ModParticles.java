package com.aikostar.companion.registry;

import com.aikostar.companion.Companion;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * As particulas de humor do Jester, uma por reacao a presente. Substituem HAPPY_VILLAGER,
 * ANGRY_VILLAGER e SMOKE: retexturizar as vanilla mudaria os aldeoes do jogo inteiro junto.
 */
public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, Companion.MOD_ID);

    /** Presente que ele gostou. */
    public static final RegistryObject<SimpleParticleType> HEART = register("heart");

    /** Presente que ele detestou. */
    public static final RegistryObject<SimpleParticleType> ANGRY = register("angry");

    /** Presente indiferente, e a recusa de quem esta de barriga cheia. */
    public static final RegistryObject<SimpleParticleType> STAR = register("star");

    /*
     * O false e o overrideLimiter: com true a particula ignora a distancia de render do cliente.
     * Nenhuma destas precisa ser vista de longe — sao feedback de quem esta ao lado dele.
     */
    private static RegistryObject<SimpleParticleType> register(String name) {
        return PARTICLE_TYPES.register(name, () -> new SimpleParticleType(false));
    }

    private ModParticles() {
    }
}
