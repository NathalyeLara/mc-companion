package com.aikostar.companion.client;

import com.aikostar.companion.Companion;
import com.aikostar.companion.bond.BondTier;
import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * The client's copy of the player's own bond: the last value
 * {@link com.aikostar.companion.network.BondPacket} delivered.
 *
 * <p>The bond screen has to open with the Jester far away, dead or in an unloaded chunk, so it
 * cannot read the number off the entity, and it certainly cannot read the server's. This cache is
 * where it reads instead.
 *
 * <p>Cleared on logout, not only on login: without that, joining a second world shows the first
 * one's bond until the packet arrives, and the screen can be opened inside that window.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientBond {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Last bond the server sent. Client thread only. */
    private static int bond;

    /** Whether the server last reported this player as already having summoned their Jester. */
    private static boolean jesterBound;

    private ClientBond() {
    }

    /**
     * Whether the player has already summoned their Jester, as the server last reported it.
     *
     * <p>What the Jester Mask's tooltip reads to know whether it is still worth throwing. The flag
     * itself lives in the server's copy of the player NBT, which the client cannot see.
     */
    public static boolean isJesterBound() {
        return jesterBound;
    }

    /** The player's bond as the server last reported it. */
    public static int get() {
        return bond;
    }

    /** The tier {@link #get()} falls in — what the bond bar names on screen. */
    public static BondTier tier() {
        return BondTier.of(bond);
    }

    /** Called from the packet handler, on the client thread. */
    public static void set(int value, boolean bound) {
        bond = value;
        jesterBound = bound;
        LOGGER.debug("Client bond cache is now {} ({}), jester bound {}", bond, tier(), jesterBound);
    }

    /** The bond belongs to the world being left; the next one sends its own. */
    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        bond = 0;
        jesterBound = false;
    }
}
