package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.LivingEntity;

/** Keeps the companion within {@code startDistance} of its owner, whatever mood it is in. */
public class FollowOwnerGoal extends MoveToOwnerGoal {
    private final float startDistance;

    public FollowOwnerGoal(CompanionEntity companion, double speedModifier, float stopDistance, float startDistance) {
        super(companion, speedModifier, stopDistance);
        this.startDistance = startDistance;
    }

    @Override
    public boolean canUse() {
        LivingEntity candidate = this.availableOwner();
        if (candidate == null || !this.isFartherThan(candidate, this.startDistance)) {
            return false;
        }
        this.owner = candidate;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.isStillWalking();
    }
}
