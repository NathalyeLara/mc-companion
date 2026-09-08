package com.aikostar.companion.entity.goal;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Keeps the companion within {@link Config#followRange} of its owner, whatever mood it is in.
 *
 * <p>The start distance comes from the config rather than from a constant here: the knob existed
 * and was read into {@code Config} but nothing ever asked for it, so turning it did nothing.
 */
public class FollowOwnerGoal extends MoveToOwnerGoal {
    public FollowOwnerGoal(CompanionEntity companion, double speedModifier, float stopDistance) {
        super(companion, speedModifier, stopDistance);
    }

    @Override
    public boolean canUse() {
        LivingEntity candidate = this.availableOwner();
        if (candidate == null || !this.isFartherThan(candidate, this.startDistance())) {
            return false;
        }
        this.owner = candidate;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.isStillWalking();
    }

    /** Read live, so a config reload changes how far he may stray without a restart. */
    private float startDistance() {
        return (float) Config.followRange;
    }
}
