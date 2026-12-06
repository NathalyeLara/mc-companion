package com.aikostar.companion.entity.goal;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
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
    /**
     * Quantos itens largados por ele mesmo ele continua reconhecendo. Lembrar so do ultimo nao
     * bastava: com dois itens no chao e um na mao, cada troca larga um item novo — recem-caido,
     * portanto curioso de novo — e o anterior sai da memoria, entao ele revezava entre os tres
     * para sempre. Oito cobre qualquer pilha que um jogador largue de uma vez.
     */
    private static final int REMEMBERED_DROPS = 8;
    /** Pausa depois de uma troca, para a curiosidade nao virar uma corrida de um item ao outro. */
    private static final int SWAP_COOLDOWN_TICKS = 5 * 20;

    private final CompanionEntity companion;
    private final double speedModifier;

    private ItemEntity target;
    /** Os itens que ele mesmo largou, ignorados para ele nao pegar de volta o que acabou de soltar. */
    private final Deque<ItemEntity> ownDrops = new ArrayDeque<>();
    private int cooldown;

    public PickupItemGoal(CompanionEntity companion, double speedModifier) {
        this.companion = companion;
        this.speedModifier = speedModifier;
        // LOOK tambem: sem reservar a flag, o LookAtPlayerGoal roda junto e sobrescreve o olhar,
        // e ele tica depois (prioridade maior), entao o companion nunca olharia para o item.
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            --this.cooldown;
            return false;
        }
        // Durante uma acao o martelo esta na mao e o item de antes esta guardado: trocar agora
        // largaria o martelo no chao, e o sheatheHammer() apagaria o item recem-pego no fim.
        if (this.companion.isPerformingAction()) {
            return false;
        }

        this.forgetDeadDrops();
        List<ItemEntity> candidates = this.companion.level().getEntitiesOfClass(
                ItemEntity.class,
                this.companion.getBoundingBox().inflate(SEARCH_RADIUS),
                item -> item.isAlive()
                        && !item.hasPickUpDelay()
                        && !this.isOwnDrop(item)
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
        // A acao pode comecar com a goal ja andando ate o item; para na hora pelo mesmo motivo do canUse.
        return this.target != null && this.target.isAlive() && !this.companion.isPerformingAction();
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
        this.cooldown = SWAP_COOLDOWN_TICKS;

        if (!previous.isEmpty()) {
            this.remember(this.companion.spawnAtLocation(previous));
        }
    }

    private boolean isOwnDrop(ItemEntity item) {
        return this.ownDrops.contains(item);
    }

    /** Guarda mais um drop proprio, esquecendo o mais antigo quando a fila enche. */
    private void remember(ItemEntity drop) {
        if (drop == null) {
            return;
        }
        this.ownDrops.addLast(drop);
        while (this.ownDrops.size() > REMEMBERED_DROPS) {
            this.ownDrops.removeFirst();
        }
    }

    /** Solta as referencias de drops que ja sumiram, para a goal nao segurar entidades mortas. */
    private void forgetDeadDrops() {
        this.ownDrops.removeIf(drop -> !drop.isAlive());
    }
}
