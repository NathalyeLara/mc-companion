package com.aikostar.companion.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * O desenho de uma particula de humor. Sobe devagar, encolhe e some — o mesmo gesto das
 * particulas de aldeao que ela substitui, so que com os sprites do Jester.
 */
@OnlyIn(Dist.CLIENT)
public class MoodParticle extends TextureSheetParticle {
    /** Fracao da vida em que ela ainda esta em opacidade cheia; depois disso comeca a apagar. */
    private static final float FADE_START = 0.6F;

    private MoodParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);

        // pickSprite, e nao setSpriteFromAge: o sprite e sorteado no nascimento e fica pela vida
        // toda. Cada arquivo de particula lista duas texturas, entao um punhado sai com as duas
        // formas misturadas em vez de todas piscando entre elas ao mesmo tempo.
        this.pickSprite(sprites);

        this.lifetime = 22 + this.random.nextInt(10);
        this.quadSize *= 0.9F + this.random.nextFloat() * 0.5F;
        this.gravity = 0.0F;
        this.friction = 0.92F;
        this.hasPhysics = false;

        // A velocidade vem daqui e nao do servidor: sendParticles manda zero nos tres eixos, o que
        // deixaria o punhado inteiro parado no ar.
        this.xd = (this.random.nextDouble() - 0.5D) * 0.02D;
        this.yd = 0.02D + this.random.nextDouble() * 0.02D;
        this.zd = (this.random.nextDouble() - 0.5D) * 0.02D;
    }

    @Override
    public void tick() {
        super.tick();

        float progress = (float) this.age / this.lifetime;
        this.alpha = progress < FADE_START ? 1.0F : 1.0F - (progress - FADE_START) / (1.0F - FADE_START);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    /** Um provider por tipo registrado; o que muda entre eles e so o sprite set. */
    @OnlyIn(Dist.CLIENT)
    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            return new MoodParticle(level, x, y, z, this.sprites);
        }
    }
}
