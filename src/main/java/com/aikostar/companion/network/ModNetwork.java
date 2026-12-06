package com.aikostar.companion.network;

import com.aikostar.companion.Companion;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

/**
 * The mod's single packet channel.
 *
 * <p>Everything the companion does server-side used to be driven by the interaction itself, which
 * needs no network of its own. The action menu changes that: the panel is a client screen, and the
 * button the player presses there has to reach the server to mean anything.
 *
 * <p>Every message declares the one direction it may travel. Without it Forge accepts a packet both
 * ways, and on a LAN host (server running on {@code Dist.CLIENT}) a modified client could send a
 * server-to-client packet and have its client-only handler run on the server thread.
 */
public final class ModNetwork {
    private static final String VERSION = "3";

    private static final Optional<NetworkDirection> TO_SERVER = Optional.of(NetworkDirection.PLAY_TO_SERVER);
    private static final Optional<NetworkDirection> TO_CLIENT = Optional.of(NetworkDirection.PLAY_TO_CLIENT);

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(Companion.MOD_ID, "main"))
            .networkProtocolVersion(() -> VERSION)
            .clientAcceptedVersions(VERSION::equals)
            .serverAcceptedVersions(VERSION::equals)
            .simpleChannel();

    private ModNetwork() {
    }

    /** Called once from common setup; ids are positional and must not be reordered lightly. */
    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, GiveGiftPacket.class,
                GiveGiftPacket::encode, GiveGiftPacket::decode, GiveGiftPacket::handle, TO_SERVER);
        CHANNEL.registerMessage(id++, CredentialsPacket.class,
                CredentialsPacket::encode, CredentialsPacket::decode, CredentialsPacket::handle, TO_SERVER);
        CHANNEL.registerMessage(id++, BondPacket.class,
                BondPacket::encode, BondPacket::decode, BondPacket::handle, TO_CLIENT);
        CHANNEL.registerMessage(id++, AskQuestionPacket.class,
                AskQuestionPacket::encode, AskQuestionPacket::decode, AskQuestionPacket::handle, TO_SERVER);
        CHANNEL.registerMessage(id++, RecoveryPacket.class,
                RecoveryPacket::encode, RecoveryPacket::decode, RecoveryPacket::handle, TO_CLIENT);
        CHANNEL.registerMessage(id++, SetSkinPacket.class,
                SetSkinPacket::encode, SetSkinPacket::decode, SetSkinPacket::handle, TO_SERVER);
        CHANNEL.registerMessage(id++, UploadSkinPacket.class,
                UploadSkinPacket::encode, UploadSkinPacket::decode, UploadSkinPacket::handle, TO_SERVER);
        CHANNEL.registerMessage(id++, DeleteSkinPacket.class,
                DeleteSkinPacket::encode, DeleteSkinPacket::decode, DeleteSkinPacket::handle, TO_SERVER);
        CHANNEL.registerMessage(id++, RequestSkinPacket.class,
                RequestSkinPacket::encode, RequestSkinPacket::decode, RequestSkinPacket::handle, TO_SERVER);
        CHANNEL.registerMessage(id++, SkinDataPacket.class,
                SkinDataPacket::encode, SkinDataPacket::decode, SkinDataPacket::handle, TO_CLIENT);
        CHANNEL.registerMessage(id++, SkinCollectionPacket.class,
                SkinCollectionPacket::encode, SkinCollectionPacket::decode, SkinCollectionPacket::handle, TO_CLIENT);
    }
}
