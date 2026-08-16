package com.aikostar.companion.entity.goal;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.mood.MoodAxis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

/**
 * Restless wandering: with nobody around and boredom at or above
 * {@link Config#boredomGoalThreshold}, the companion picks somewhere to go more often, and
 * farther away, than the idle stroll it does the rest of the time.
 *
 * <p>Extends {@link RandomStrollGoal} rather than {@code WaterAvoidingRandomStrollGoal} on
 * purpose: the latter forces the {@code noActionTime} check on, which switches strolling off
 * once no player has been near for 5 seconds — precisely the situation this goal exists for.
 * The water-avoiding position picking is kept by overriding {@link #getPosition()}.
 */
public class WanderWhenBoredGoal extends RandomStrollGoal {
    /** Vertical range for a wander target, matching the vanilla stroll goals. */
    private static final int VERTICAL_RANGE = 7;

    private final CompanionEntity companion;
    private final float ownerNearbyDistance;
    private final int wanderRadius;

    /**
     * @param interval average ticks between two wander targets; lower than the vanilla 120 so a
     *                 bored companion keeps moving
     * @param ownerNearbyDistance beyond this the owner counts as gone; a companion with no owner,
     *                            or whose owner is offline or in another dimension, always does
     * @param wanderRadius horizontal range for a wander target
     */
    public WanderWhenBoredGoal(CompanionEntity companion, double speedModifier, int interval,
                               float ownerNearbyDistance, int wanderRadius) {
        super(companion, speedModifier, interval, false);
        this.companion = companion;
        this.ownerNearbyDistance = ownerNearbyDistance;
        this.wanderRadius = wanderRadius;
    }

    /** Checks mood and company first: both are cheap next to picking a random reachable spot. */
    @Override
    public boolean canUse() {
        return this.isBored() && this.isOwnerAway() && super.canUse();
    }

    /** Boredom decays while wandering, and the owner may come back mid-walk; either ends it. */
    @Override
    public boolean canContinueToUse() {
        return this.isBored() && this.isOwnerAway() && super.canContinueToUse();
    }

    /** A walkable spot within {@link #wanderRadius}, falling back to any random spot. */
    @Override
    protected Vec3 getPosition() {
        Vec3 landing = LandRandomPos.getPos(this.mob, this.wanderRadius, VERTICAL_RANGE);
        return landing == null ? super.getPosition() : landing;
    }

    private boolean isBored() {
        return this.companion.getMood().get(MoodAxis.TEDIO) >= Config.boredomGoalThreshold;
    }

    private boolean isOwnerAway() {
        LivingEntity owner = this.companion.getOwner();
        return owner == null
                || this.companion.distanceToSqr(owner) > this.ownerNearbyDistance * this.ownerNearbyDistance;
    }
}
