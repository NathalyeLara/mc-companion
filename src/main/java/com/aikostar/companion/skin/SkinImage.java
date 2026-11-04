package com.aikostar.companion.skin;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Checks an uploaded skin file, on whichever side holds it.
 *
 * <p>Common code on purpose and built on {@code javax.imageio}, not {@code NativeImage}: the server
 * has to decode the image for real before writing it to disk, and a dedicated server has no
 * {@code com.mojang.blaze3d}. The client runs the same check before sending (so the player gets the
 * message without a round trip) and again on every file that comes from the network or the cache.
 */
public final class SkinImage {
    /** The player skin layout, and the only one the model's UVs line up with. */
    public static final int SIZE = 64;

    /**
     * Largest file accepted. The task asks for 32 KB, but a client-to-server payload in 1.20.1 is
     * capped at 32767 bytes <em>including</em> the channel header and the file name, so the file
     * itself gets a kilobyte less. A real 64×64 skin is under 17 KB even at its worst.
     */
    public static final int MAX_BYTES = 31 * 1024;

    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};

    /** Why a file was refused. The name, lower-cased, is the end of its translation key. */
    public enum Error {
        NOT_PNG,
        WRONG_SIZE,
        TOO_LARGE,
        DISABLED,
        COOLDOWN,
        FULL,
        UNREADABLE,
        FAILED;

        public String translationKey() {
            return "gui.companion.skin.error." + this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** Outcome of {@link #check}: either an error, or a valid skin and whether it is slim. */
    public record Check(Error error, boolean slim) {
        public boolean ok() {
            return this.error == null;
        }
    }

    private SkinImage() {
    }

    /**
     * Whether {@code bytes} is a png skin this mod can wear.
     *
     * <p>The size is read off the header before decoding, so a small file claiming to be a huge
     * image is refused before anything allocates for it. Then the image is decoded for real — a
     * renamed jpg, or a png that only looks like one, fails there.
     */
    public static Check check(byte[] bytes) {
        if (bytes.length > MAX_BYTES) {
            return new Check(Error.TOO_LARGE, false);
        }
        if (!hasPngHeader(bytes)) {
            return new Check(Error.NOT_PNG, false);
        }

        ByteBuffer header = ByteBuffer.wrap(bytes);
        String chunk = new String(bytes, 12, 4, StandardCharsets.US_ASCII);
        if (!"IHDR".equals(chunk)) {
            return new Check(Error.NOT_PNG, false);
        }
        if (header.getInt(16) != SIZE || header.getInt(20) != SIZE) {
            return new Check(Error.WRONG_SIZE, false);
        }

        BufferedImage image;
        try {
            image = ImageIO.read(new ByteArrayInputStream(bytes));
        } catch (IOException | RuntimeException e) {
            return new Check(Error.NOT_PNG, false);
        }
        if (image == null) {
            return new Check(Error.NOT_PNG, false);
        }
        if (image.getWidth() != SIZE || image.getHeight() != SIZE) {
            return new Check(Error.WRONG_SIZE, false);
        }
        return new Check(null, isSlim(image));
    }

    /**
     * The slim ("Alex") layout leaves the 4th pixel column of the right arm's front and back empty:
     * x = 54..55, y = 20..31 all transparent. The same test that sorted the presets.
     */
    private static boolean isSlim(BufferedImage image) {
        for (int y = 20; y < 32; y++) {
            for (int x = 54; x < 56; x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean hasPngHeader(byte[] bytes) {
        // Signature (8) + IHDR length (4) + type (4) + width (4) + height (4).
        if (bytes.length < 24) {
            return false;
        }
        for (int i = 0; i < PNG_SIGNATURE.length; i++) {
            if (bytes[i] != PNG_SIGNATURE[i]) {
                return false;
            }
        }
        return true;
    }

    /** The file's name everywhere: on disk, in the skin id, in the client cache. */
    public static String sha1(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 is required of every JVM", e);
        }
    }
}
