package com.aikostar.companion.skin;

import com.aikostar.companion.Companion;
import com.aikostar.companion.network.ModNetwork;
import com.aikostar.companion.network.SkinCollectionPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * The skins a player uploaded: up to {@link #MAX} entries of {hash, name, slim}.
 *
 * <p>Stored like {@code Bond} and {@code JesterBind}, in the player's persisted NBT, so it survives
 * death and dimension changes with no handler of ours. The files themselves live in
 * {@link SkinStorage}; this is only the list that says which of them are the player's.
 *
 * <p>Server side. The client reads its own copy out of {@link SkinCollectionPacket}.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SkinCollection {
    /** How many uploaded skins a player keeps at once. */
    public static final int MAX = 3;
    /** Longest name kept; the card has room for about this much in three short lines. */
    public static final int MAX_NAME_LENGTH = 24;

    /** Pause between two uploads from the same player, against packet spam. */
    private static final int UPLOAD_COOLDOWN_TICKS = 3 * 20;
    /** Image requests a client may make per second — far above what rendering needs. */
    private static final int REQUESTS_PER_SECOND = 8;

    private static final String KEY = "companion:Skins";
    private static final String TAG_HASH = "Hash";
    private static final String TAG_NAME = "Name";
    private static final String TAG_SLIM = "Slim";

    private static final Map<UUID, Integer> LAST_UPLOAD = new HashMap<>();
    private static final Map<UUID, int[]> REQUESTS = new HashMap<>();

    /** One uploaded skin. */
    public record Entry(String hash, String name, boolean slim) {
        public String id() {
            return JesterSkins.customId(this.hash);
        }
    }

    private SkinCollection() {
    }

    public static List<Entry> get(ServerPlayer player) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        ListTag list = persisted.getList(KEY, Tag.TAG_COMPOUND);
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < list.size() && entries.size() < MAX; i++) {
            CompoundTag tag = list.getCompound(i);
            String hash = tag.getString(TAG_HASH);
            if (JesterSkins.isValidHash(hash)) {
                entries.add(new Entry(hash, tag.getString(TAG_NAME), tag.getBoolean(TAG_SLIM)));
            }
        }
        return entries;
    }

    public static Optional<Entry> find(ServerPlayer player, String hash) {
        return get(player).stream().filter(entry -> entry.hash().equals(hash)).findFirst();
    }

    public static void add(ServerPlayer player, Entry entry) {
        List<Entry> entries = get(player);
        entries.add(entry);
        save(player, entries);
    }

    public static void remove(ServerPlayer player, String hash) {
        List<Entry> entries = get(player);
        entries.removeIf(entry -> entry.hash().equals(hash));
        save(player, entries);
    }

    private static void save(ServerPlayer player, List<Entry> entries) {
        ListTag list = new ListTag();
        for (Entry entry : entries) {
            CompoundTag tag = new CompoundTag();
            tag.putString(TAG_HASH, entry.hash());
            tag.putString(TAG_NAME, entry.name());
            tag.putBoolean(TAG_SLIM, entry.slim());
            list.add(tag);
        }
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(KEY, list);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    /**
     * The file name as the card shows it: printable characters only (no formatting codes either),
     * trimmed, cut at {@link #MAX_NAME_LENGTH}. Never empty.
     */
    public static String cleanName(String raw) {
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < raw.length() && name.length() < MAX_NAME_LENGTH; i++) {
            char c = raw.charAt(i);
            if (c >= ' ' && c != '§' && c != 0x7F && !Character.isISOControl(c)
                    && !Character.isSurrogate(c) && Character.isDefined(c)) {
                name.append(c);
            }
        }
        String clean = name.toString().trim();
        return clean.isEmpty() ? "skin" : clean;
    }

    /** Whether the player may upload now; starts the cooldown when it says yes. */
    public static boolean tryStartUpload(ServerPlayer player) {
        int now = player.server.getTickCount();
        Integer last = LAST_UPLOAD.get(player.getUUID());
        if (last != null && now - last < UPLOAD_COOLDOWN_TICKS) {
            return false;
        }
        LAST_UPLOAD.put(player.getUUID(), now);
        return true;
    }

    /** Whether the player may ask for one more image this second. */
    public static boolean tryRequest(ServerPlayer player) {
        int second = player.server.getTickCount() / 20;
        int[] window = REQUESTS.computeIfAbsent(player.getUUID(), uuid -> new int[]{second, 0});
        if (window[0] != second) {
            window[0] = second;
            window[1] = 0;
        }
        return ++window[1] <= REQUESTS_PER_SECOND;
    }

    /** Sends the player their collection, with nothing else to report. */
    public static void sync(ServerPlayer player) {
        reply(player, null, null);
    }

    /**
     * Sends the player their collection along with how their last upload went: the hash it was
     * stored under, or why it was refused.
     */
    public static void reply(ServerPlayer player, String uploaded, SkinImage.Error error) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new SkinCollectionPacket(get(player), uploaded, error));
    }

    /**
     * Login also drops entries whose file is gone — an admin who deleted the folder by hand should
     * not leave the player with cards that can never load.
     */
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            List<Entry> entries = get(player);
            if (entries.removeIf(entry -> !SkinStorage.exists(player.server, player.getUUID(), entry.hash()))) {
                save(player, entries);
            }
            sync(player);
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_UPLOAD.remove(event.getEntity().getUUID());
        REQUESTS.remove(event.getEntity().getUUID());
    }
}
