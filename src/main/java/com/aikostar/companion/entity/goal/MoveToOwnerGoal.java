package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Shared plumbing for the goals that walk the companion over to its owner. Subclasses decide
 * <em>when</em> to walk — because the owner drifted out of range, because the companion is in
 * too good a mood to stay away — and inherit the walking itself.
 */
public abstract class MoveToOwnerGoal extends Goal {
    /** Ticks between two path recalculations, so a moving owner stays reachable. */
    private static final int REPATH_INTERVAL = 10;

    protected final CompanionEntity companion;
    private final double speedModifier;
    private final float stopDistance;

    /** The owner being walked to. Set by {@link #canUse()}, cleared by {@link #stop()}. */
    protected LivingEntity owner;
    private int repathCooldown;

    protected MoveToOwnerGoal(CompanionEntity companion, double speedModifier, float stopDistance) {
        this.companion = companion;
        this.speedModifier = speedModifier;
        this.stopDistance = stopDistance;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** The owner if one is present and worth walking to, or null. */
    protected LivingEntity availableOwner() {
        LivingEntity candidate = this.companion.getOwner();
        return candidate == null || candidate.isSpectator() ? null : candidate;
    }

    protected boolean isFartherThan(LivingEntity target, float distance) {
        return this.companion.distanceToSqr(target) > distance * distance;
    }

    /** True while the companion is still on its way and has not closed the gap yet. */
    protected boolean isStillWalking() {
        return this.owner != null
                && !this.companion.getNavigation().isDone()
                && this.isFartherThan(this.owner, this.stopDistance);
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
        this.repathCooldown = this.adjustedTickDelay(REPATH_INTERVAL);
        this.companion.getNavigation().moveTo(this.owner, this.speedModifier);
    }
}
