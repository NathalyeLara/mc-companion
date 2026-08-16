package com.aikostar.companion.client.model;

import com.aikostar.companion.Companion;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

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
}
