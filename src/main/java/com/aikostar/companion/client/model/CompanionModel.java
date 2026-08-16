package com.aikostar.companion.client.model;

import com.aikostar.companion.Companion;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

// GeckoLib 4.7 marks the single-argument getters for removal, but they are still the abstract ones
// a GeoModel must implement; the (animatable, renderer) overloads delegate to them.
@SuppressWarnings("removal")
public class CompanionModel extends GeoModel<CompanionEntity> {
    private static final ResourceLocation MODEL =
            new ResourceLocation(Companion.MOD_ID, "geo/companion.geo.json");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Companion.MOD_ID, "textures/entity/companion.png");
    private static final ResourceLocation ANIMATION =
            new ResourceLocation(Companion.MOD_ID, "animations/companion.animation.json");

    // Limites do pescoco, em graus. O vanilla usa 75/40 para mobs humanoides.
    private static final float MAX_HEAD_YAW = 70.0F;
    private static final float MAX_HEAD_PITCH = 40.0F;

    @Override
    public ResourceLocation getModelResource(CompanionEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(CompanionEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(CompanionEntity animatable) {
        return ANIMATION;
    }

    // A cabeca so acompanha o olhar se rotacionarmos o bone manualmente; as animacoes nao mexem nela.
    @Override
    public void setCustomAnimations(CompanionEntity animatable, long instanceId,
                                    AnimationState<CompanionEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        if (animationState == null) {
            return;
        }

        CoreGeoBone head = getAnimationProcessor().getBone("head");
        EntityModelData data = animationState.getData(DataTickets.ENTITY_MODEL_DATA);

        if (head == null || data == null) {
            return;
        }

        // O GeckoLib entrega netHeadYaw como (yHeadRot - yBodyRot) cru: quando os dois caem em lados
        // opostos do +-180 o valor vira ~350 e a cabeca da a volta inteira. Envolvemos antes de usar.
        float yaw = Mth.clamp(Mth.wrapDegrees(data.netHeadYaw()), -MAX_HEAD_YAW, MAX_HEAD_YAW);
        float pitch = Mth.clamp(Mth.wrapDegrees(data.headPitch()), -MAX_HEAD_PITCH, MAX_HEAD_PITCH);

        // Atribuicao absoluta, nunca soma: o GeckoLib so reseta bones que alguma animacao ativa toca,
        // e nenhuma animacao mexe na cabeca. Somar acumularia a cada frame e a cabeca giraria sem parar.
        head.setRotX(pitch * Mth.DEG_TO_RAD);
        head.setRotY(yaw * Mth.DEG_TO_RAD);
    }
}
