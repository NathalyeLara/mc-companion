package com.aikostar.companion.client.renderer;

import com.aikostar.companion.client.model.CompanionModel;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CompanionRenderer extends GeoEntityRenderer<CompanionEntity> {
    /**
     * Abaixo de quanta velocidade o GeckoLib considera o Jester parado, para efeito de escolher
     * entre a animacao de andar e a de ocioso.
     *
     * <p>O padrao dele e 0.015, e a conta que alimenta esse limite nao e a velocidade: e a media dos
     * modulos de X e Z ({@code (|vx| + |vz|) / 2}), que ja da metade do valor real andando em linha
     * reta num eixo. Agachado, com o corte de velocidade por cima, o Jester roca nesse limite e a
     * animacao de andar simplesmente nao entra — ele desliza na pose parada. Um limite mais baixo
     * so arrisca tocar a animacao de andar quando ele e empurrado, o que e bem menos visivel.
     */
    private static final float MOTION_ANIM_THRESHOLD = 0.003F;

    public CompanionRenderer(EntityRendererProvider.Context context) {
        super(context, new CompanionModel());
        this.shadowRadius = 0.4F;
        this.addRenderLayer(new CompanionItemLayer(this));
    }

    @Override
    public float getMotionAnimThreshold(CompanionEntity animatable) {
        return MOTION_ANIM_THRESHOLD;
    }
}
