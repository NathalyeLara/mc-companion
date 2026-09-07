package com.aikostar.companion.memory;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.gift.GiftReaction;
import com.aikostar.companion.gift.GiftTable;
import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Watches one companion and records its memorable events: protection, being attacked by its
 * owner, abandonment, companionship and the gifts it is handed.
 *
 * <p>Damage-driven triggers come in through {@link #onHurt} (the companion was hit) and
 * {@link #onOwnerFought} (the owner hit something), fired from the entity and from the Forge
 * events in {@link MemoryEventHandler}. The time-and-distance ones are evaluated in
 * {@link #tick()}, alongside the mood decay. Gifts come in through {@link #onGift}, driven by the
 * player right-clicking the companion with an item.
 *
 * <p>Every trigger records a {@link MemoryEntry} and nudges {@link MoodAxis#RELACAO} in
 * proportion to its weight, plus a few small deltas on the axes the event obviously touches.
 */
public class MemoryTriggers {
    /** How often the owner-proximity check runs; the timers advance by this much each time. */
    private static final int PROXIMITY_CHECK_INTERVAL = 20;
    /** Fraction of the protection weight scored for merely wounding the aggressor. */
    private static final float ASSIST_FACTOR = 0.5F;

    private static final String TAG_COMPANIONSHIP_TICKS = "CompanionshipTicks";
    private static final String TAG_ABSENCE_TICKS = "AbsenceTicks";

    private final CompanionEntity companion;

    /** Entity id of everything that hurt the companion recently, mapped to the game time of the hit. */
    private final Map<Integer, Long> aggressors = new HashMap<>();

    /** Ticks the owner has been continuously near, and continuously away. Only one runs at a time. */
    private int companionshipTicks;
    private int absenceTicks;

    private int attackCooldown;
    private int protectionCooldown;
    private int giftCooldown;

    public MemoryTriggers(CompanionEntity companion) {
        this.companion = companion;
    }

    /** Advances the cooldowns and the abandonment/companionship timers. Server side only. */
    public void tick() {
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.protectionCooldown > 0) {
            this.protectionCooldown--;
        }
        if (this.giftCooldown > 0) {
            this.giftCooldown--;
        }

        this.forgetOldAggressors();

        if (this.companion.tickCount % PROXIMITY_CHECK_INTERVAL != 0) {
            return;
        }

        if (this.companion.isOwnerNear()) {
            this.absenceTicks = 0;
            this.companionshipTicks += PROXIMITY_CHECK_INTERVAL;
            if (this.companionshipTicks >= Config.memoryCompanionshipTicks) {
                this.companionshipTicks = 0;
                this.record(MemoryType.CONVIVENCIA, Config.memoryCompanionshipWeight);
            }
        } else {
            this.companionshipTicks = 0;
            this.absenceTicks += PROXIMITY_CHECK_INTERVAL;
            if (this.absenceTicks >= Config.memoryAbsenceTicks) {
                this.absenceTicks = 0;
                this.record(MemoryType.ABANDONO, Config.memoryAbsenceWeight);
            }
        }
    }

    /**
     * The companion just took damage: from its owner that is an attack it remembers, from
     * anything else it is an aggressor the owner may still avenge.
     */
    public void onHurt(DamageSource source) {
        Entity attacker = source.getEntity();
        if (attacker == null) {
            return;
        }

        if (attacker instanceof Player player && player.getUUID().equals(this.companion.getOwnerUUID())) {
            if (this.attackCooldown <= 0) {
                this.attackCooldown = Config.memoryTriggerCooldownTicks;
                this.record(MemoryType.ATAQUE, Config.memoryAttackWeight);
            }
            return;
        }

        if (attacker instanceof LivingEntity) {
            this.aggressors.put(attacker.getId(), this.companion.level().getGameTime());
        }
    }

    /**
     * The owner hit (or killed) something. Only counts as protection when that something was
     * attacking the companion within the last few seconds; a kill scores full weight, a wound
     * scores {@link #ASSIST_FACTOR} of it and is rate-limited so one long fight is not logged
     * blow by blow.
     */
    public void onOwnerFought(LivingEntity victim, boolean killed) {
        if (!this.aggressors.containsKey(victim.getId())) {
            return;
        }

        if (killed) {
            this.aggressors.remove(victim.getId());
            this.record(MemoryType.PROTECAO, Config.memoryProtectionWeight);
            return;
        }

        if (this.protectionCooldown <= 0) {
            this.protectionCooldown = Config.memoryTriggerCooldownTicks;
            this.record(MemoryType.PROTECAO, Config.memoryProtectionWeight * ASSIST_FACTOR);
        }
    }

    /**
     * The companion was handed {@code stack}. Looks the item up in the gift table, logs the
     * memory with its weight and applies the emotions it stirs.
     *
     * @return the reaction, or null when a gift was accepted too recently for this one to count
     */
    public GiftReaction onGift(ItemStack stack) {
        if (this.giftCooldown > 0) {
            return null;
        }
        this.giftCooldown = Config.memoryGiftCooldownTicks;

        GiftReaction reaction = GiftTable.lookup(stack);
        // The one memory whose subject is obvious, and the most common one in the mod: a gift knows
        // what it was.
        this.record(MemoryType.PRESENTE, reaction.weight(), stack.getHoverName().getString());
        reaction.applyTo(this.companion.getMood());
        return reaction;
    }

    /** Drops the aggressors whose window expired, so an old fight cannot be avenged forever. */
    private void forgetOldAggressors() {
        if (this.aggressors.isEmpty()) {
            return;
        }

        long now = this.companion.level().getGameTime();
        Iterator<Map.Entry<Integer, Long>> iterator = this.aggressors.entrySet().iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().getValue() > Config.memoryProtectionWindowTicks) {
                iterator.remove();
            }
        }
    }

    /**
     * Logs the event and applies its relationship nudge plus the mood deltas of its type. Public
     * so the debug command can plant a memory that lands exactly like a real trigger.
     */
    public void record(MemoryType type, float weight) {
        this.record(type, weight, "");
    }

    /** The same, naming what the event was about. Only gifts have one; see {@link MemoryType}. */
    public void record(MemoryType type, float weight, String subject) {
        if (weight == 0.0F) {
            return;
        }

        MemoryEntry entry = this.companion.getMemories()
                .add(type, this.companion.level().getGameTime(), weight, subject);

        MoodState mood = this.companion.getMood();
        // Read back rather than assumed: the axis is clamped to 0-100, so what it accepts is not
        // always what it was offered, and only what it accepted may ever be forgiven.
        float before = mood.get(MoodAxis.RELACAO);
        mood.add(MoodAxis.RELACAO, MemoryEntry.clamp(weight) * Config.memoryRelationPerWeight);
        entry.takeDebt(mood.get(MoodAxis.RELACAO) - before);

        applyMoodDeltas(mood, type);
        this.repairWith(weight);
    }

    /**
     * Lets a good event buy off part of what a bad one is still costing: a share of {@code weight}
     * is spent wearing down the memories that heal, and whatever relationship that frees comes back
     * on the spot.
     *
     * <p>Making up for it is deliberately worth more than waiting it out. An attack fades on its own
     * at 0.01 points a minute — the slowest of every memory type, hours of play for a single blow —
     * so a player who hits their companion by accident and immediately hands it something it loves
     * should not be told, in effect, that the gesture counts for nothing. What the gesture cannot do
     * is erase a blow that landed at full force: a permanent memory is not on the table here any more
     * than it is for the clock.
     */
    private void repairWith(float weight) {
        if (weight <= 0.0F || Config.memoryReparationFactor <= 0.0F) {
            return;
        }

        float healed = this.companion.getMemories()
                .repair(MemoryEntry.clamp(weight) * Config.memoryReparationFactor);
        if (healed != 0.0F) {
            this.companion.getMood().add(MoodAxis.RELACAO, healed);
        }
    }

    /** The immediate emotional aftershock of an event, on top of the memory it leaves behind. */
    private static void applyMoodDeltas(MoodState mood, MemoryType type) {
        switch (type) {
            case PROTECAO -> {
                mood.add(MoodAxis.CONFIANCA, 6.0F);
                mood.add(MoodAxis.AFETO, 5.0F);
                mood.add(MoodAxis.FELICIDADE, 4.0F);
                mood.add(MoodAxis.MEDO, -5.0F);
            }
            case ATAQUE -> {
                mood.add(MoodAxis.MEDO, 10.0F);
                mood.add(MoodAxis.RESSENTIMENTO, 8.0F);
                mood.add(MoodAxis.TRISTEZA, 5.0F);
                mood.add(MoodAxis.CONFIANCA, -8.0F);
                mood.add(MoodAxis.AFETO, -5.0F);
            }
            case ABANDONO -> {
                mood.add(MoodAxis.TRISTEZA, 8.0F);
                mood.add(MoodAxis.TEDIO, 6.0F);
                mood.add(MoodAxis.RESSENTIMENTO, 4.0F);
                mood.add(MoodAxis.AFETO, -3.0F);
            }
            case CONVIVENCIA -> {
                mood.add(MoodAxis.AFETO, 4.0F);
                mood.add(MoodAxis.FELICIDADE, 4.0F);
                mood.add(MoodAxis.TEDIO, -10.0F);
                mood.add(MoodAxis.ANSIEDADE, -5.0F);
            }
            default -> {
                // PRESENTE carries its own deltas, straight from the gift table; see onGift.
            }
        }
    }

    /**
     * Writes the long-running timers. The aggressor list is deliberately left out: entity ids
     * do not survive a reload, and its window is only a few seconds anyway.
     */
    public void save(CompoundTag tag) {
        tag.putInt(TAG_COMPANIONSHIP_TICKS, this.companionshipTicks);
        tag.putInt(TAG_ABSENCE_TICKS, this.absenceTicks);
    }

    public void load(CompoundTag tag) {
        this.companionshipTicks = tag.getInt(TAG_COMPANIONSHIP_TICKS);
        this.absenceTicks = tag.getInt(TAG_ABSENCE_TICKS);
        this.aggressors.clear();
        this.attackCooldown = 0;
        this.protectionCooldown = 0;
        this.giftCooldown = 0;
    }

    /** Ticks spent so far in the current stretch near the owner (debug readout). */
    public int getCompanionshipTicks() {
        return this.companionshipTicks;
    }

    /** Ticks spent so far in the current stretch away from the owner (debug readout). */
    public int getAbsenceTicks() {
        return this.absenceTicks;
    }
}
