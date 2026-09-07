package com.aikostar.companion.satiety;

import com.aikostar.companion.Config;
import com.aikostar.companion.gift.GiftReaction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

/**
 * How much one helping is worth on the satiety meter: {@code nutrition x taste band x K}.
 *
 * <p>The nutrition comes from the item itself, so food from other mods feeds him for free and
 * there is no second table to keep in sync with the game — the same refusal to catalogue
 * everything that {@link com.aikostar.companion.gift.GiftTable} is built on.
 *
 * <p>The taste band comes from the gift table's grade, and <em>not</em> from anything he has
 * learned to like: the meter is the mechanic the player reads off the HUD, and a taste moving it
 * from underneath would make it unreadable.
 */
public final class FoodValue {
    /** The band a gift he has no particular feeling about lands in. */
    private static final float NEUTRAL_BAND = 1.0F;

    /** Lowest gift weight that counts as "gosta" on the table. */
    private static final float LIKED_WEIGHT = 2.0F;
    /** Lowest gift weight that counts as "adora". */
    private static final float LOVED_WEIGHT = 4.0F;

    private FoodValue() {
    }

    /**
     * Satiety points {@code stack} is worth to {@code eater}, or 0 for anything with no nutrition
     * to give. Only ever called for a helping he actually swallows; food he refuses never gets
     * here.
     */
    public static float pointsFor(ItemStack stack, LivingEntity eater, GiftReaction reaction) {
        FoodProperties food = stack.getFoodProperties(eater);
        if (food == null) {
            return 0.0F;
        }
        return food.getNutrition() * bandFor(reaction) * Config.satietyNutritionMultiplier;
    }

    /**
     * The multiplier for how well he takes this item.
     *
     * <p>Neutral is worth a full 1.0 on purpose, and this is the one place the band must not be
     * "simplified" into something linear in the weight: potatoes and carrots sit at 0 on the gift
     * table, and a linear band would have a carrot feed him nothing at all. A carrot feeds him
     * like bread does, only without the joy.
     */
    private static float bandFor(GiftReaction reaction) {
        if (reaction.weight() >= LOVED_WEIGHT) {
            return Config.satietyLovedMultiplier;
        }
        return reaction.weight() >= LIKED_WEIGHT ? Config.satietyLikedMultiplier : NEUTRAL_BAND;
    }
}
