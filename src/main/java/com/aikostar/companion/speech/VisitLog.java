package com.aikostar.companion.speech;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * The places one companion has already spoken about, each with the game time of that line.
 *
 * <p>Biomes and structures ask exactly the same two questions — "is this new?" and "has it been
 * long enough to be worth repeating myself?" — and persist the same way, so both triggers share
 * this instead of keeping a map and a staleness rule each.
 */
public class VisitLog {
    private static final String TAG_ID = "Id";
    private static final String TAG_TIME = "Time";

    /** Place id to the game time of the last line said about it. */
    private final Map<ResourceLocation, Long> commented = new HashMap<>();

    /** Whether this place has never been spoken about. An unseen place is always worth a line. */
    public boolean isFirstVisit(ResourceLocation id) {
        return !this.commented.containsKey(id);
    }

    /**
     * Whether {@code id} is worth a line right now: either never spoken about, or last spoken
     * about at least {@code revisitTicks} ago.
     *
     * <p>A stamp in the future — which a world restored from a backup produces — counts as long
     * past rather than blocking the place until the game clock catches back up.
     */
    public boolean isDue(ResourceLocation id, long now, int revisitTicks) {
        Long last = this.commented.get(id);
        if (last == null) {
            return true;
        }
        long elapsed = now - last;
        return elapsed < 0L || elapsed >= revisitTicks;
    }

    /**
     * Records that a line was actually said about {@code id}. Called only once the event log
     * accepts the event: stamping at trigger time would lock a place out for half an hour over a
     * line that the 2-in-5 quota swallowed and the player never saw.
     */
    public void markCommented(ResourceLocation id, long now) {
        this.commented.put(id, now);
    }

    /** The places spoken about so far, mapped to the game time of that line. Read-only. */
    public Map<ResourceLocation, Long> entries() {
        return Collections.unmodifiableMap(this.commented);
    }

    public int size() {
        return this.commented.size();
    }

    /** The whole log as a list of {@code {Id, Time}} pairs. */
    public ListTag save() {
        ListTag list = new ListTag();
        for (Map.Entry<ResourceLocation, Long> entry : this.commented.entrySet()) {
            CompoundTag saved = new CompoundTag();
            saved.putString(TAG_ID, entry.getKey().toString());
            saved.putLong(TAG_TIME, entry.getValue());
            list.add(saved);
        }
        return list;
    }

    /**
     * Replaces the log with what was saved. Entries whose id no longer parses — a mod removed
     * since the last save — are dropped rather than failing the whole load.
     */
    public void load(ListTag list) {
        this.commented.clear();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag saved = list.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(saved.getString(TAG_ID));
            if (id != null) {
                this.commented.put(id, saved.getLong(TAG_TIME));
            }
        }
    }

    /** The NBT type of the elements {@link #load} expects, for {@code CompoundTag.getList}. */
    public static int listType() {
        return Tag.TAG_COMPOUND;
    }
}
