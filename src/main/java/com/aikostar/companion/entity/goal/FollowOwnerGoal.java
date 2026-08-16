package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Keeps the companion within {@code startDistance} of its owner. */
public class FollowOwnerGoal extends Goal {
    private final CompanionEntity companion;
    private final double speedModifier;
    private final float stopDistance;
    private final float startDistance;

    private LivingEntity owner;
    private int repathCooldown;

    public FollowOwnerGoal(CompanionEntity companion, double speedModifier, float stopDistance, float startDistance) {
        this.companion = companion;
        this.speedModifier = speedModifier;
        this.stopDistance = stopDistance;
        this.startDistance = startDistance;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity candidate = this.companion.getOwner();
        if (candidate == null || candidate.isSpectator()) {
            return false;
        }
        if (this.companion.distanceToSqr(candidate) < this.startDistance * this.startDistance) {
            return false;
        }
        this.owner = candidate;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.owner != null
                && !this.companion.getNavigation().isDone()
                && this.companion.distanceToSqr(this.owner) > this.stopDistance * this.stopDistance;
    }

    @Override
    public void start() {
        this.repathCooldown = 0;
    }

    @Override
    public void stop() {
        this.owner = null;
        this.companion.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.companion.getLookControl().setLookAt(this.owner, 10.0F, this.companion.getMaxHeadXRot());
        if (--this.repathCooldown > 0) {
            return;
        }
        this.repathCooldown = this.adjustedTickDelay(10);
        this.companion.getNavigation().moveTo(this.owner, this.speedModifier);
    }
}
