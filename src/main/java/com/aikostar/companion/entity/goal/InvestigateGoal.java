package com.aikostar.companion.entity.goal;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.mood.MoodAxis;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumSet;
import java.util.List;

/**
 * A curious companion goes and has a look at whatever is nearby: a dropped item, or a block
 * worth noticing — a chest, a furnace, a spawner, a bed. It walks over, stares for a moment,
 * then loses interest and picks something else.
 *
 * <p>Runs only while curiosity is at or above {@link Config#curiosityGoalThreshold}.
 */
public class InvestigateGoal extends Goal {
    /** Vertical half-height of the search box; curiosity does not send it up cliffs. */
    private static final int VERTICAL_RANGE = 3;
    /** How close counts as having arrived and got a good look. */
    private static final double ARRIVAL_DISTANCE_SQR = 2.5D * 2.5D;
    /** How many recently visited spots to skip, so it does not stare at one chest forever. */
    private static final int RECENT_MEMORY = 8;

    private final CompanionEntity companion;
    private final double speedModifier;
    private final int horizontalRange;
    private final int cooldownTicks;
    private final int stareTicks;

    private final Deque<BlockPos> recent = new ArrayDeque<>();

    private BlockPos target;
    private boolean arrived;
    private int stareTicksLeft;
    private int cooldown;

    /**
     * @param horizontalRange how far around itself the companion looks for something interesting
     * @param cooldownTicks quiet time after each investigation
     * @param stareTicks how long it stands and looks once it gets there
     */
    public InvestigateGoal(CompanionEntity companion, double speedModifier, int horizontalRange,
                           int cooldownTicks, int stareTicks) {
        this.companion = companion;
        this.speedModifier = speedModifier;
        this.horizontalRange = horizontalRange;
        this.cooldownTicks = cooldownTicks;
        this.stareTicks = stareTicks;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            --this.cooldown;
            return false;
        }
        if (!this.isCurious()) {
            return false;
        }

        this.target = this.findTarget();
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.isCurious() || this.target == null) {
            return false;
        }
        // Two phases: walking there, then standing and looking. A path that runs out before it
        // arrives (blocked, unreachable) ends the trip rather than leaving it staring at nothing.
        return this.arrived ? this.stareTicksLeft > 0 : !this.companion.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.arrived = false;
        this.stareTicksLeft = this.stareTicks;
        this.companion.getNavigation().moveTo(
                this.target.getX() + 0.5D, this.target.getY(), this.target.getZ() + 0.5D, this.speedModifier);
    }

    @Override
    public void stop() {
        // Remembered even when the trip failed, so a spot it cannot reach is not retried at once.
        this.remember(this.target);
        this.target = null;
        this.arrived = false;
        this.cooldown = this.cooldownTicks;
        this.companion.getNavigation().stop();
    }

    @Override
    public void tick() {
        Vec3 centre = Vec3.atCenterOf(this.target);
        this.companion.getLookControl().setLookAt(centre.x, centre.y, centre.z);

        if (this.arrived) {
            --this.stareTicksLeft;
            return;
        }

        if (this.companion.distanceToSqr(centre.x, centre.y, centre.z) <= ARRIVAL_DISTANCE_SQR) {
            this.arrived = true;
            this.companion.getNavigation().stop();
        }
    }

    /** The closest thing worth a look: a loose item if there is one, otherwise a notable block. */
    private BlockPos findTarget() {
        BlockPos best = this.nearestLooseItem();
        double bestDistance = best == null ? Double.MAX_VALUE : this.distanceToSqr(best);

        BlockPos origin = this.companion.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-this.horizontalRange, -VERTICAL_RANGE, -this.horizontalRange),
                origin.offset(this.horizontalRange, VERTICAL_RANGE, this.horizontalRange))) {
            if (!this.isInteresting(pos)) {
                continue;
            }
            double distance = this.distanceToSqr(pos);
            if (distance < bestDistance) {
                bestDistance = distance;
                // betweenClosed reuses one mutable position, so it has to be copied to be kept.
                best = pos.immutable();
            }
        }
        return best;
    }

    private BlockPos nearestLooseItem() {
        List<ItemEntity> items = this.companion.level().getEntitiesOfClass(
                ItemEntity.class,
                this.companion.getBoundingBox().inflate(
                        this.horizontalRange, VERTICAL_RANGE, this.horizontalRange),
                item -> item.isAlive() && !this.recent.contains(item.blockPosition()));

        return items.stream()
                .min(Comparator.comparingDouble(this.companion::distanceToSqr))
                .map(ItemEntity::blockPosition)
                .orElse(null);
    }

    /**
     * Whether a block is worth walking over to. Having a block entity is the cheap stand-in for
     * "somebody built or placed this": chests, furnaces, spawners, signs, beds, campfires all
     * qualify, plain stone and dirt do not.
     */
    private boolean isInteresting(BlockPos pos) {
        return !this.recent.contains(pos) && this.companion.level().getBlockEntity(pos) != null;
    }

    private double distanceToSqr(BlockPos pos) {
        Vec3 centre = Vec3.atCenterOf(pos);
        return this.companion.distanceToSqr(centre.x, centre.y, centre.z);
    }

    private void remember(BlockPos pos) {
        if (pos == null) {
            return;
        }
        this.recent.addLast(pos);
        if (this.recent.size() > RECENT_MEMORY) {
            this.recent.removeFirst();
        }
    }

    private boolean isCurious() {
        return this.companion.getMood().get(MoodAxis.CURIOSIDADE) >= Config.curiosityGoalThreshold;
    }
}
