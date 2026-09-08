package com.aikostar.companion.client;

import com.aikostar.companion.client.screen.CompanionActionScreen;
import com.aikostar.companion.client.screen.CompanionBondScreen;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.client.Minecraft;

/**
 * The client-only side of things the common code needs to ask for.
 *
 * <p>Reached exclusively through {@code DistExecutor}, so that a dedicated server never loads this
 * class and never sees the {@code net.minecraft.client} types in its signatures.
 */
public final class ClientHooks {
    private ClientHooks() {
    }

    /** Records the bond and bind flag the server just sent. */
    public static void setBond(int bond, boolean jesterBound) {
        ClientBond.set(bond, jesterBound);
    }

    /** Records how much of the Jester's recovery the server says is left. */
    public static void setRecovery(int ticks) {
        ClientRecovery.set(ticks);
    }

    /** Whether the server has told this client the player already summoned their Jester. */
    public static boolean isJesterBound() {
        return ClientBond.isJesterBound();
    }

    /** Puts the companion's action menu on screen. */
    public static void openActionMenu(CompanionEntity companion) {
        Minecraft.getInstance().setScreen(new CompanionActionScreen(companion));
    }

    /** Puts the bond screen on screen, opened from the small bell. */
    public static void openBondScreen() {
        CompanionBondScreen.open();
    }
}
