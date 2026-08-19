package com.aikostar.companion.speech;

import com.aikostar.companion.Companion;
import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
 * <p><b>Which is why the line waits for the respawn and is not merely delayed.</b> A line put in
 * the chat while the death screen is up is a line nobody reads: the screen covers the chat, and by
 * the time the player has clicked Respawn the message has faded out of the visible log. Any fixed
 * delay has the same problem, because how long somebody sits on that screen is not a number this
 * mod knows — it is two seconds for one player and thirty for the next. The respawn is the event
 * that actually means "there is a chat on screen again", so that is what the line is hung on.
 *
 * <p>The death itself is filed the moment it happens, and only the line waits. The two are
 * different things: the event is context for a line the model may generate an hour later, and it
 * describes a death that has already occurred whether or not the player has pressed the button
 * yet.
 *
 * <p>Server thread only.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DeathSpeech {
    /** The pool of lines about the owner dying. */
    private static final String POOL = "player_death";

    /**
     * Who watched whom die and still owes them a line, by the dead player's id.
     *
     * <p>Static rather than a flag on the companion because the pair is what is being remembered,
     * and the companion may be miles away or in an unloaded chunk by the time the player respawns.
     * Every entry leaves by one of two doors — the respawn that spends it, or the logout that
     * throws it away — so a player who quits to the title screen from the death screen does not
     * come back hours later to a comment about it.
     */
    private static final Map<UUID, List<CompanionEntity>> owed = new HashMap<>();

    private DeathSpeech() {
    }

    @SubscribeEvent
    static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        List<CompanionEntity> witnesses = witnesses(player);
        if (witnesses.isEmpty()) {
            return;
        }

        // Filed now, spoken later. Recorded and not offered: CompanionEventLog#offer would arm the
        // AI's cooldown and spend a quota token on a call nobody is going to make, and its gates
        // would drop the event outright — the owner is dead, which is exactly what canSpeak() reads
        // as nobody to talk to. What never goes in is the written line, which is dry on purpose and
        // would teach the model to answer in "Oh."
        for (CompanionEntity companion : witnesses) {
            companion.getEventLog().record(SpeechEvent.ownerDeath(companion.level().getGameTime()));
        }
        owed.put(player.getUUID(), witnesses);
    }

    /**
     * The respawn: the first moment the player has a chat in front of them again, and so the first
     * moment a line about their death can be read rather than merely sent.
     *
     * <p>The respawned {@link ServerPlayer} is a different object from the one that died, and it is
     * handed to {@link LocalSpeech#speak(CompanionEntity, String, ServerPlayer)} directly. Looking
     * the owner up off the companion would search the companion's level, which is the level the
     * death happened in — a bed in the Nether or a death in the End puts the player somewhere else
     * entirely, and the lookup would come back empty exactly when the line is due.
     *
     * <p>Distance is deliberately not checked here. Proximity was the question at the moment of
     * death, and it was answered then: this companion saw it. Where the world chose to put the
     * player afterwards says nothing about whether the remark is owed.
     */
    @SubscribeEvent
    static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        List<CompanionEntity> witnesses = owed.remove(player.getUUID());
        if (witnesses == null) {
            return;
        }

        for (CompanionEntity companion : witnesses) {
            // Dead, despawned, or gone with its chunk between the death and the respawn. A
            // companion that is no longer there has nothing left to say about it.
            if (!companion.isRemoved()) {
                LocalSpeech.speak(companion, POOL, player);
            }
        }
    }

    /**
     * Quitting from the death screen drops the debt.
     *
     * <p>Logging back in respawns the player without a respawn event, so an entry left here would
     * sit until the next death and then be spent on it, and it would hold a reference to a
     * companion from a session that is over.
     */
    @SubscribeEvent
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        owed.remove(event.getEntity().getUUID());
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
        return new ArrayList<>(player.level().getEntitiesOfClass(CompanionEntity.class,
                player.getBoundingBox().inflate(radius),
                companion -> player.getUUID().equals(companion.getOwnerUUID())));
    }
}
