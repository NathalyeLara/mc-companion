package com.aikostar.companion.skin;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

/**
 * Uploaded skin files on the server: {@code <world>/companion_skins/<owner uuid>/<sha1>.png}.
 *
 * <p>One folder per owner, on purpose: deleting a skin is deleting its file, with no reference
 * counting across players (offline ones included). The dedup lost between two players uploading
 * the same png is irrelevant at this file size.
 *
 * <p>Every path goes through {@link JesterSkins#isValidHash}, so nothing coming off the network can
 * point outside the folder.
 */
public final class SkinStorage {
    private static final LevelResource ROOT = new LevelResource("companion_skins");

    private SkinStorage() {
    }

    private static Path file(MinecraftServer server, UUID owner, String hash) {
        if (!JesterSkins.isValidHash(hash)) {
            throw new IllegalArgumentException("Not a skin hash: " + hash);
        }
        return server.getWorldPath(ROOT).resolve(owner.toString()).resolve(hash + ".png");
    }

    public static void write(MinecraftServer server, UUID owner, String hash, byte[] bytes) throws IOException {
        Path path = file(server, owner, hash);
        Files.createDirectories(path.getParent());
        Files.write(path, bytes);
    }

    public static boolean exists(MinecraftServer server, UUID owner, String hash) {
        return JesterSkins.isValidHash(hash) && Files.isRegularFile(file(server, owner, hash));
    }

    /** The file's bytes, or empty if it is gone, unreadable or bigger than any upload could be. */
    public static Optional<byte[]> read(MinecraftServer server, UUID owner, String hash) {
        if (!exists(server, owner, hash)) {
            return Optional.empty();
        }
        Path path = file(server, owner, hash);
        try {
            if (Files.size(path) > SkinImage.MAX_BYTES) {
                return Optional.empty();
            }
            return Optional.of(Files.readAllBytes(path));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    public static void delete(MinecraftServer server, UUID owner, String hash) throws IOException {
        if (JesterSkins.isValidHash(hash)) {
            Files.deleteIfExists(file(server, owner, hash));
        }
    }
}
