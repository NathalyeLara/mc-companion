package com.aikostar.companion.speech;

import com.aikostar.companion.Companion;
import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;

/**
 * Watches what the owner is holding and has the companion react to the moment a weapon comes out.
 *
 * <p>This is not the gift trigger wearing a different hat. "I hope you know how to use that." is
 * about watching someone draw a sword in front of you, not about being handed one, and the two
 * never collide: a gift goes to the AI through {@link CompanionEventLog}, this stays local.
 *
 * <p>What fires it is the <em>change</em>, not the holding. A companion that commented every time it
 * looked at a drawn sword would talk over a whole fight; here, drawing it is the event and swapping
 * two swords is not an event at all. Two things then hold the volume down. The 60% chance is there
 * because reaching for a sword is half reflex — the player often means nothing by it — and the
 * per-type cooldown is what stops sword → pickaxe → sword from becoming a lever the player can pump.
 * The cooldowns are per type on purpose: drawing the bow right after a line about the sword is a
 * different thing to say, and it should get to say it.
 *
 * <p>Weapons are recognised by item tag ({@code companion:weapon_sword}, {@code companion:weapon_bow}),
 * so a modded sword that declares itself one is a sword here too, and a pack can add anything else
 * without touching the mod. Same instinct as {@link StructureTrigger}, which hardcodes no structure.
 *
 * <p>Nothing here persists: a cooldown that outlived a restart would buy nothing, and the first look
 * after loading is only a baseline, so logging back in next to an already-armed owner says nothing.
 *
 * <p>Server thread only.
 */
public class WeaponSpeech {
    /**
     * How often the owner's main hand is read. Twice a second — this is a tag lookup on one item
     * stack, but drawing a weapon is a deliberate act and half a second late still reads as an
     * answer to it.
     */
    private static final int CHECK_INTERVAL = 10;

    /**
     * Offset inside {@link #CHECK_INTERVAL}, so this check shares a tick with neither the biome one
     * (every 20 from zero) nor the structure one (every 40 from ten).
     */
    private static final int CHECK_PHASE = 5;

    /** {@link #lastSpoken} while a type has never been spoken about, so no cooldown applies. */
    private static final long NEVER_SPOKE = Long.MIN_VALUE;

    /** The kinds of weapon the companion has something of its own to say about. */
    public enum Weapon {
        SWORD("weapon_sword"),
        BOW("weapon_bow");

        private final String pool;
        private final TagKey<Item> tag;

        Weapon(String pool) {
            this.pool = pool;
            // The tag is named after the pool because they are the same idea seen twice: the items
            // that count as this weapon, and the lines said about it.
            this.tag = ItemTags.create(new ResourceLocation(Companion.MOD_ID, pool));
        }

        public String pool() {
            return this.pool;
        }

        /** The bare noun for the event log, {@code "sword"} out of the {@code weapon_sword} pool. */
        String subject() {
            return this.pool.substring("weapon_".length());
        }

        /** The kind {@code stack} counts as, or null when it is not a weapon we speak about. */
        static Weapon of(ItemStack stack) {
            if (stack.isEmpty()) {
                return null;
            }
            for (Weapon weapon : values()) {
                if (stack.is(weapon.tag)) {
                    return weapon;
                }
            }
            return null;
        }
    }

    private final CompanionEntity companion;

    /** Game time of the last line about each kind, indexed by ordinal. */
    private final long[] lastSpoken = new long[Weapon.values().length];

    /** What the owner was holding at the last look, null for anything that is not a weapon. */
    private Weapon held;

    /**
     * Whether {@link #held} is an observation at all.
     *
     * <p>Without it, "null" would mean both "empty handed" and "have not looked yet", and a
     * companion loading in next to an owner who is already holding a sword would read that as the
     * sword being drawn right then. The first look after loading — or after the owner walks back
     * into range — only records; the line waits for an actual change.
     */
    private boolean looked;

    public WeaponSpeech(CompanionEntity companion) {
        this.companion = companion;
        Arrays.fill(this.lastSpoken, NEVER_SPOKE);
    }

    /** Reads the owner's main hand on its interval and speaks on the change. Server side only. */
    public void tick() {
        if (this.companion.tickCount % CHECK_INTERVAL != CHECK_PHASE) {
            return;
        }

        // Out of range is not "put the weapon away": the companion simply cannot see the owner's
        // hands, so it stops looking and the next look is a baseline again. Whatever the owner did
        // with their inventory across the field was not something the companion witnessed.
        if (!this.companion.getEventLog().canSpeak()) {
            this.looked = false;
            return;
        }

        LivingEntity owner = this.companion.getOwner();
        if (owner == null) {
            this.looked = false;
            return;
        }

        Weapon drawn = Weapon.of(owner.getMainHandItem());
        boolean changed = this.looked && drawn != null && drawn != this.held;
        this.held = drawn;
        this.looked = true;

        if (changed) {
            this.trySpeak(drawn);
        }
    }

    /**
     * Rolls the chance and says the line, if this kind's cooldown has run out.
     *
     * <p>The cooldown is armed only by a line that reached the chat. One the silence floor swallowed
     * was never heard, and charging five minutes of quiet for it would let the other speech systems
     * mute this one by accident — the same rule {@link IdleChatter} follows.
     *
     * <p>The same line that arms the cooldown files the event, so the model knows the owner drew
     * something. Recorded and not offered: {@link CompanionEventLog#offer} would arm the AI's own
     * cooldown and spend a quota token on a call nobody is going to make. The written line stays out
     * of the log — it is telegraphic on purpose, and feeding it back would teach the model to answer
     * in "Hmm."
     *
     * <p>Filing it behind the chance roll rather than on the draw itself is deliberate: the log holds
     * what the companion reacted to, and a sword drawn during the 40% it says nothing about is a
     * sword it did not notice.
     */
    private void trySpeak(Weapon weapon) {
        if (this.isOnCooldown(weapon)) {
            return;
        }

        RandomSource random = this.companion.level().getRandom();
        if (random.nextFloat() >= Config.weaponChance) {
            return;
        }

        if (LocalSpeech.speak(this.companion, weapon.pool())) {
            long now = this.companion.level().getGameTime();
            this.lastSpoken[weapon.ordinal()] = now;
            this.companion.getEventLog().record(SpeechEvent.ownerWeapon(weapon.subject(), now));
        }
    }

    /**
     * Whether this kind's cooldown is still running. Tolerates a stamp in the future the way the
     * other speech cooldowns do: a world restored from a backup runs the game time backwards, and
     * that must not mute the companion until the clock catches up again.
     */
    private boolean isOnCooldown(Weapon weapon) {
        long last = this.lastSpoken[weapon.ordinal()];
        if (last == NEVER_SPOKE) {
            return false;
        }
        long elapsed = this.companion.level().getGameTime() - last;
        return elapsed >= 0 && elapsed < Config.weaponCooldownTicks;
    }

    /** The weapon the owner was last seen holding, or null for none. Debug readout. */
    public Weapon getHeld() {
        return this.looked ? this.held : null;
    }
}
