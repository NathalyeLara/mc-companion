package com.aikostar.companion.sound;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * The five groups of idle body sounds, each one sound event with its own volume and cooldown.
 *
 * <p>Which variant inside a group plays is not decided here: every group lists its files in
 * {@code sounds.json} and the engine draws one, so the Java side only ever picks a group.
 *
 * <p>Volume and range are the same decision. The events are registered as variable range, so the
 * volume passed to {@code playSound} sets how far the sound carries — 1.0 is worth about 16 blocks.
 * Sighs and breathing are quiet because they are meant to be intimate, not because they should be
 * hard to hear.
 */
public enum IdleSoundGroup {
    BELL("bell", ModSounds.BELL, () -> Config.bellVolume, () -> Config.bellCooldownTicks),
    SIGH("sigh", ModSounds.SIGH, () -> Config.sighVolume, () -> Config.sighCooldownTicks),
    BREATHING("breathing", ModSounds.BREATHING, () -> Config.breathingVolume, () -> Config.breathingCooldownTicks),
    WHISTLING("whistling", ModSounds.WHISTLING, () -> Config.whistlingVolume, () -> Config.whistlingCooldownTicks),
    HUMMING("humming", ModSounds.HUMMING, () -> Config.hummingVolume, () -> Config.hummingCooldownTicks);

    /**
     * Pitch is fixed. Random pitch to disguise repetition is a deliberate non-decision: if the
     * bells start to grate, that is the first thing to try.
     */
    private static final float PITCH = 1.0F;

    private final String key;
    private final RegistryObject<SoundEvent> event;
    private final Supplier<Float> volume;
    private final Supplier<Integer> cooldownTicks;

    IdleSoundGroup(String key, RegistryObject<SoundEvent> event, Supplier<Float> volume,
                   Supplier<Integer> cooldownTicks) {
        this.key = key;
        this.event = event;
        this.volume = volume;
        this.cooldownTicks = cooldownTicks;
    }

    public String getKey() {
        return key;
    }

    /**
     * How long this group has to stay quiet after it plays. Read live from the config rather than
     * captured, so raising a cooldown to calibrate the cadence takes effect on the next reload.
     */
    public int getCooldownTicks() {
        return cooldownTicks.get();
    }

    /** The group with this key, or null — used by the debug command to reject a typo. */
    public static IdleSoundGroup byKey(String key) {
        for (IdleSoundGroup group : values()) {
            if (group.key.equals(key)) {
                return group;
            }
        }
        return null;
    }

    /**
     * Plays this group at the companion, for everyone in range rather than only the owner — a
     * companion audible to one player would read as a hallucination, not as a creature.
     *
     * <p>Category is {@code NEUTRAL} (the "Friendly Creatures" slider) rather than {@code AMBIENT},
     * so that someone turning ambient noise down to escape cave sounds does not silence the
     * companion along with it.
     */
    public void playAt(CompanionEntity companion) {
        companion.level().playSound(null, companion.getX(), companion.getY(), companion.getZ(),
                event.get(), SoundSource.NEUTRAL, volume.get(), PITCH);
    }
}
