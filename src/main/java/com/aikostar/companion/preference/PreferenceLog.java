package com.aikostar.companion.preference;

import com.aikostar.companion.Config;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * What one companion has grown to like eating: a weight per item, gained by the mouthful and lost
 * again by simply not being fed it.
 *
 * <p>Mirrors {@link com.aikostar.companion.memory.MemoryLog} — weights that fade on every tick, a
 * cap on how many are kept, and the weakest dropped when it overflows. What survives the trimming
 * is exactly what he has eaten most of, which is exactly what a preference is.
 *
 * <p>Two rules this must not be "improved" into breaking:
 *
 * <ul>
 *   <li><b>Never negative.</b> Growing tired of always eating the same thing contradicts the very
 *       line the system exists to produce. Distaste has the opposite sign and deserves to be
 *       decided on its own, not thrown in for free here.
 *   <li><b>Only a helping he swallows counts.</b> {@link #record} is called from one place, the
 *       "he ate it" branch of a gift. Were a refusal to count, the player could build his taste by
 *       offering the same apple over and over and never losing it.
 * </ul>
 *
 * <p>The weight never touches the satiety meter. That is the mechanic the player learns to read off
 * the HUD, and a taste moving it from underneath would make it unreadable.
 *
 * <p>Server thread only.
 */
public class PreferenceLog {
    /** How many items are tracked before the weakest is dropped. */
    public static final int MAX_ITEMS = 8;

    /** {@link #lastEaten} for an item that has somehow never been eaten. */
    public static final long NEVER_EATEN = -1L;

    private static final String TAG_ENTRIES = "Entries";
    private static final String TAG_ID = "Id";
    private static final String TAG_WEIGHT = "Weight";
    private static final String TAG_LAST_EATEN = "LastEaten";

    /** One item's standing: how much he likes it, and when he last had it. */
    private static final class Entry {
        private float weight;
        private long lastEaten;

        private Entry(float weight, long lastEaten) {
            this.weight = weight;
            this.lastEaten = lastEaten;
        }
    }

    private final Map<Item, Entry> entries = new HashMap<>();

    /**
     * One helping of {@code item} eaten: adds {@link Config#preferenceGainPerMeal}, capped at
     * {@link Config#preferenceMaxWeight}, and stamps the meal.
     */
    public void record(Item item, long now) {
        Entry entry = this.entries.computeIfAbsent(item, key -> new Entry(0.0F, now));
        entry.weight = Math.min(Config.preferenceMaxWeight, entry.weight + Config.preferenceGainPerMeal);
        entry.lastEaten = now;
        this.trim();
    }

    /**
     * Fades every weight one tick and forgets the items worn down to nothing.
     *
     * <p>The forgetting is the point: without it there is no past to miss, only a scoreboard.
     */
    public void tick() {
        float step = Config.preferenceDecayPerTick;
        if (step <= 0.0F || this.entries.isEmpty()) {
            return;
        }

        Iterator<Map.Entry<Item, Entry>> iterator = this.entries.entrySet().iterator();
        while (iterator.hasNext()) {
            Entry entry = iterator.next().getValue();
            entry.weight = Math.max(0.0F, entry.weight - step);
            if (entry.weight <= 0.0F) {
                iterator.remove();
            }
        }
    }

    /** Drops the lightest entries until the log is back within {@link #MAX_ITEMS}. */
    private void trim() {
        while (this.entries.size() > MAX_ITEMS) {
            Item weakest = null;
            float weakestWeight = Float.MAX_VALUE;
            for (Map.Entry<Item, Entry> entry : this.entries.entrySet()) {
                if (entry.getValue().weight < weakestWeight) {
                    weakestWeight = entry.getValue().weight;
                    weakest = entry.getKey();
                }
            }
            if (weakest == null) {
                return;
            }
            this.entries.remove(weakest);
        }
    }

    /**
     * The item he has eaten most of, or null while he has eaten nothing at all.
     *
     * <p>No threshold here on purpose: the prompt line wants the top of the list from the third
     * meal onwards, and the written lines want a threshold. Whoever needs one applies it — see
     * {@link #isFavourite}.
     */
    public Item favourite() {
        Item best = null;
        float bestWeight = -1.0F;
        for (Map.Entry<Item, Entry> entry : this.entries.entrySet()) {
            if (entry.getValue().weight > bestWeight) {
                bestWeight = entry.getValue().weight;
                best = entry.getKey();
            }
        }
        return best;
    }

    /** Whether {@code item} is both the top of the list and past {@link Config#preferenceThreshold}. */
    public boolean isFavourite(Item item) {
        if (item == null || item != this.favourite()) {
            return false;
        }
        return this.weightOf(item) >= Config.preferenceThreshold;
    }

    /** How much he likes {@code item} right now, 0 for one he has never eaten. */
    public float weightOf(Item item) {
        Entry entry = this.entries.get(item);
        return entry == null ? 0.0F : entry.weight;
    }

    /** Game time of the last helping of {@code item}, or {@link #NEVER_EATEN}. */
    public long lastEaten(Item item) {
        Entry entry = this.entries.get(item);
        return entry == null ? NEVER_EATEN : entry.lastEaten;
    }

    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    public int size() {
        return this.entries.size();
    }

    /** Every item tracked, heaviest first. For the debug readout, which is this log's only face. */
    public List<Item> ranked() {
        List<Item> items = new ArrayList<>(this.entries.keySet());
        items.sort((left, right) -> Float.compare(this.weightOf(right), this.weightOf(left)));
        return items;
    }

    /** Writes the whole log as a list of {@code {Id, Weight, LastEaten}}, like {@code VisitLog}. */
    public void save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<Item, Entry> entry : this.entries.entrySet()) {
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(entry.getKey());
            if (id == null) {
                continue;
            }

            CompoundTag saved = new CompoundTag();
            saved.putString(TAG_ID, id.toString());
            saved.putFloat(TAG_WEIGHT, entry.getValue().weight);
            saved.putLong(TAG_LAST_EATEN, entry.getValue().lastEaten);
            list.add(saved);
        }
        tag.put(TAG_ENTRIES, list);
    }

    /**
     * Reads the log back. An id that no longer parses or names nothing — a mod removed since the
     * last save — is dropped rather than failing the whole load.
     */
    public void load(CompoundTag tag) {
        this.entries.clear();

        ListTag list = tag.getList(TAG_ENTRIES, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag saved = list.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(saved.getString(TAG_ID));
            if (id == null || !ForgeRegistries.ITEMS.containsKey(id)) {
                continue;
            }

            Item item = ForgeRegistries.ITEMS.getValue(id);
            float weight = Math.max(0.0F, Math.min(Config.preferenceMaxWeight, saved.getFloat(TAG_WEIGHT)));
            if (item != null && weight > 0.0F) {
                this.entries.put(item, new Entry(weight, saved.getLong(TAG_LAST_EATEN)));
            }
        }
        this.trim();
    }
}
