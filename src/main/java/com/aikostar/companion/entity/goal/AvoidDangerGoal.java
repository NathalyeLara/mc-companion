package com.aikostar.companion.entity.goal;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.mood.MoodAxis;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.Enemy;

/**
 * Backs the companion away from hostile mobs while its fear is at or above
 * {@link Config#fearGoalThreshold}. Below that it holds its ground and the goal never runs, so
 * the same creeper is terrifying or ignorable depending on how the companion feels.
 *
 * <p>The fleeing itself is vanilla {@link AvoidEntityGoal} behaviour: pick a spot away from the
 * threat, path to it, and break into a sprint once the threat is within seven blocks.
 */
public class AvoidDangerGoal extends AvoidEntityGoal<Mob> {
    private final CompanionEntity companion;

    /**
     * @param maxDistance how close a hostile mob has to be before it is worth fleeing
     * @param walkSpeedModifier pace while retreating
     * @param sprintSpeedModifier pace once the threat closes in
     */
    public AvoidDangerGoal(CompanionEntity companion, float maxDistance,
                           double walkSpeedModifier, double sprintSpeedModifier) {
        // Mob.class rather than Monster.class: the Enemy interface also covers the hostiles that
        // are not Monsters (slimes, ghasts, hoglins), and those are just as worth running from.
        super(companion, Mob.class, maxDistance, walkSpeedModifier, sprintSpeedModifier,
                target -> target instanceof Enemy);
        this.companion = companion;
    }

    /** Checks the mood first: a calm companion skips the entity scan entirely. */
    @Override
    public boolean canUse() {
        return this.isAfraid() && super.canUse();
    }

    /** Fear decays while fleeing, so calming down mid-retreat ends the flight. */
    @Override
    public boolean canContinueToUse() {
        return this.isAfraid() && super.canContinueToUse();
    }

    private boolean isAfraid() {
        return this.companion.getMood().get(MoodAxis.MEDO) >= Config.fearGoalThreshold;
    }
}
