package com.aikostar.companion.client.skin;

import com.aikostar.companion.Companion;
import com.aikostar.companion.ServerConfig;
import com.aikostar.companion.network.ModNetwork;
import com.aikostar.companion.network.RequestSkinPacket;
import com.aikostar.companion.skin.JesterSkins;
import com.aikostar.companion.skin.SkinCollection;
import com.aikostar.companion.skin.SkinImage;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Everything the client knows about uploaded skins: the player's own collection (as the server last
 * sent it) and the textures of every uploaded skin it has had to draw.
 *
 * <p>A texture comes from, in order: memory; the local cache in
 * {@code <gameDir>/companion_skin_cache/<hash>.png}; the server, through a
 * {@link RequestSkinPacket}. Until it is there the caller gets nothing and draws the default skin.
 * One request per hash at a time — rendering asks every frame, the network is asked once.
 *
 * <p>Client thread only.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientSkins {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** How long a request (or a "does not exist") holds off asking again for the same hash. */
    private static final long RETRY_MILLIS = 10_000L;

    /** A texture that is ready to draw. */
    public record Loaded(ResourceLocation texture, boolean slim) {
    }

    private static List<SkinCollection.Entry> collection = List.of();
    private static final Map<String, Loaded> TEXTURES = new HashMap<>();
    /** Hash → time before which it is not asked for again (pending, or reported missing). */
    private static final Map<String, Long> HOLD = new HashMap<>();

    private ClientSkins() {
    }

    /** Whether the world being played allows uploaded skins, as synced from its server config. */
    public static boolean customAllowed() {
        return ServerConfig.allowCustomSkins();
    }

    public static List<SkinCollection.Entry> collection() {
        return collection;
    }

    public static Optional<SkinCollection.Entry> inCollection(String hash) {
        return collection.stream().filter(entry -> entry.hash().equals(hash)).findFirst();
    }

    public static void setCollection(List<SkinCollection.Entry> entries) {
        collection = List.copyOf(entries);
    }

    /**
     * The texture of an uploaded skin, or null while it is not available — the caller then draws the
     * default. {@code requestEntity} is who the server should look it up through: a Jester's id, or
     * {@link RequestSkinPacket#OWN_COLLECTION} for one of the player's own uploads.
     */
    public static Loaded get(String hash, int requestEntity) {
        Loaded loaded = TEXTURES.get(hash);
        if (loaded != null) {
            return loaded;
        }
        long now = System.currentTimeMillis();
        Long hold = HOLD.get(hash);
        if (hold != null && now < hold) {
            return null;
        }

        loaded = fromCache(hash);
        if (loaded != null) {
            return loaded;
        }

        HOLD.put(hash, now + RETRY_MILLIS);
        if (Minecraft.getInstance().getConnection() != null) {
            ModNetwork.CHANNEL.sendToServer(new RequestSkinPacket(requestEntity, hash));
        }
        return null;
    }

    /** The server's answer to a request. Empty bytes: the file no longer exists. */
    public static void receive(String hash, byte[] bytes) {
        if (!JesterSkins.isValidHash(hash)) {
            return;
        }
        if (bytes.length == 0) {
            HOLD.put(hash, System.currentTimeMillis() + RETRY_MILLIS);
            return;
        }
        if (store(hash, bytes) == null) {
            LOGGER.warn("Server sent an invalid image for skin {}", hash);
            HOLD.put(hash, System.currentTimeMillis() + RETRY_MILLIS);
        }
    }

    /**
     * Registers a png this client already holds (one it is uploading), so its card and the preview
     * show it without a round trip. Null if the bytes are not a valid skin.
     */
    public static Loaded store(String hash, byte[] bytes) {
        if (!hash.equals(SkinImage.sha1(bytes))) {
            return null;
        }
        Loaded loaded = register(hash, bytes);
        if (loaded != null) {
            HOLD.remove(hash);
            try {
                Path file = cacheFile(hash);
                Files.createDirectories(file.getParent());
                Files.write(file, bytes);
            } catch (IOException e) {
                LOGGER.warn("Could not cache skin {}", hash, e);
            }
        }
        return loaded;
    }

    private static Loaded fromCache(String hash) {
        Path file = cacheFile(hash);
        try {
            if (!Files.isRegularFile(file) || Files.size(file) > SkinImage.MAX_BYTES) {
                return null;
            }
            byte[] bytes = Files.readAllBytes(file);
            // A cache file that was edited by hand, or got corrupted, is not this hash any more.
            if (!hash.equals(SkinImage.sha1(bytes))) {
                Files.deleteIfExists(file);
                return null;
            }
            return register(hash, bytes);
        } catch (IOException e) {
            return null;
        }
    }

    private static Loaded register(String hash, byte[] bytes) {
        SkinImage.Check check = SkinImage.check(bytes);
        if (!check.ok()) {
            return null;
        }
        NativeImage image;
        try {
            image = NativeImage.read(bytes);
        } catch (IOException e) {
            return null;
        }
        ResourceLocation location = new ResourceLocation(Companion.MOD_ID, "dynamic_skin/" + hash);
        Minecraft.getInstance().getTextureManager().register(location, new DynamicTexture(image));
        Loaded loaded = new Loaded(location, check.slim());
        TEXTURES.put(hash, loaded);
        return loaded;
    }

    private static Path cacheFile(String hash) {
        return Minecraft.getInstance().gameDirectory.toPath()
                .resolve("companion_skin_cache").resolve(hash + ".png");
    }

    /** The textures belong to the world being left; the disk cache stays for the next one. */
    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            for (Loaded loaded : TEXTURES.values()) {
                minecraft.getTextureManager().release(loaded.texture());
            }
            TEXTURES.clear();
        });
        HOLD.clear();
        collection = List.of();
    }
}
