package com.aikostar.companion.personality;

import com.aikostar.companion.Companion;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Which personality each owner's Jester has, keyed by the owner's UUID.
 *
 * <p>Lives in the overworld's data storage, like {@code JesterGraveyard}, for the same reason: it
 * has to be readable with the owner offline and has to outlive the Jester's body. A Jester that
 * dies and comes back reads the same entry, so it comes back with the same personality.
 */
public class PersonalityStore extends SavedData {
    /** File name inside the world's {@code data/} folder. */
    private static final String NAME = Companion.MOD_ID + "_personality";

    private final Map<UUID, Personality> personalities = new HashMap<>();

    public PersonalityStore() {
    }

    private static PersonalityStore of(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(PersonalityStore::load, PersonalityStore::new, NAME);
    }

    /** The owner's personality, {@link Personality#DEFAULT} when nothing is stored for them. */
    public static Personality get(ServerLevel level, UUID owner) {
        if (owner == null) {
            return Personality.DEFAULT;
        }
        return of(level).personalities.getOrDefault(owner, Personality.DEFAULT);
    }

    /** Whether anything is stored for this owner at all. */
    public static boolean has(ServerLevel level, UUID owner) {
        return owner != null && of(level).personalities.containsKey(owner);
    }

    public static void set(ServerLevel level, UUID owner, Personality personality) {
        PersonalityStore store = of(level);
        store.personalities.put(owner, personality);
        store.setDirty();
    }

    /**
     * Writes the personality a freshly summoned Jester is born with, unless its owner already has
     * one on record: a reused mask, or a choice made earlier through the command or the world-edit
     * screen, always wins over the menu preference.
     *
     * <p>{@code requestedId} comes straight from the client, so it is judged here: an unknown id, or
     * one whose lines are not all written on this server, becomes {@link Personality#DEFAULT}.
     */
    public static void stampIfAbsent(ServerLevel level, UUID owner, String requestedId) {
        if (owner == null || has(level, owner)) {
            return;
        }
        set(level, owner, acceptable(Personality.byId(requestedId)));
    }

    /**
     * {@code personality} if this server can voice it, {@link Personality#DEFAULT} otherwise.
     *
     * <p>"Can voice" is {@link PersonalityPools#isComplete}: every Debochado pool written for it in
     * every language, so a player never picks a Jester who half-speaks someone else's lines.
     */
    private static Personality acceptable(Personality personality) {
        return PersonalityPools.isComplete(personality) ? personality : Personality.DEFAULT;
    }

    public static PersonalityStore load(CompoundTag tag) {
        PersonalityStore store = new PersonalityStore();
        for (String key : tag.getAllKeys()) {
            try {
                store.personalities.put(UUID.fromString(key), Personality.byId(tag.getString(key)));
            } catch (IllegalArgumentException ignored) {
                // Not a UUID: nothing we wrote, nothing worth keeping.
            }
        }
        return store;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        for (Map.Entry<UUID, Personality> entry : this.personalities.entrySet()) {
            tag.putString(entry.getKey().toString(), entry.getValue().id());
        }
        return tag;
    }
}
