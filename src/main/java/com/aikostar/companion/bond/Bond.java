package com.aikostar.companion.bond;

import com.aikostar.companion.Companion;
import com.aikostar.companion.bind.JesterBind;
import com.aikostar.companion.network.BondPacket;
import com.aikostar.companion.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/**
 * The bond between a player and their companion: one number from 0 to {@link #MAX} that only ever
 * goes up, and which decides the tier of the Q&amp;A menu's answers.
 *
 * <p><b>The bond is the accumulated history. The mood is the weather right now.</b>
 * {@link com.aikostar.companion.mood.MoodAxis#RELACAO} stays the volatile axis that feeds prompts,
 * idle lines and the acquaintance level; it rises and falls with the memory log. The bond records
 * what the two of them have already lived through together. Hitting the Jester or starving it does
 * not take bond away — that is already punished on the mood axes, which are the system built for
 * it. A bond that could fall would just be a second mood meter.
 *
 * <p><b>It lives on the player, not on the entity.</b> The bond belongs to the relationship, not to
 * the body: if the Jester dies and is summoned again the bond should not reset, and the screen has
 * to open with the Jester far away or in an unloaded chunk, which is only possible while the value
 * does not depend on the entity being alive.
 *
 * <p>Stored in {@code player.getPersistentData()} under {@link Player#PERSISTED_NBT_TAG}, which
 * Forge copies on {@code PlayerEvent.Clone} — so the bond survives death and the trip back from the
 * End with no handler of ours. A capability would give the same result for the price of a provider,
 * an attach registration, a clone handler and its own serialisation: four pieces to hold one int.
 *
 * <p>Server side only. The client reads its copy out of a sync packet, never out of this class.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Bond {
    /** Highest bond a player can reach. */
    public static final int MAX = 1000;

    /**
     * Bond for a helping he actually swallows, paid in {@code CompanionEntity.receiveGift}.
     *
     * <p><b>These three numbers plus the {@code +1} of a menu question are one sum, not four
     * knobs.</b> Moving any of them alone breaks the pacing in silence:
     * <ul>
     *   <li>companionship alone is {@code 12/h}, i.e. <b>~83 hours</b> to reach {@link #MAX} —
     *       standing next to him is deliberately not a route;</li>
     *   <li>actually playing and interacting is {@code ~40/h}, i.e. <b>~25 hours</b>, which is the
     *       target;</li>
     *   <li>leaving the {@link BondTier#LOW} tier (150) is <b>~6 hours</b>, because that tier is
     *       the hostile one and being stuck in it wears thin.</li>
     * </ul>
     */
    public static final int FOOD_GAIN = 2;

    /**
     * Bond for a non-edible present. Paid even for a present {@code GiftTable} calls offensive —
     * see the sum on {@link #FOOD_GAIN}.
     */
    public static final int GIFT_GAIN = 3;

    /** Bond for each unbroken {@link #COMPANIONSHIP_TICKS} spent near the owner. */
    public static final int COMPANIONSHIP_GAIN = 1;

    /**
     * Five minutes in ticks: the stretch of continuous company {@link #COMPANIONSHIP_GAIN} pays for.
     */
    public static final int COMPANIONSHIP_TICKS = 5 * 60 * 20;

    /**
     * Key of the bond inside the persisted subtag, namespaced so it cannot collide with another
     * mod writing into the same shared tag.
     */
    private static final String KEY = "companion:Bond";

    private Bond() {
    }

    /** The player's bond, 0 for anyone who has none stored — which is where everyone starts. */
    public static int get(ServerPlayer player) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        return clamp(persisted.getInt(KEY));
    }

    /**
     * Forces the bond to an exact value, clamped to 0..{@link #MAX}, and tells the client.
     *
     * <p>Unlike {@link #add}, this <em>may</em> go down: {@code /companion bond set 0} is the only
     * way to see the {@code LOW} tier a second time, and calibrating the written answers by ear
     * would otherwise cost a fresh world.
     *
     * <p>A value that does not actually change sends nothing.
     */
    public static void set(ServerPlayer player, int bond) {
        int value = clamp(bond);
        if (value == get(player)) {
            return;
        }

        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.putInt(KEY, value);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
        sync(player);
    }

    /**
     * Adds to the bond, clamped at {@link #MAX}.
     *
     * <p><b>A negative delta is ignored, not subtracted.</b> That is not defensiveness, it is the
     * rule of the system: the bond never falls. Refusing the sign here and saying why is cheaper
     * than hunting down later whoever called this with it flipped.
     */
    public static void add(ServerPlayer player, int delta) {
        if (delta <= 0) {
            return;
        }
        set(player, get(player) + delta);
    }

    /** The tier the player's bond currently falls in. */
    public static BondTier tier(ServerPlayer player) {
        return BondTier.of(get(player));
    }

    /**
     * Sends the player their own bond.
     *
     * <p>Sent from inside {@link #set} rather than from each caller. It is one packet per gain — a
     * few a minute at worst, carrying a single int — and the alternative is that every future
     * source of bond has to remember to sync. Forgetting once would give a bar that only updates
     * after a relog, which is the kind of bug nobody manages to reproduce.
     */
    public static void sync(ServerPlayer player) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new BondPacket(get(player), JesterBind.isBound(player)));
    }

    /**
     * The three transitions where the client rebuilds the player and the cache dies with it.
     *
     * <p>Login is the first fill; the dimension change and the respawn are re-fills, not changes —
     * without them the bar reads 0 in the Nether and after every death.
     */
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        syncIfServerPlayer(event);
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        syncIfServerPlayer(event);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        syncIfServerPlayer(event);
    }

    private static void syncIfServerPlayer(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    private static int clamp(int bond) {
        return Math.max(0, Math.min(MAX, bond));
    }
}
