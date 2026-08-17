package com.aikostar.companion.entity.goal;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Holding the owner's gaze: once the owner has aimed at the companion for {@link Config#stareTicks}
 * without a break, the companion looks back for up to {@link Config#stareBackTicks}.
 *
 * <p>Rides on the streak {@link com.aikostar.companion.speech.StareSpeech} already measures, rather
 * than casting the same ray a second time, so the two answer to exactly the same notion of a stare —
 * with the crosshair on the body, from inside {@link Config#stareRange}, and not through a wall.
 * They are otherwise independent: this goal ignores the speech cooldown, the silence floor and the
 * chance roll entirely, because looking up is free and a companion that only meets the owner's eyes
 * when it also has a line ready would look away mid-stare for reasons the player cannot see.
 *
 * <p>The seven seconds are a ceiling and not a duration: the goal runs while the streak sits inside
 * the window between the fourth second and the eleventh, so a player who keeps staring gets the
 * stare broken off — which is what a stare-out looks like — and cannot start another one without
 * looking away first, since only that resets the streak to zero.
 *
 * <p>Takes {@link Goal.Flag#LOOK} alone. It does not move the companion, so following, fleeing and
 * everything else carry on underneath it; it only outranks the idle looking around.
 */
public class StareBackGoal extends Goal {
    /** How far the head may turn per tick, matching the vanilla look-at goals. */
    private static final float MAX_TURN_DEGREES = 30.0F;

    private final CompanionEntity companion;

    public StareBackGoal(CompanionEntity companion) {
        this.companion = companion;
        this.setFlags(EnumSet.of(Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.companion.getOwner() != null && this.isInsideWindow();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity owner = this.companion.getOwner();
        // The streak is measured on the server tick and this on the goal tick, so the owner can
        // have logged out in between; the window check already vouched for them being near.
        if (owner != null) {
            this.companion.getLookControl().setLookAt(
                    owner.getX(), owner.getEyeY(), owner.getZ(), MAX_TURN_DEGREES, MAX_TURN_DEGREES);
        }
    }

    /**
     * Whether the streak is past the point where the stare is noticed and not yet past the point
     * where the companion gives up on it. With {@code stareBackTicks} at zero the window is empty,
     * which is how the config switches the whole behaviour off.
     */
    private boolean isInsideWindow() {
        int streak = this.companion.getStareSpeech().getAimStreak();
        return streak >= Config.stareTicks && streak < Config.stareTicks + Config.stareBackTicks;
    }
}
