package com.aikostar.companion.client;

import com.aikostar.companion.Companion;
import com.aikostar.companion.client.screen.PersonalityScreen;
import com.aikostar.companion.personality.Personality;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.worldselection.EditWorldScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Adds "Jester's personality" to the vanilla Edit World screen, so the personality of an existing
 * Jester can be changed with the world closed.
 *
 * <p>Only the local player's Jester: the record is looked up by the logged-in account's UUID.
 * Other players' Jesters (LAN) are changed with the op command.
 *
 * <p>Reads and writes {@code <world>/data/companion_personality.dat} directly — the same compressed
 * NBT {@code SavedData} writes, a {@code "data"} compound mapping owner UUID to personality id. The
 * Edit World screen's {@link LevelStorageSource.LevelStorageAccess} holds the world's lock, so
 * nothing else touches the file meanwhile.
 *
 * <p>Forge bus, client only.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT)
public final class EditWorldPersonalityHook {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Same name {@code PersonalityStore} saves under, inside the world's {@code data/} folder. */
    private static final String FILE = Companion.MOD_ID + "_personality.dat";

    /** {@code SavedData} wraps its payload in this compound. */
    private static final String DATA = "data";

    /**
     * Vanilla's column: five 20px buttons from {@code height / 4 + 5} to {@code height / 4 + 121},
     * and Save/Cancel at {@code + 149}. This slot sits in the gap between them.
     */
    private static final int ROW_OFFSET = 120 + 5;
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;

    private EditWorldPersonalityHook() {
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof EditWorldScreen screen)) {
            return;
        }
        LevelStorageSource.LevelStorageAccess access = levelAccess(screen);
        if (access == null) {
            return;
        }

        Path file = access.getLevelPath(LevelResource.ROOT).resolve("data").resolve(FILE);
        UUID owner = Minecraft.getInstance().getUser().getProfileId();
        Personality current = read(file, owner);

        Button button = Button.builder(Component.translatable("gui.companion.personality.edit_world"),
                        pressed -> open(screen, file, owner, current))
                .bounds(screen.width / 2 - BUTTON_WIDTH / 2, screen.height / 4 + ROW_OFFSET,
                        BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        if (current == null) {
            // Nothing to edit: the summon stamps the personality, and that has not happened here.
            button.active = false;
            button.setTooltip(Tooltip.create(
                    Component.translatable("gui.companion.personality.edit_world.no_jester")));
        }
        event.addListener(button);
    }

    private static void open(EditWorldScreen screen, Path file, UUID owner, Personality current) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(new PersonalityScreen(screen,
                Component.translatable("gui.companion.personality.title.yours"),
                current,
                chosen -> {
                    if (chosen != current && !write(file, owner, chosen)) {
                        SystemToast.add(minecraft.getToasts(), SystemToast.SystemToastIds.WORLD_ACCESS_FAILURE,
                                Component.translatable("gui.companion.personality.edit_world.failed"),
                                null);
                    }
                },
                () -> {
                }));
    }

    /**
     * The personality stored for {@code owner}, or {@code null} when the file or the entry does not
     * exist — or cannot be read, which for this button means the same: nothing to edit.
     */
    private static Personality read(Path file, UUID owner) {
        if (owner == null || !Files.isRegularFile(file)) {
            return null;
        }
        try {
            CompoundTag data = NbtIo.readCompressed(file.toFile()).getCompound(DATA);
            String key = owner.toString();
            return data.contains(key) ? Personality.byId(data.getString(key)) : null;
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read {}: {}", file, e.getMessage());
            return null;
        }
    }

    /**
     * Writes {@code personality} for {@code owner}, keeping everything else in the file as it was.
     * Goes through a temporary file and a rename, so a failure halfway leaves the old file intact.
     *
     * @return false when anything failed; the original file is then untouched
     */
    private static boolean write(Path file, UUID owner, Personality personality) {
        Path temp = file.resolveSibling(FILE + ".tmp");
        try {
            CompoundTag root = NbtIo.readCompressed(file.toFile());
            CompoundTag data = root.getCompound(DATA);
            data.putString(owner.toString(), personality.id());
            root.put(DATA, data);

            NbtIo.writeCompressed(root, temp.toFile());
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            LOGGER.info("Changed the personality of {}'s Jester to '{}' in {}", owner, personality.id(), file);
            return true;
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Could not write the Jester's personality to {}", file, e);
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
                // Leftover temp file: harmless, overwritten on the next try.
            }
            return false;
        }
    }

    /**
     * The screen's private {@code levelAccess}, found by type rather than by name: the name differs
     * between the dev environment and the obfuscated game, the type does not, and the screen has
     * exactly one field of it.
     */
    private static LevelStorageSource.LevelStorageAccess levelAccess(EditWorldScreen screen) {
        for (Field field : EditWorldScreen.class.getDeclaredFields()) {
            if (field.getType() == LevelStorageSource.LevelStorageAccess.class) {
                try {
                    field.setAccessible(true);
                    return (LevelStorageSource.LevelStorageAccess) field.get(screen);
                } catch (ReflectiveOperationException | RuntimeException e) {
                    LOGGER.warn("Cannot reach the Edit World screen's world: {}", e.getMessage());
                    return null;
                }
            }
        }
        LOGGER.warn("Edit World screen has no LevelStorageAccess field; the personality button is off");
        return null;
    }
}
