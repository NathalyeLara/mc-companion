package com.aikostar.companion.bind;

import com.aikostar.companion.bond.Bond;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Whether a player has already summoned their Jester — the one-per-player, forever flag behind the
 * mask.
 *
 * <p>Stored in {@code player.getPersistentData()} under {@link Player#PERSISTED_NBT_TAG}, the same
 * place and for the same reason as {@link Bond}: Forge copies that subtag on {@code
 * PlayerEvent.Clone}, so the flag survives death and the trip back from the End without a handler
 * of ours. "Forever" is exactly what that persistence buys.
 *
 * <p><b>The flag is never cleared.</b> Not by the Jester dying — he comes back on his own — and not
 * by anything else. There is no unbinding, so this class deliberately has no {@code unbind}.
 *
 * <p>This class is meant to own this whole slice of the player's NBT, not just the boolean: the
 * dead Jester's tag and the revival count land here too, under their own keys.
 *
 * <p>Server side only. The client reads its copy out of {@code BondPacket}, never out of here.
 */
public final class JesterBind {
    /**
     * Key of the flag inside the persisted subtag, namespaced so it cannot collide with another mod
     * writing into the same shared tag.
     */
    private static final String KEY_BOUND = "companion:JesterBound";

    /**
     * Key of the <b>pending outcome</b> flag: set when the Jester is born, cleared when the little
     * bell reaches the owner's hands.
     *
     * <p>The summoning scene takes eleven seconds, and {@link #bind} happens on the first one. A
     * logout, a dimension change or a death anywhere in between would leave the player bound to a
     * Jester forever — the flag is written — but <b>without</b> the two first-meeting lines and
     * without the bell, which is the item the Q&amp;A screen is reached through. A summon is one per
     * player for all time, so the ending is owed as a debt until it is actually paid.
     */
    private static final String KEY_PENDING = "companion:JesterSummonPending";

    private JesterBind() {
    }

    /** Whether this player has already summoned their Jester. False for anyone who has not. */
    public static boolean isBound(ServerPlayer player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(KEY_BOUND);
    }

    /**
     * Marks the player as having summoned their Jester, and tells the client so the mask's tooltip
     * can change.
     *
     * <p>The sync rides on {@link Bond#sync}, which is the packet that already carries this
     * player's own state and already fires on login, dimension change and respawn — the three
     * moments where the client's copy would otherwise be stale.
     */
    public static void bind(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.putBoolean(KEY_BOUND, true);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
        Bond.sync(player);
    }

    /**
     * Whether this player is still owed the ending of their summoning — the two lines and the little
     * bell.
     */
    public static boolean isSummonPending(ServerPlayer player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(KEY_PENDING);
    }

    /**
     * Opens the debt, at the Jester's birth and in the same breath as {@link #bind}.
     *
     * <p>Not synced to the client: nothing over there reacts to it. The scene and its resumption are
     * server side from end to end.
     */
    public static void markSummonPending(ServerPlayer player) {
        setPending(player, true);
    }

    /** Pays the debt, on the tick the bell is handed over. */
    public static void clearSummonPending(ServerPlayer player) {
        setPending(player, false);
    }

    private static void setPending(ServerPlayer player, boolean pending) {
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.putBoolean(KEY_PENDING, pending);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
    }
}
