package com.aikostar.companion.entity.goal;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.mood.MoodAxis;
import net.minecraft.world.entity.LivingEntity;

/**
 * A companion whose happiness is at or above {@link Config#happinessGoalThreshold} keeps coming
 * back to its owner on its own, closing to well inside the distance {@link FollowOwnerGoal}
 * would settle for.
 *
 * <p>The cooldown after each trip is what makes this read as spontaneous rather than clingy: the
 * companion wanders off with the stroll goal, then bounces back a few seconds later.
 */
public class ApproachOwnerGoal extends MoveToOwnerGoal {
    private final float startDistance;
    private final int cooldownTicks;

    private int cooldown;

    /**
     * @param stopDistance how close the happy companion wants to get
     * @param startDistance how far the owner must drift before it comes over again
     * @param cooldownTicks quiet time after each approach, so it does not glue itself to the owner
     */
    public ApproachOwnerGoal(CompanionEntity companion, double speedModifier, float stopDistance,
                             float startDistance, int cooldownTicks) {
        super(companion, speedModifier, stopDistance);
        this.startDistance = startDistance;
        this.cooldownTicks = cooldownTicks;
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            --this.cooldown;
            return false;
        }
        if (!this.isHappy()) {
            return false;
        }

        LivingEntity candidate = this.availableOwner();
        if (candidate == null || !this.isFartherThan(candidate, this.startDistance)) {
            return false;
        }
        this.owner = candidate;
        return true;
    }

    /** Happiness decays while walking, so a mood that fades mid-trip ends the trip. */
    @Override
    public boolean canContinueToUse() {
        return this.isHappy() && this.isStillWalking();
    }

    @Override
    public void stop() {
        super.stop();
        this.cooldown = this.cooldownTicks;
    }

    private boolean isHappy() {
        return this.companion.getMood().get(MoodAxis.FELICIDADE) >= Config.happinessGoalThreshold;
    }
}
