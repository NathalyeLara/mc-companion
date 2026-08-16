package com.aikostar.companion.client.renderer;

import com.aikostar.companion.entity.CompanionEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

/** Renders {@link CompanionEntity#getHeldItem()} on the {@code item_right_hand} bone, held like a mob's hand item. */
public class CompanionItemLayer extends BlockAndItemGeoLayer<CompanionEntity> {
    private static final String HAND_BONE = "item_right_hand";

    public CompanionItemLayer(GeoRenderer<CompanionEntity> renderer) {
        super(renderer);
    }

    @Override
    protected ItemStack getStackForBone(GeoBone bone, CompanionEntity animatable) {
        if (!HAND_BONE.equals(bone.getName())) {
            return null;
        }
        ItemStack stack = animatable.getHeldItem();
        return stack.isEmpty() ? null : stack;
    }

    @Override
    protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, CompanionEntity animatable) {
        return ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
    }

    // THIRD_PERSON_RIGHT_HAND assumes the bone's local up-axis is the hand's grip axis, which points
    // the item straight up out of the bone. Tilt it down onto the bone's forward axis so it reads as
    // "held out" instead of "planted upright."
    @Override
    protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack, CompanionEntity animatable,
            MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
        super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
