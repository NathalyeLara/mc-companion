package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * Walks the companion to the nearest freshly dropped item and picks it up. He is curious rather than
 * greedy: if his hand is already full he swaps anyway, dropping what he was holding, whatever it was.
 */
public class PickupItemGoal extends Goal {
    private static final double SEARCH_RADIUS = 8.0D;
    private static final double PICKUP_DISTANCE_SQR = 1.5D * 1.5D;
    /** So um item recem-caido desperta a curiosidade; depois de 10s ele ja faz parte do cenario. */
    private static final int CURIOUS_WINDOW_TICKS = 200;

    private final CompanionEntity companion;
    private final double speedModifier;

    private ItemEntity target;
    /** O item largado na ultima troca, ignorado para ele nao pegar de volta o que acabou de soltar. */
    private ItemEntity ownDrop;

    public PickupItemGoal(CompanionEntity companion, double speedModifier) {
        this.companion = companion;
        this.speedModifier = speedModifier;
        // LOOK tambem: sem reservar a flag, o LookAtPlayerGoal roda junto e sobrescreve o olhar,
        // e ele tica depois (prioridade maior), entao o companion nunca olharia para o item.
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        List<ItemEntity> candidates = this.companion.level().getEntitiesOfClass(
                ItemEntity.class,
                this.companion.getBoundingBox().inflate(SEARCH_RADIUS),
                item -> item.isAlive()
                        && !item.hasPickUpDelay()
                        && item != this.ownDrop
                        && item.getAge() < CURIOUS_WINDOW_TICKS
                        && this.companion.wantsToPickUp(item.getItem()));
        this.target = candidates.stream()
                .min(Comparator.comparingDouble(this.companion::distanceToSqr))
                .orElse(null);
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        // Sem checar a idade de novo: um item que ficou velho no meio do caminho ainda vale a viagem.
        return this.target != null && this.target.isAlive();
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
            this.swapHeldItemFor(this.target);
        } else if (this.companion.getNavigation().isDone()) {
            this.companion.getNavigation().moveTo(this.target, this.speedModifier);
        }
    }

    /** Troca o que esta na mao pelo item do chao, largando o antigo no lugar. */
    private void swapHeldItemFor(ItemEntity pickup) {
        ItemStack wanted = pickup.getItem();
        ItemStack previous = this.companion.getHeldItem();

        this.companion.setHeldItem(wanted.copy());
        this.companion.take(pickup, wanted.getCount());
        pickup.discard();
        this.target = null;

        if (!previous.isEmpty()) {
            this.ownDrop = this.companion.spawnAtLocation(previous);
        }
    }
}
