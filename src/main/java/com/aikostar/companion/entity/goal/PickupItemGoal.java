package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/** Walks the companion to the nearest loose item on the ground and picks it up, if its hand is empty. */
public class PickupItemGoal extends Goal {
    private static final double SEARCH_RADIUS = 8.0D;
    private static final double PICKUP_DISTANCE_SQR = 1.5D * 1.5D;

    private final CompanionEntity companion;
    private final double speedModifier;

    private ItemEntity target;

    public PickupItemGoal(CompanionEntity companion, double speedModifier) {
        this.companion = companion;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!this.companion.getHeldItem().isEmpty()) {
            return false;
        }
        List<ItemEntity> candidates = this.companion.level().getEntitiesOfClass(
                ItemEntity.class,
                this.companion.getBoundingBox().inflate(SEARCH_RADIUS),
                item -> item.isAlive() && !item.hasPickUpDelay() && this.companion.wantsToPickUp(item.getItem()));
        this.target = candidates.stream()
                .min(Comparator.comparingDouble(this.companion::distanceToSqr))
                .orElse(null);
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.target != null && this.target.isAlive() && this.companion.getHeldItem().isEmpty();
    }

    @Override
    public void start() {
        this.companion.getNavigation().moveTo(this.target, this.speedModifier);
    }

    @Override
    public void stop() {
        this.target = null;
        this.companion.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.companion.getLookControl().setLookAt(this.target, 10.0F, this.companion.getMaxHeadXRot());

        if (this.companion.distanceToSqr(this.target) <= PICKUP_DISTANCE_SQR) {
            ItemStack stack = this.target.getItem();
            this.companion.setHeldItem(stack.copy());
            this.companion.take(this.target, stack.getCount());
            this.target.discard();
            this.target = null;
        } else if (this.companion.getNavigation().isDone()) {
            this.companion.getNavigation().moveTo(this.target, this.speedModifier);
        }
    }
}
