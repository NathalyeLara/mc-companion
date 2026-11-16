package com.aikostar.companion.personality;

import java.util.Locale;

/**
 * The six personalities a Jester can have. Shared by both sides: the server reads it to build
 * prompts and pick lines, the client to show the choice screen.
 *
 * <p>{@link #id()} is the one spelling that leaves the code — it goes into {@code settings.json},
 * the {@link PersonalityStore}, the command and the names of the speech folders — so it never
 * follows {@code name()} by accident.
 */
public enum Personality {
    SASSY("sassy"),
    SWEET("sweet"),
    SHY("shy"),
    GRUMPY("grumpy"),
    HYPER("hyper"),
    SNOB("snob");

    /** What every Jester was before personalities existed, and what anything unknown falls back to. */
    public static final Personality DEFAULT = SASSY;

    private final String id;

    Personality(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }

    public String nameKey() {
        return "personality.companion." + this.id + ".name";
    }

    public String descriptionKey() {
        return "personality.companion." + this.id + ".description";
    }

    public String sampleKey() {
        return "personality.companion." + this.id + ".sample";
    }

    /** The personality with this id, or {@link #DEFAULT} for null, blank or anything unknown. */
    public static Personality byId(String id) {
        if (id == null || id.isBlank()) {
            return DEFAULT;
        }
        String wanted = id.trim().toLowerCase(Locale.ROOT);
        for (Personality personality : values()) {
            if (personality.id.equals(wanted)) {
                return personality;
            }
        }
        return DEFAULT;
    }

    /** Like {@link #byId}, but null instead of a fallback — for input that must be rejected. */
    public static Personality parse(String id) {
        if (id == null) {
            return null;
        }
        String wanted = id.trim().toLowerCase(Locale.ROOT);
        for (Personality personality : values()) {
            if (personality.id.equals(wanted)) {
                return personality;
            }
        }
        return null;
    }
}
