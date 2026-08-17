package com.aikostar.companion.speech;

import com.aikostar.companion.Companion;
import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * The owner dies and the companion, if it was there to see it, says something about it.
 *
 * <p>Always, with no cooldown and no chance roll: dying is rare and loud, and a companion that
 * watches its owner die and says nothing reads as a broken mod rather than as tact. The one thing
 * it defers to is the shared silence floor — unlike the first meeting, dying happens again, so
 * swallowing the line because something was said two seconds ago costs nothing.
 *
 * <p>Written and not generated on purpose, and this is the occasion where that matters most. The
 * death screen is already up and the player wants the Respawn button; two seconds of waiting on a
 * network call that may fail anyway is exactly what ruins a dry "Oh." The line is the timing.
 *
 * <p>Server thread only.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DeathSpeech {
    /** The pool of lines about the owner dying. */
    private static final String POOL = "player_death";

    private DeathSpeech() {
    }

    @SubscribeEvent
    static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        for (CompanionEntity companion : witnesses(player)) {
            schedule(companion, player.server);
        }
    }

    /**
     * The companions of {@code player} that were close enough to have seen it happen.
     *
     * <p>The proximity rule is {@link CompanionEntity#isOwnerNear}'s — the same radius, read off the
     * same config — but it cannot be that method, and neither can
     * {@link CompanionEventLog#canSpeak}, which is built on it: both require a living owner, and by
     * the time this event fires the owner's health is already zero. Asking "is the owner alive" at
     * the moment of their death is a gate that can only ever answer no.
     */
    private static List<CompanionEntity> witnesses(ServerPlayer player) {
        double radius = Config.memoryProximityRadius;
        return player.level().getEntitiesOfClass(CompanionEntity.class,
                player.getBoundingBox().inflate(radius),
                companion -> player.getUUID().equals(companion.getOwnerUUID()));
    }

    /**
     * Puts the line a few ticks out, so it lands behind the death screen rather than under it.
     *
     * <p>A message sent in the same tick as the death races the packet that opens that screen, and
     * the player reads the line while their eye is on the Respawn button, or misses it entirely. The
     * delay is a config value ({@link Config#playerDeathDelayTicks}) because how long "a beat" is
     * can only be settled by dying a few times and watching the chat.
     *
     * <p>The wait is short enough that the owner is still on the death screen when the line arrives,
     * which is what makes it deliverable at all: the player entity is only replaced on respawn.
     * Should it slip past that anyway, {@link LocalSpeech#speak} finds no owner to talk to and drops
     * the line quietly, which is the right outcome for a comment that has gone stale.
     *
     * <p>The death is filed either way, so that a line generated an hour later can know the owner
     * died. Recorded and not offered: {@link CompanionEventLog#offer} would arm the AI's cooldown and
     * spend a quota token on a call nobody is going to make, and its gates would drop the event
     * outright — the owner is dead, which is exactly what {@link CompanionEventLog#canSpeak} reads as
     * nobody to talk to. Unlike the other written occasions it does not wait on the line reaching the
     * chat: dying has no cooldown and no chance roll holding it down, so there is no volume to keep
     * out of the log, and an owner who died while the floor was running still died. What never goes
     * in is the written line, which is dry on purpose and would teach the model to answer in "Oh."
     */
    private static void schedule(CompanionEntity companion, MinecraftServer server) {
        int delay = Math.max(0, Config.playerDeathDelayTicks);
        server.tell(new TickTask(server.getTickCount() + delay, () -> {
            if (!companion.isRemoved()) {
                companion.getEventLog().record(SpeechEvent.ownerDeath(companion.level().getGameTime()));
                LocalSpeech.speak(companion, POOL);
            }
        }));
    }
}
