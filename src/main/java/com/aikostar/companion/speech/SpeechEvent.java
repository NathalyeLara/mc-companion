package com.aikostar.companion.speech;

import com.aikostar.companion.gift.GiftReaction;
import net.minecraft.world.item.ItemStack;

/**
 * One thing that happened to the companion and might be worth a line of dialogue.
 *
 * <p>Carries two views of the same event: {@link #detail}, everything the AI needs to react to it,
 * and {@link #subject}, the bare noun that {@link #shortLabel()} turns into the one-liner the
 * prompt uses for the recent history ({@code "ganhou ferro"}). The history holds only three of
 * those, so it has to stay short while the detail of the event being reacted to stays complete.
 *
 * @param timestamp game time of the level when the event happened
 */
public record SpeechEvent(SpeechEventType type, String detail, String subject, long timestamp) {
    /**
     * The companion was handed {@code stack} and the gift table graded it. The grade reaches the
     * prompt as words only: the model reacts to "mildly annoying", never to the -5..+5 weight the
     * table is written in.
     *
     * <p>Who gave and who received is spelled out rather than left to the sentence. The detail is
     * read as "you <em>…</em>" in the context block, and a gift is the one event with two people in
     * it — say only that an item changed hands and the model will happily write the scene the other
     * way round, congratulating the player on the present they just got.
     */
    public static SpeechEvent gift(ItemStack stack, GiftReaction reaction, long timestamp) {
        String name = stack.getHoverName().getString();
        StringBuilder detail = new StringBuilder(128);
        detail.append("were handed the item '").append(name)
                .append("' by your owner, who gave it to you as a gift; you ")
                .append(describeWeight(reaction.weight()));

        String feelings = describeFeelings(reaction);
        if (!feelings.isEmpty()) {
            detail.append("; it stirred ").append(feelings);
        }
        return new SpeechEvent(SpeechEventType.PRESENTE, detail.toString(), name, timestamp);
    }

    /** How the gift landed, from the -5..+5 table weight: direction plus how strongly. */
    private static String describeWeight(float weight) {
        if (weight == 0.0F) {
            return "felt nothing in particular about it";
        }
        String strength = intensity(Math.abs(weight));
        return weight > 0.0F
                ? "liked it " + strength
                : "disliked it " + strength;
    }

    /** The emotions the gift table just moved, each with its own strength, or "" when it moved none. */
    private static String describeFeelings(GiftReaction reaction) {
        StringBuilder feelings = new StringBuilder(64);
        for (GiftReaction.Feeling feeling : reaction.feelings()) {
            if (!feeling.emotion().movesMood()) {
                continue;
            }
            if (feelings.length() > 0) {
                feelings.append(" and ");
            }
            feelings.append(strength(feeling.points())).append(' ')
                    .append(feeling.emotion().getPromptName());
        }
        return feelings.toString();
    }

    /** Adverb for a 0-5 magnitude, so nothing on the internal scale reaches the model as a number. */
    private static String intensity(float magnitude) {
        if (magnitude < 1.5F) {
            return "a little";
        }
        if (magnitude < 3.0F) {
            return "quite a bit";
        }
        if (magnitude < 4.5F) {
            return "a lot";
        }
        return "enormously";
    }

    /** Adjective for the 1-5 points of one gift-table emotion. */
    private static String strength(float points) {
        if (points < 1.5F) {
            return "slight";
        }
        if (points < 3.0F) {
            return "moderate";
        }
        if (points < 4.5F) {
            return "strong";
        }
        return "overwhelming";
    }

    /**
     * The companion settled into a biome named {@code name}. Whether it had ever been there is
     * part of the detail: seeing a jungle for the first time is not the same line as walking back
     * into one.
     */
    public static SpeechEvent biome(String name, boolean firstVisit, long timestamp) {
        String detail = firstVisit
                ? "walked into a '" + name + "' biome for the very first time"
                : "walked back into a '" + name + "' biome, somewhere it had already been";
        return new SpeechEvent(SpeechEventType.BIOMA, detail, name, timestamp);
    }

    /**
     * The companion is standing inside the structure named {@code name}. As with biomes, whether it
     * had ever been there is part of the detail: stumbling into a first mansion is not the same
     * line as walking back through one.
     */
    public static SpeechEvent structure(String name, boolean firstVisit, long timestamp) {
        String detail = firstVisit
                ? "walked into a '" + name + "' structure for the very first time"
                : "walked back into a '" + name + "' structure, somewhere it had already been";
        return new SpeechEvent(SpeechEventType.ESTRUTURA, detail, name, timestamp);
    }

    /**
     * The owner drew a {@code weapon} — a sword, a bow — where the companion could see it.
     *
     * <p>One of the three events the written pools answer themselves. Nothing calls the AI for it;
     * it is filed so that a line generated later can know the owner has been armed for a while.
     */
    public static SpeechEvent ownerWeapon(String weapon, long timestamp) {
        return new SpeechEvent(SpeechEventType.ARMA,
                "watched your owner draw a " + weapon + " in front of you", weapon, timestamp);
    }

    /** The owner died close enough for the companion to have seen it. Written-pool occasion. */
    public static SpeechEvent ownerDeath(long timestamp) {
        return new SpeechEvent(SpeechEventType.MORTE,
                "watched your owner die right in front of you", "dono", timestamp);
    }

    /**
     * The owner hit the companion. Written-pool occasion.
     *
     * <p>Only the owner's blow is filed. A mob's bite is not — a normal night is dozens of them, and
     * they would push everything else out of a history that holds
     * {@value CompanionEventLog#MAX_ENTRIES} entries.
     */
    public static SpeechEvent ownerAttack(long timestamp) {
        return new SpeechEvent(SpeechEventType.ATAQUE,
                "were struck by your owner, who hit you on purpose", "dono", timestamp);
    }

    /** The one-liner for the prompt history, e.g. {@code "ganhou ferro"}. */
    public String shortLabel() {
        return this.type.getLabelPrefix() + " " + this.subject;
    }
}
