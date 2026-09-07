package com.aikostar.companion.ai;

import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.preference.PreferenceLog;
import com.aikostar.companion.satiety.SatietyStage;
import com.aikostar.companion.satiety.SatietyState;
import net.minecraft.world.item.Item;

import java.util.Locale;

/**
 * What the companion's body is telling him: how full he is, how long since he last ate, and what
 * his owner keeps feeding him.
 *
 * <p>Sits in the prompt right after the mood and before the world context, because hunger is a
 * state of the body — a sibling of the emotional state — and not "what just happened around me",
 * which is what {@link SpeechContext} covers.
 *
 * <p>The whole block disappears while he is full, the same rule
 * {@link SpeechContext} follows for the nearest monster: when there is nothing, the line vanishes
 * rather than announcing that there is nothing. A standing {@code fullness: 92/100} would invite the
 * model to remark on his full belly every single time.
 *
 * <p>The one number in here is allowed for the reason the {@code SpeechContext} javadoc gives for
 * health and distance: it is something the player reads off their own screen. The HUD bar puts
 * fullness exactly there.
 */
public final class BodyPrompt {
    /** Ticks in one in-game minute. */
    private static final long TICKS_PER_MINUTE = 1200L;

    private BodyPrompt() {
    }

    /**
     * The body block for {@code companion}, or null when there is nothing worth saying — he is full
     * and has no favourite food yet.
     */
    public static String build(CompanionEntity companion) {
        SatietyState satiety = companion.getSatiety();
        SatietyStage stage = satiety.stage();
        long now = companion.level().getGameTime();

        StringBuilder lines = new StringBuilder(160);
        if (stage.isHungry()) {
            lines.append("- fullness: ").append(Math.round(satiety.get())).append("/100 (")
                    .append(stage.getPromptName()).append(")\n");

            String sinceMeal = describeLastMeal(satiety, now);
            if (sinceMeal != null) {
                lines.append("- you last ate ").append(sinceMeal).append('\n');
            }
        }

        // Unlike the two above, this one does not go away when he is full: what he is usually fed is
        // true all the time, not only while he is hungry. And it carries no threshold at all — with
        // the chosen curve, a player who feeds him a varied diet would never reach one and would
        // never see any of this system, while the model is seasoned with the detail from the third
        // meal onwards and can use it however it likes.
        String favourite = describeFavourite(companion.getPreferences());
        if (favourite != null) {
            lines.append("- your owner mostly feeds you ").append(favourite).append('\n');
        }

        if (lines.length() == 0) {
            return null;
        }
        return "What your body is telling you right now:\n" + lines;
    }

    /**
     * How long since his last meal, in rounded words like {@code describeHistory} uses, or null
     * when he has never eaten — a freshly summoned companion has no "last meal", and
     * "you last ate 0 minutes ago" would be a lie in both directions.
     */
    private static String describeLastMeal(SatietyState satiety, long now) {
        long lastMeal = satiety.getLastMealTime();
        if (lastMeal == SatietyState.NEVER_ATE) {
            return null;
        }

        long minutes = Math.max(0L, now - lastMeal) / TICKS_PER_MINUTE;
        return minutes <= 0L ? "just now" : "about " + minutes + " minutes ago";
    }

    /** The top of the preference log in plain words, or null while he has eaten nothing at all. */
    private static String describeFavourite(PreferenceLog preferences) {
        Item favourite = preferences.favourite();
        if (favourite == null) {
            return null;
        }
        return plural(favourite.getDescription().getString().toLowerCase(Locale.ROOT));
    }

    /**
     * A rough plural, so the sentence reads as English.
     *
     * <p>Deliberately crude: this text is read by the model and never spoken to the player, so a
     * mangled "candys" costs nothing, while the written pools avoid the problem outright by being
     * phrased around the singular.
     */
    private static String plural(String name) {
        if (name.endsWith("s") || name.endsWith("x") || name.endsWith("ch") || name.endsWith("sh")) {
            return name + "es";
        }
        return name + "s";
    }
}
