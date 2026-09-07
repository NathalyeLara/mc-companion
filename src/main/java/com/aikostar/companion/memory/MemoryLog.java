package com.aikostar.companion.memory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * The memorable events one companion still carries, newest last.
 *
 * <p>Every {@link #tick()} fades each entry and drops the ones worn down to nothing; permanent
 * memories stay forever. The log is capped at {@link #MAX_ENTRIES} so a long-lived companion
 * cannot grow an unbounded save file — the weakest memory is dropped first when it overflows.
 */
public class MemoryLog {
    public static final int MAX_ENTRIES = 64;

    private static final String TAG_ENTRIES = "Entries";

    private final List<MemoryEntry> entries = new ArrayList<>();

    /** Records a new event and returns the entry created for it. */
    public MemoryEntry add(MemoryType type, long timestamp, float weight) {
        return this.add(type, timestamp, weight, "");
    }

    /** The same, naming what the event was about — the item, for a gift. */
    public MemoryEntry add(MemoryType type, long timestamp, float weight, String subject) {
        MemoryEntry entry = new MemoryEntry(type, timestamp, weight, subject);
        this.entries.add(entry);
        this.trim();
        return entry;
    }

    /** Every active memory, oldest first. */
    public List<MemoryEntry> getEntries() {
        return Collections.unmodifiableList(this.entries);
    }

    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    public int size() {
        return this.entries.size();
    }

    public void clear() {
        this.entries.clear();
    }

    /** Sum of the remaining weights, i.e. how the past is leaning right now. */
    public float totalWeight() {
        float total = 0.0F;
        for (MemoryEntry entry : this.entries) {
            total += entry.getWeight();
        }
        return total;
    }

    /**
     * Fades every memory one tick and forgets the ones that reached zero.
     *
     * @return relationship points the faded memories handed back, ready to be added to
     *         {@link com.aikostar.companion.mood.MoodAxis#RELACAO}; 0 on the overwhelming majority
     *         of ticks
     */
    public float tick() {
        boolean expired = false;
        float healed = 0.0F;
        for (MemoryEntry entry : this.entries) {
            healed += entry.tick();
            expired |= entry.isExpired();
        }

        if (expired) {
            this.entries.removeIf(MemoryEntry::isExpired);
        }
        return healed;
    }

    /**
     * Spends {@code amount} of goodwill wearing down the memories that heal — the companion being
     * made up to, rather than merely waiting it out.
     *
     * <p>The heaviest wound is paid off first, and the leftover spills onto the next one. Paying the
     * freshest blow down first is what makes a gift after a hit read as an apology for <em>that</em>
     * hit; going oldest-first would spend it on something already nearly forgotten while the thing
     * actually weighing on him stayed untouched.
     *
     * @param amount weight points of repair, always positive
     * @return the relationship the repaired memories handed back, exactly as {@link #tick()} does
     */
    public float repair(float amount) {
        float left = amount;
        float healed = 0.0F;

        while (left > 0.0F) {
            MemoryEntry wound = this.heaviestHealing();
            if (wound == null) {
                break;
            }

            float spent = Math.min(left, Math.abs(wound.getWeight()));
            healed += wound.fade(spent);
            left -= spent;
        }

        this.entries.removeIf(MemoryEntry::isExpired);
        return healed;
    }

    /** The healing memory that still weighs most, or null when there is nothing left to forgive. */
    private MemoryEntry heaviestHealing() {
        MemoryEntry heaviest = null;
        for (MemoryEntry entry : this.entries) {
            if (!entry.getType().heals() || entry.isPermanent() || entry.isExpired()) {
                continue;
            }
            if (heaviest == null || Math.abs(entry.getWeight()) > Math.abs(heaviest.getWeight())) {
                heaviest = entry;
            }
        }
        return heaviest;
    }

    /** Drops the least significant memories until the log is back within {@link #MAX_ENTRIES}. */
    private void trim() {
        while (this.entries.size() > MAX_ENTRIES) {
            int weakest = 0;
            for (int i = 1; i < this.entries.size(); i++) {
                if (Math.abs(this.entries.get(i).getWeight()) < Math.abs(this.entries.get(weakest).getWeight())) {
                    weakest = i;
                }
            }
            this.entries.remove(weakest);
        }
    }

    /** Writes the whole log into {@code tag} as a list of entries. */
    public void save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (MemoryEntry entry : this.entries) {
            list.add(entry.save());
        }
        tag.put(TAG_ENTRIES, list);
    }

    /** Replaces the log with what {@code tag} holds; unknown entry types are dropped. */
    public void load(CompoundTag tag) {
        this.entries.clear();

        ListTag list = tag.getList(TAG_ENTRIES, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            MemoryEntry entry = MemoryEntry.load(list.getCompound(i));
            if (entry != null && !entry.isExpired()) {
                this.entries.add(entry);
            }
        }

        this.entries.sort(Comparator.comparingLong(MemoryEntry::getTimestamp));
        this.trim();
    }
}
