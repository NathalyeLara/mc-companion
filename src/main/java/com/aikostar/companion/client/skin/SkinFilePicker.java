package com.aikostar.companion.client.skin;

import net.minecraft.client.Minecraft;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * The system "open file" dialog, through the TinyFileDialogs that ships with the game's LWJGL.
 *
 * <p>The dialog blocks until the player picks something, so it runs on a thread of its own and the
 * answer is handed back on the client thread — the game keeps rendering behind it.
 */
public final class SkinFilePicker {
    private SkinFilePicker() {
    }

    /** Opens the dialog; {@code onPicked} runs on the client thread with the file, or null if cancelled. */
    public static void pick(String title, Consumer<Path> onPicked) {
        Thread thread = new Thread(() -> {
            String result;
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer filters = stack.mallocPointer(1);
                filters.put(stack.UTF8("*.png"));
                filters.flip();
                result = TinyFileDialogs.tinyfd_openFileDialog(title, null, filters, "PNG", false);
            }
            Path path = result == null ? null : Path.of(result);
            Minecraft.getInstance().execute(() -> onPicked.accept(path));
        }, "Companion skin picker");
        thread.setDaemon(true);
        thread.start();
    }
}
