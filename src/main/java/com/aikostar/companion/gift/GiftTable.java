package com.aikostar.companion.gift;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * The gift table of {@code planos/itens.md}: what the companion thinks of the item you just
 * handed him.
 *
 * <p>Deliberately not exhaustive. Only the items the design actually names get an entry; anything
 * else falls through to a small, mostly harmless reaction ({@link #UNKNOWN}, or {@link #FOOD} for
 * anything edible), so the table never has to keep up with the whole game.
 *
 * <p>Where the original document listed the same item twice with different values (sand, bricks),
 * the harsher of the two entries wins — he complains about them in the "não gosta" section, which
 * reads as the more considered judgement.
 */
public final class GiftTable {
    /** Anything not in the table: he does not know what it is, and that is mildly interesting. */
    public static final GiftReaction UNKNOWN = GiftReaction.of(0.5F, GiftEmotion.CURIOSIDADE, 1.0F);
    /** Any edible item with no entry of its own; food is food. */
    public static final GiftReaction FOOD = GiftReaction.of(1.0F, GiftEmotion.FELICIDADE, 1.0F);

    private static final GiftReaction WEAPON = GiftReaction.of(-3.0F, GiftEmotion.DESCONFIANCA, 3.0F);
    private static final GiftReaction COMBAT_GEAR = GiftReaction.of(-2.0F, GiftEmotion.DESCONFIANCA, 2.0F);
    private static final GiftReaction CANDLE = GiftReaction.of(2.0F, GiftEmotion.CURIOSIDADE, 1.0F);
    private static final GiftReaction FLOWER = GiftReaction.of(2.0F, GiftEmotion.FELICIDADE, 1.0F);
    private static final GiftReaction WOOD = GiftReaction.of(1.0F, GiftEmotion.NEUTRALIDADE, 0.0F);
    private static final GiftReaction BED = GiftReaction.of(-1.0F);
    private static final GiftReaction ARROW = GiftReaction.of(-3.0F, GiftEmotion.DESCONFIANCA, 2.0F);

    private static final GiftReaction GOOD_POTION = GiftReaction.of(3.0F, GiftEmotion.CURIOSIDADE, 3.0F);
    private static final GiftReaction POISON_POTION = GiftReaction.of(-4.0F, GiftEmotion.DESCONFIANCA, 4.0F);
    private static final GiftReaction HARMING_POTION = GiftReaction.of(-5.0F, GiftEmotion.RAIVA, 5.0F);
    private static final GiftReaction BAD_POTION = GiftReaction.of(-4.0F, GiftEmotion.DESCONFIANCA, 3.0F);

    private static final Map<Item, GiftReaction> ITEMS = new HashMap<>();

    static {
        // 1. Adora
        put(GiftReaction.of(3.0F, GiftEmotion.CURIOSIDADE, 2.0F), Items.FEATHER);
        put(GiftReaction.of(5.0F, GiftEmotion.FELICIDADE, 3.0F),
                Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.GOLDEN_CARROT);
        put(GiftReaction.of(4.0F, GiftEmotion.DIVERSAO, 3.0F),
                Items.PUMPKIN, Items.CARVED_PUMPKIN, Items.JACK_O_LANTERN);
        put(GiftReaction.of(5.0F, GiftEmotion.EXCITACAO, 4.0F), Items.FIREWORK_STAR, Items.FIREWORK_ROCKET);
        put(GiftReaction.of(5.0F, GiftEmotion.DIVERSAO, 5.0F), Items.TNT);
        put(GiftReaction.of(4.0F, GiftEmotion.CURIOSIDADE, 3.0F), Items.BLAZE_ROD);
        put(GiftReaction.of(4.0F, GiftEmotion.CURIOSIDADE, 2.0F), Items.RABBIT_FOOT);
        put(GiftReaction.of(3.0F, GiftEmotion.DIVERSAO, 2.0F), Items.BONE);
        put(GiftReaction.of(2.0F, GiftEmotion.EGO, 3.0F), Items.DIAMOND);
        put(GiftReaction.of(3.0F, GiftEmotion.CURIOSIDADE, 2.0F), Items.AMETHYST_SHARD);
        put(GiftReaction.of(3.0F, GiftEmotion.CURIOSIDADE, 4.0F),
                Items.BOOK, Items.WRITABLE_BOOK, Items.WRITTEN_BOOK, Items.ENCHANTED_BOOK,
                Items.MAP, Items.FILLED_MAP);
        put(GiftReaction.of(2.0F, GiftEmotion.CURIOSIDADE, 3.0F), Items.COMPASS, Items.RECOVERY_COMPASS);

        // 2. Gosta
        put(GiftReaction.of(1.0F, GiftEmotion.FELICIDADE, 1.0F), Items.APPLE);
        put(GiftReaction.of(2.0F, GiftEmotion.FELICIDADE, 2.0F), Items.COOKIE);
        put(GiftReaction.of(3.0F, GiftEmotion.FELICIDADE, 3.0F), Items.CAKE);
        put(GiftReaction.of(1.0F, GiftEmotion.DIVERSAO, 1.0F), Items.MELON, Items.MELON_SLICE);
        put(GiftReaction.of(2.0F, GiftEmotion.DIVERSAO, 2.0F), Items.FLINT_AND_STEEL, Items.FLINT);
        put(GiftReaction.of(2.0F, GiftEmotion.CURIOSIDADE, 2.0F),
                Items.COBWEB, Items.NAUTILUS_SHELL, Items.SCUTE);
        put(GiftReaction.of(1.0F, GiftEmotion.CURIOSIDADE, 1.0F), Items.STRING);
        put(GiftReaction.of(2.0F, GiftEmotion.FELICIDADE, 2.0F),
                Items.BEEF, Items.COOKED_BEEF, Items.PORKCHOP, Items.COOKED_PORKCHOP,
                Items.CHICKEN, Items.COOKED_CHICKEN, Items.MUTTON, Items.COOKED_MUTTON,
                Items.RABBIT, Items.COOKED_RABBIT, Items.BREAD, Items.BAKED_POTATO, Items.PUMPKIN_PIE);
        put(GiftReaction.of(1.0F, GiftEmotion.FELICIDADE, 1.0F),
                Items.MUSHROOM_STEW, Items.RABBIT_STEW, Items.BEETROOT_SOUP, Items.SUSPICIOUS_STEW,
                Items.COD, Items.COOKED_COD, Items.SALMON, Items.COOKED_SALMON, Items.TROPICAL_FISH,
                Items.BEETROOT, Items.SWEET_BERRIES, Items.GLOW_BERRIES, Items.HONEY_BOTTLE);

        // 3. Estranhos
        put(GiftReaction.of(0.0F), Items.POTATO, Items.CARROT, Items.COBBLESTONE, Items.BUCKET,
                Items.BRICK, Items.LADDER, Items.CHORUS_FRUIT, Items.DRIED_KELP);
        put(GiftReaction.of(1.0F, GiftEmotion.CURIOSIDADE, 1.0F),
                Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS,
                Items.TORCHFLOWER_SEEDS, Items.PITCHER_POD, Items.BOW);
        put(GiftReaction.of(2.0F, GiftEmotion.DIVERSAO, 2.0F), Items.FISHING_ROD);

        // 4. Não gosta
        put(GiftReaction.of(-2.0F, GiftEmotion.IRRITACAO, 1.0F), Items.POISONOUS_POTATO, Items.BRUSH);
        put(GiftReaction.of(-2.0F, GiftEmotion.IRRITACAO, 2.0F), Items.WATER_BUCKET);
        put(GiftReaction.of(-1.0F, GiftEmotion.TEDIO, 1.0F),
                Items.GRAVEL, Items.SAND, Items.RED_SAND, Items.BRICKS);
        put(GiftReaction.of(-2.0F, GiftEmotion.NOJO, 2.0F), Items.ROTTEN_FLESH);
        put(GiftReaction.of(-3.0F, GiftEmotion.NOJO, 3.0F),
                Items.PUFFERFISH, Items.SPIDER_EYE, Items.FERMENTED_SPIDER_EYE);
        put(GiftReaction.of(-1.0F, GiftEmotion.DESCONFIANCA, 1.0F), Items.MILK_BUCKET);

        // 5. Detesta
        put(GiftReaction.of(-4.0F, GiftEmotion.MEDO, 2.0F, GiftEmotion.IRRITACAO, 3.0F), Items.WITHER_ROSE);
        put(GiftReaction.of(-5.0F, GiftEmotion.RAIVA, 4.0F), Items.LAVA_BUCKET);
        put(COMBAT_GEAR, Items.SHIELD, Items.CROSSBOW);
        put(WEAPON, Items.TRIDENT);
    }

    private GiftTable() {
    }

    /** What the companion feels about being handed {@code stack}; never null. */
    public static GiftReaction lookup(ItemStack stack) {
        if (stack.isEmpty()) {
            return UNKNOWN;
        }

        GiftReaction listed = ITEMS.get(stack.getItem());
        if (listed != null) {
            return listed;
        }

        if (stack.getItem() instanceof PotionItem) {
            return potionReaction(stack);
        }
        if (stack.getItem() instanceof ArmorItem) {
            return COMBAT_GEAR;
        }
        if (stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES)) {
            return WEAPON;
        }
        if (stack.is(ItemTags.ARROWS)) {
            return ARROW;
        }
        if (stack.is(ItemTags.CANDLES)) {
            return CANDLE;
        }
        if (stack.is(ItemTags.FLOWERS)) {
            return FLOWER;
        }
        if (stack.is(ItemTags.BEDS)) {
            return BED;
        }
        if (stack.is(ItemTags.LOGS) || stack.is(ItemTags.PLANKS)) {
            return WOOD;
        }
        if (stack.getItem().isEdible()) {
            return FOOD;
        }
        return UNKNOWN;
    }

    /**
     * A potion is judged by what is in it: a curiosity when it is harmless, an insult when it is
     * not. Covers the drinkable, splash and lingering variants alike.
     */
    private static GiftReaction potionReaction(ItemStack stack) {
        GiftReaction worst = null;
        for (MobEffectInstance instance : PotionUtils.getMobEffects(stack)) {
            if (instance.getEffect() == MobEffects.HARM) {
                return HARMING_POTION;
            }
            if (instance.getEffect() == MobEffects.POISON) {
                worst = POISON_POTION;
            } else if (worst == null && instance.getEffect().getCategory() == MobEffectCategory.HARMFUL) {
                worst = BAD_POTION;
            }
        }
        return worst != null ? worst : GOOD_POTION;
    }

    private static void put(GiftReaction reaction, Item... items) {
        for (Item item : items) {
            ITEMS.put(item, reaction);
        }
    }
}
