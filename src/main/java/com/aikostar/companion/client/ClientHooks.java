package com.aikostar.companion.client;

import com.aikostar.companion.client.screen.CompanionActionScreen;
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

    /** Records the bond the server just sent. */
    public static void setBond(int bond) {
        ClientBond.set(bond);
    }

    /** Puts the companion's action menu on screen. */
    public static void openActionMenu(CompanionEntity companion) {
        Minecraft.getInstance().setScreen(new CompanionActionScreen(companion));
    }
}
