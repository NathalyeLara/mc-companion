package com.aikostar.companion;

import com.aikostar.companion.mood.MoodAxis;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.EnumMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    private static final int TICKS_PER_SECOND = 20;
    private static final int TICKS_PER_MINUTE = 1200;

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.DoubleValue FOLLOW_RANGE = BUILDER
            .comment("How far the companion may stray from its owner before following again")
            .defineInRange("followRange", 10.0D, 1.0D, 64.0D);

    // The key and the model used to live here. They are per-player now — Mods > Companion > Config
    // writes them to the client's own credentials.json, which the client hands the server on every
    // login. A shared file is the wrong home for a personal credential: on a server it would mean
    // one player's key paying for everybody's companion, and it put a secret somewhere every
    // pack-sharing screenshot could reach. The two keys left behind in an existing
    // companion-common.toml are ignored by Forge, and are not worth code to delete.

    private static final Map<MoodAxis, ForgeConfigSpec.DoubleValue> MOOD_DECAY_PER_MINUTE = new EnumMap<>(MoodAxis.class);

    private static final ForgeConfigSpec.DoubleValue FEAR_GOAL_THRESHOLD;
    private static final ForgeConfigSpec.DoubleValue HAPPINESS_GOAL_THRESHOLD;
    private static final ForgeConfigSpec.DoubleValue BOREDOM_GOAL_THRESHOLD;
    private static final ForgeConfigSpec.DoubleValue CURIOSITY_GOAL_THRESHOLD;
    private static final ForgeConfigSpec.DoubleValue AI_DELTA_CLAMP;

    private static final ForgeConfigSpec.DoubleValue MEMORY_PROXIMITY_RADIUS;
    private static final ForgeConfigSpec.IntValue MEMORY_COMPANIONSHIP_MINUTES;
    private static final ForgeConfigSpec.DoubleValue MEMORY_COMPANIONSHIP_WEIGHT;
    private static final ForgeConfigSpec.IntValue MEMORY_ABSENCE_MINUTES;
    private static final ForgeConfigSpec.DoubleValue MEMORY_ABSENCE_WEIGHT;
    private static final ForgeConfigSpec.DoubleValue MEMORY_PROTECTION_WEIGHT;
    private static final ForgeConfigSpec.IntValue MEMORY_PROTECTION_WINDOW_SECONDS;
    private static final ForgeConfigSpec.DoubleValue MEMORY_ATTACK_WEIGHT;
    private static final ForgeConfigSpec.IntValue MEMORY_TRIGGER_COOLDOWN_SECONDS;
    private static final ForgeConfigSpec.DoubleValue MEMORY_RELATION_PER_WEIGHT;
    private static final ForgeConfigSpec.DoubleValue MEMORY_REPARATION_FACTOR;
    private static final ForgeConfigSpec.DoubleValue MEMORY_GIFT_MOOD_SCALE;
    private static final ForgeConfigSpec.IntValue MEMORY_GIFT_COOLDOWN_SECONDS;

    private static final ForgeConfigSpec.IntValue SPEECH_COOLDOWN_SECONDS;
    private static final ForgeConfigSpec.IntValue SPEECH_RETRY_SECONDS;
    private static final ForgeConfigSpec.IntValue BIOME_DWELL_SECONDS;
    private static final ForgeConfigSpec.IntValue BIOME_REVISIT_MINUTES;
    private static final ForgeConfigSpec.IntValue STRUCTURE_REVISIT_MINUTES;
    private static final ForgeConfigSpec.IntValue SPEECH_QUOTA_SIZE;
    private static final ForgeConfigSpec.IntValue SPEECH_QUOTA_HITS;
    private static final ForgeConfigSpec.IntValue DIALOGUE_TIMEOUT_SECONDS;

    private static final ForgeConfigSpec.IntValue SILENCE_FLOOR_SECONDS;
    private static final ForgeConfigSpec.IntValue IDLE_CHECK_SECONDS;
    private static final ForgeConfigSpec.DoubleValue IDLE_CHANCE;
    private static final ForgeConfigSpec.IntValue IDLE_COOLDOWN_MINUTES;
    private static final ForgeConfigSpec.DoubleValue MOOD_THRESHOLD_DEVIATION;
    private static final ForgeConfigSpec.DoubleValue MOB_ATTACK_CHANCE;
    private static final ForgeConfigSpec.IntValue MOB_ATTACK_COOLDOWN_SECONDS;
    private static final ForgeConfigSpec.IntValue PLAYER_ATTACK_COOLDOWN_SECONDS;
    private static final ForgeConfigSpec.DoubleValue STARE_CHANCE;
    private static final ForgeConfigSpec.IntValue STARE_COOLDOWN_SECONDS;
    private static final ForgeConfigSpec.DoubleValue STARE_RANGE;
    private static final ForgeConfigSpec.IntValue STARE_SECONDS;
    private static final ForgeConfigSpec.IntValue STARE_BACK_SECONDS;
    private static final ForgeConfigSpec.DoubleValue WEAPON_CHANCE;
    private static final ForgeConfigSpec.IntValue WEAPON_COOLDOWN_MINUTES;
    private static final ForgeConfigSpec.IntValue FOOD_COOLDOWN_SECONDS;
    private static final ForgeConfigSpec.IntValue GIFT_EXCHANGE_BUDGET;
    private static final ForgeConfigSpec.IntValue GIFT_LOCKOUT_SECONDS;
    private static final ForgeConfigSpec.BooleanValue SPEECH_SOUND_ENABLED;

    private static final ForgeConfigSpec.BooleanValue ENABLE_IDLE_SOUNDS;
    private static final ForgeConfigSpec.IntValue IDLE_SOUND_CHECK_SECONDS;
    private static final ForgeConfigSpec.DoubleValue IDLE_SOUND_CHANCE;
    private static final ForgeConfigSpec.DoubleValue IDLE_SOUND_MOOD_THRESHOLD_DEVIATION;
    private static final ForgeConfigSpec.IntValue BELL_COOLDOWN_SECONDS;
    private static final ForgeConfigSpec.IntValue SIGH_COOLDOWN_MINUTES;
    private static final ForgeConfigSpec.IntValue BREATHING_COOLDOWN_MINUTES;
    private static final ForgeConfigSpec.IntValue WHISTLING_COOLDOWN_MINUTES;
    private static final ForgeConfigSpec.IntValue HUMMING_COOLDOWN_MINUTES;
    private static final ForgeConfigSpec.DoubleValue BELL_VOLUME;
    private static final ForgeConfigSpec.DoubleValue SIGH_VOLUME;
    private static final ForgeConfigSpec.DoubleValue BREATHING_VOLUME;
    private static final ForgeConfigSpec.DoubleValue WHISTLING_VOLUME;
    private static final ForgeConfigSpec.DoubleValue HUMMING_VOLUME;

    private static final ForgeConfigSpec.DoubleValue SATIETY_DROP_PER_MINUTE;
    private static final ForgeConfigSpec.DoubleValue SATIETY_NUTRITION_MULTIPLIER;
    private static final ForgeConfigSpec.IntValue SATIETY_HUNGRY_THRESHOLD;
    private static final ForgeConfigSpec.IntValue SATIETY_STARVING_THRESHOLD;
    private static final ForgeConfigSpec.DoubleValue SATIETY_LIKED_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue SATIETY_LOVED_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue SATIETY_IRRITATION_FLOOR_HUNGRY;
    private static final ForgeConfigSpec.DoubleValue SATIETY_IRRITATION_FLOOR_STARVING;
    private static final ForgeConfigSpec.DoubleValue SATIETY_SADNESS_FLOOR_STARVING;
    private static final ForgeConfigSpec.DoubleValue SATIETY_HUNGRY_LINE_CHANCE;
    private static final ForgeConfigSpec.DoubleValue SATIETY_STARVING_LINE_CHANCE;
    private static final ForgeConfigSpec.DoubleValue SATIETY_REGEN_PER_SECOND;
    private static final ForgeConfigSpec.DoubleValue SATIETY_REGEN_COST_PER_HEALTH;
    private static final ForgeConfigSpec.IntValue SATIETY_REGEN_DELAY_SECONDS;

    private static final ForgeConfigSpec.DoubleValue PREFERENCE_GAIN_PER_MEAL;
    private static final ForgeConfigSpec.DoubleValue PREFERENCE_DECAY_PER_MINUTE;
    private static final ForgeConfigSpec.DoubleValue PREFERENCE_THRESHOLD;
    private static final ForgeConfigSpec.DoubleValue PREFERENCE_MAX_WEIGHT;
    private static final ForgeConfigSpec.DoubleValue PREFERENCE_FAVOURITE_MOOD_BONUS;
    private static final ForgeConfigSpec.IntValue PREFERENCE_MISSING_AFTER_MINUTES;

    static final ForgeConfigSpec SPEC;

    static {
        BUILDER.comment("Mood system: decay rates, behaviour thresholds and how much a single AI reply may move an axis")
                .push("mood");

        BUILDER.comment("How many points each axis moves back towards its baseline per in-game minute. 0 disables decay.")
                .push("decayPerMinute");
        for (MoodAxis axis : MoodAxis.values()) {
            MOOD_DECAY_PER_MINUTE.put(axis,
                    BUILDER.defineInRange(axis.getKey(), axis.getDefaultDecayPerMinute(), 0.0D, 100.0D));
        }
        BUILDER.pop();

        BUILDER.comment("An axis at or above its threshold switches the matching behaviour goal on")
                .push("goalThresholds");
        FEAR_GOAL_THRESHOLD = BUILDER
                .comment("Fear: keep away from dangerous mobs")
                .defineInRange("fear", 70.0D, 0.0D, 100.0D);
        HAPPINESS_GOAL_THRESHOLD = BUILDER
                .comment("Happiness: approach the owner unprompted")
                .defineInRange("happiness", 70.0D, 0.0D, 100.0D);
        BOREDOM_GOAL_THRESHOLD = BUILDER
                .comment("Boredom: wander around while the owner is far away")
                .defineInRange("boredom", 70.0D, 0.0D, 100.0D);
        CURIOSITY_GOAL_THRESHOLD = BUILDER
                .comment("Curiosity: investigate nearby items and structures")
                .defineInRange("curiosity", 70.0D, 0.0D, 100.0D);
        BUILDER.pop();

        AI_DELTA_CLAMP = BUILDER
                .comment("Largest mood change a single AI reply may apply to one axis, in either direction")
                .defineInRange("aiDeltaClamp", 5.0D, 0.0D, 100.0D);

        BUILDER.pop();

        BUILDER.comment("Memory triggers: how far, how long and how hard each memorable event lands")
                .push("memory");
        MEMORY_PROXIMITY_RADIUS = BUILDER
                .comment("Distance within which the owner counts as being 'with' the companion")
                .defineInRange("proximityRadius", 16.0D, 1.0D, 128.0D);
        MEMORY_COMPANIONSHIP_MINUTES = BUILDER
                .comment("Uninterrupted minutes near the owner that record one companionship memory")
                .defineInRange("companionshipMinutes", 10, 1, 600);
        MEMORY_COMPANIONSHIP_WEIGHT = BUILDER
                .comment("Weight of a companionship memory")
                .defineInRange("companionshipWeight", 1.0D, 0.0D, 5.0D);
        MEMORY_ABSENCE_MINUTES = BUILDER
                .comment("Minutes away from the owner that record one abandonment memory, and repeat after")
                .defineInRange("absenceMinutes", 20, 1, 600);
        MEMORY_ABSENCE_WEIGHT = BUILDER
                .comment("Weight of an abandonment memory (negative)")
                .defineInRange("absenceWeight", -1.0D, -5.0D, 0.0D);
        MEMORY_PROTECTION_WEIGHT = BUILDER
                .comment("Weight when the owner kills a mob that was attacking the companion; wounding it scores half")
                .defineInRange("protectionWeight", 2.0D, 0.0D, 5.0D);
        MEMORY_PROTECTION_WINDOW_SECONDS = BUILDER
                .comment("How long an aggressor stays 'the mob attacking the companion' after it lands a hit")
                .defineInRange("protectionWindowSeconds", 10, 1, 300);
        MEMORY_ATTACK_WEIGHT = BUILDER
                .comment("Weight when the owner damages the companion (negative)")
                .defineInRange("attackWeight", -2.0D, -5.0D, 0.0D);
        MEMORY_TRIGGER_COOLDOWN_SECONDS = BUILDER
                .comment("Minimum gap between two combat memories of the same kind, so one fight is not logged 20 times")
                .defineInRange("triggerCooldownSeconds", 5, 0, 300);
        MEMORY_RELATION_PER_WEIGHT = BUILDER
                .comment("Relationship points moved per point of memory weight")
                .defineInRange("relationPerWeight", 0.5D, 0.0D, 10.0D);
        MEMORY_REPARATION_FACTOR = BUILDER
                .comment("Weight a good event wears off the companion's grudges, per point of its own weight. 0 means only time forgives.")
                .defineInRange("reparationFactor", 0.5D, 0.0D, 5.0D);
        MEMORY_GIFT_MOOD_SCALE = BUILDER
                .comment("Mood points moved per point of the 1-5 emotion column of the gift table")
                .defineInRange("giftMoodScale", 4.0D, 0.0D, 20.0D);
        MEMORY_GIFT_COOLDOWN_SECONDS = BUILDER
                .comment("Minimum gap between two gifts, so a stack cannot be click-farmed into a memory flood")
                .defineInRange("giftCooldownSeconds", 2, 0, 300);
        BUILDER.pop();

        BUILDER.comment("Reactive speech: how often the companion may speak on its own and what counts as a fresh trigger")
                .push("speech");
        SPEECH_COOLDOWN_SECONDS = BUILDER
                .comment("Minimum gap between two lines from the same companion, whatever the trigger")
                .defineInRange("speechCooldownSeconds", 90, 0, 3600);
        SPEECH_RETRY_SECONDS = BUILDER
                .comment("Gap after a call that produced no line at all, instead of the full cooldown")
                .defineInRange("speechRetrySeconds", 10, 0, 3600);
        BIOME_DWELL_SECONDS = BUILDER
                .comment("Time inside a new biome before it counts as 'entered'")
                .defineInRange("biomeDwellSeconds", 5, 0, 300);
        BIOME_REVISIT_MINUTES = BUILDER
                .comment("A biome already commented on does not trigger again before this")
                .defineInRange("biomeRevisitMinutes", 30, 1, 600);
        STRUCTURE_REVISIT_MINUTES = BUILDER
                .comment("Same for structures")
                .defineInRange("structureRevisitMinutes", 30, 1, 600);
        SPEECH_QUOTA_SIZE = BUILDER
                .comment("Size of the quota token bag")
                .defineInRange("speechQuotaSize", 5, 1, 50);
        SPEECH_QUOTA_HITS = BUILDER
                .comment("How many tokens in the bag are 'speak'; clamped to the bag size")
                .defineInRange("speechQuotaHits", 2, 0, 50);
        DIALOGUE_TIMEOUT_SECONDS = BUILDER
                .comment("How long the companion waits for the player to type an answer before"
                        + " giving up on its line")
                .defineInRange("dialogueTimeoutSeconds", 60, 5, 600);
        BUILDER.pop();

        BUILDER.comment("Local speech: written lines picked in game, with no API call and no cost attached")
                .push("localSpeech");
        SILENCE_FLOOR_SECONDS = BUILDER
                .comment("Minimum gap between any two lines, local or AI, so the companion never talks over itself")
                .defineInRange("silenceFloorSeconds", 20, 0, 3600);
        IDLE_CHECK_SECONDS = BUILDER
                .comment("Gap between two idle chatter rolls")
                .defineInRange("idleCheckSeconds", 20, 1, 3600);
        IDLE_CHANCE = BUILDER
                .comment("Chance of an idle line per roll")
                .defineInRange("idleChance", 0.08D, 0.0D, 1.0D);
        IDLE_COOLDOWN_MINUTES = BUILDER
                .comment("Minimum gap between two idle lines")
                .defineInRange("idleCooldownMinutes", 4, 0, 600);
        MOOD_THRESHOLD_DEVIATION = BUILDER
                .comment("How far an axis must sit above its own baseline to count as standing out and pick the mood block")
                .defineInRange("moodThresholdDeviation", 35.0D, 0.0D, 100.0D);
        MOB_ATTACK_CHANCE = BUILDER
                .comment("Chance of a line when a mob hits the companion")
                .defineInRange("mobAttackChance", 0.25D, 0.0D, 1.0D);
        MOB_ATTACK_COOLDOWN_SECONDS = BUILDER
                .comment("Minimum gap between two lines about being hit by a mob")
                .defineInRange("mobAttackCooldownSeconds", 60, 0, 3600);
        PLAYER_ATTACK_COOLDOWN_SECONDS = BUILDER
                .comment("Minimum gap between two lines about the owner hitting the companion; the chance is always 100%")
                .defineInRange("playerAttackCooldownSeconds", 30, 0, 3600);
        STARE_CHANCE = BUILDER
                .comment("Chance of a line once the owner has stared long enough")
                .defineInRange("stareChance", 0.70D, 0.0D, 1.0D);
        STARE_COOLDOWN_SECONDS = BUILDER
                .comment("Minimum gap between two lines about being stared at")
                .defineInRange("stareCooldownSeconds", 90, 0, 3600);
        STARE_RANGE = BUILDER
                .comment("Largest distance at which the owner's aim counts as staring")
                .defineInRange("stareRange", 8.0D, 1.0D, 64.0D);
        STARE_SECONDS = BUILDER
                .comment("Uninterrupted seconds of aim before the stare fires")
                .defineInRange("stareSeconds", 4, 1, 300);
        STARE_BACK_SECONDS = BUILDER
                .comment("How long the companion holds the owner's gaze once the stare is noticed. 0 turns staring back off.")
                .defineInRange("stareBackSeconds", 7, 0, 60);
        WEAPON_CHANCE = BUILDER
                .comment("Chance of a line when the owner holds a weapon")
                .defineInRange("weaponChance", 0.60D, 0.0D, 1.0D);
        WEAPON_COOLDOWN_MINUTES = BUILDER
                .comment("Minimum gap between two lines about the same kind of weapon")
                .defineInRange("weaponCooldownMinutes", 5, 0, 600);
        FOOD_COOLDOWN_SECONDS = BUILDER
                .comment("Minimum gap between two lines about being given food")
                .defineInRange("foodCooldownSeconds", 30, 0, 3600);
        GIFT_EXCHANGE_BUDGET = BUILDER
                .comment("How many complete non-edible gift exchanges the companion accepts before it needs a pause")
                .defineInRange("giftExchangeBudget", 2, 1, 20);
        GIFT_LOCKOUT_SECONDS = BUILDER
                .comment("How long the companion refuses further non-edible gifts once the budget above is spent")
                .defineInRange("giftLockoutSeconds", 180, 0, 3600);
        SPEECH_SOUND_ENABLED = BUILDER
                .comment("Play a sound alongside a line. Off until a sound file exists.")
                .define("speechSoundEnabled", false);
        BUILDER.pop();

        BUILDER.comment("Idle sounds: body noises the companion makes on its own, with no tie to speech or interaction")
                .push("idleSounds");
        ENABLE_IDLE_SOUNDS = BUILDER
                .comment("Master switch for the whole idle sound system")
                .define("enableIdleSounds", true);
        IDLE_SOUND_CHECK_SECONDS = BUILDER
                .comment("Gap between two idle sound rolls")
                .defineInRange("checkSeconds", 15, 1, 3600);
        IDLE_SOUND_CHANCE = BUILDER
                .comment("Chance of a sound per roll")
                .defineInRange("chance", 0.30D, 0.0D, 1.0D);
        IDLE_SOUND_MOOD_THRESHOLD_DEVIATION = BUILDER
                .comment("How far an axis must sit above its own baseline to count as standing out and pick the sound group")
                .defineInRange("moodThresholdDeviation", 35.0D, 0.0D, 100.0D);
        BELL_COOLDOWN_SECONDS = BUILDER
                .comment("Minimum gap between two bell sounds")
                .defineInRange("bellCooldownSeconds", 25, 0, 3600);
        SIGH_COOLDOWN_MINUTES = BUILDER
                .comment("Minimum gap between two sighs")
                .defineInRange("sighCooldownMinutes", 1, 0, 600);
        BREATHING_COOLDOWN_MINUTES = BUILDER
                .comment("Minimum gap between two breathing sounds")
                .defineInRange("breathingCooldownMinutes", 1, 0, 600);
        WHISTLING_COOLDOWN_MINUTES = BUILDER
                .comment("Minimum gap between two whistles")
                .defineInRange("whistlingCooldownMinutes", 2, 0, 600);
        HUMMING_COOLDOWN_MINUTES = BUILDER
                .comment("Minimum gap between two hums")
                .defineInRange("hummingCooldownMinutes", 2, 0, 600);
        BELL_VOLUME = BUILDER
                .comment("Bell volume, 1.0 being the loudest. The files are all normalised to the same loudness,",
                        "so these five numbers are the whole balance between the groups. Volume below 1.0",
                        "makes a sound quieter but does not shorten its 16 block range.")
                .defineInRange("bellVolume", 1.0D, 0.0D, 1.0D);
        SIGH_VOLUME = BUILDER
                .comment("Sigh volume")
                .defineInRange("sighVolume", 0.26D, 0.0D, 1.0D);
        BREATHING_VOLUME = BUILDER
                .comment("Breathing volume. Kept low: it is a close, intimate sound and he is often nearby.")
                .defineInRange("breathingVolume", 0.09D, 0.0D, 1.0D);
        WHISTLING_VOLUME = BUILDER
                .comment("Whistling volume")
                .defineInRange("whistlingVolume", 0.8D, 0.0D, 1.0D);
        HUMMING_VOLUME = BUILDER
                .comment("Humming volume")
                .defineInRange("hummingVolume", 0.8D, 0.0D, 1.0D);
        BUILDER.pop();

        BUILDER.comment("Satiety: how fast the companion gets hungry, what eating gives back and what hunger does to it")
                .push("satiety");
        SATIETY_DROP_PER_MINUTE = BUILDER
                .comment("Satiety points lost per in-game minute. At 0.55 a full meter empties in about three hours.",
                        "0 turns hunger off entirely.")
                .defineInRange("dropPerMinute", 0.55D, 0.0D, 100.0D);
        SATIETY_NUTRITION_MULTIPLIER = BUILDER
                .comment("The K of nutrition x taste band x K: how many satiety points one nutrition point is worth")
                .defineInRange("nutritionMultiplier", 3.0D, 0.1D, 20.0D);
        SATIETY_HUNGRY_THRESHOLD = BUILDER
                .comment("Below this he accepts food and the stage becomes hungry")
                .defineInRange("hungryThreshold", 60, 0, 100);
        SATIETY_STARVING_THRESHOLD = BUILDER
                .comment("Below this the stage becomes starving")
                .defineInRange("starvingThreshold", 25, 0, 100);
        SATIETY_LIKED_MULTIPLIER = BUILDER
                .comment("Taste band for gift table deltas 2-3. The neutral band is fixed at 1.0 and is not",
                        "configurable: it is what normal nutrition means, and moving it rescales everything else.")
                .defineInRange("likedMultiplier", 1.25D, 0.1D, 5.0D);
        SATIETY_LOVED_MULTIPLIER = BUILDER
                .comment("Taste band for gift table deltas of 4 or more")
                .defineInRange("lovedMultiplier", 1.5D, 0.1D, 5.0D);
        SATIETY_IRRITATION_FLOOR_HUNGRY = BUILDER
                .comment("Irritation cannot decay below this while he is hungry")
                .defineInRange("irritationFloorHungry", 25.0D, 0.0D, 100.0D);
        SATIETY_IRRITATION_FLOOR_STARVING = BUILDER
                .comment("Irritation floor while starving")
                .defineInRange("irritationFloorStarving", 50.0D, 0.0D, 100.0D);
        SATIETY_SADNESS_FLOOR_STARVING = BUILDER
                .comment("Sadness floor, starving only; being merely hungry does not make him sad")
                .defineInRange("sadnessFloorStarving", 30.0D, 0.0D, 100.0D);
        SATIETY_HUNGRY_LINE_CHANCE = BUILDER
                .comment("Chance an idle line becomes a hunger line instead, while hungry")
                .defineInRange("hungryLineChance", 0.5D, 0.0D, 1.0D);
        SATIETY_STARVING_LINE_CHANCE = BUILDER
                .comment("Same, while starving")
                .defineInRange("starvingLineChance", 0.8D, 0.0D, 1.0D);
        SATIETY_REGEN_PER_SECOND = BUILDER
                .comment("Health he gets back per second while full (at or above hungryThreshold). He never heals otherwise.",
                        "0 turns regeneration off.")
                .defineInRange("regenPerSecond", 1.0D, 0.0D, 100.0D);
        SATIETY_REGEN_COST_PER_HEALTH = BUILDER
                .comment("Satiety points each healed health point costs. At 0.08 healing 500 health takes 40 points:",
                        "a full meter heals him once from near death, down to the hungry threshold.")
                .defineInRange("regenCostPerHealth", 0.08D, 0.0D, 10.0D);
        SATIETY_REGEN_DELAY_SECONDS = BUILDER
                .comment("Seconds after the last hit before he starts healing, so it does not happen mid-fight")
                .defineInRange("regenDelaySeconds", 5, 0, 600);
        BUILDER.pop();

        BUILDER.comment("Food preference: the weight per item that decides which food he has grown to favour.",
                        "The numbers are a balance, not six independent knobs. At the defaults, feeding one item",
                        "at roughly five meals an hour nets +4.17/h (7.5 gained, 3.33 decayed) and reaches the",
                        "threshold of 10 in about 2h24; stopping falls back to 0 in 3h. Dropping gainPerMeal to",
                        "1.0 alone leaves +1.67/h, which pushes the threshold out to six hours.")
                .push("preference");
        PREFERENCE_GAIN_PER_MEAL = BUILDER
                .comment("Weight added to an item each time it is eaten")
                .defineInRange("gainPerMeal", 1.5D, 0.0D, 20.0D);
        PREFERENCE_DECAY_PER_MINUTE = BUILDER
                .comment("Weight each item loses per in-game minute. 0 means he never forgets.")
                .defineInRange("decayPerMinute", 0.056D, 0.0D, 10.0D);
        PREFERENCE_THRESHOLD = BUILDER
                .comment("Weight from which the top item counts as a favourite for the speech pools")
                .defineInRange("threshold", 10.0D, 0.0D, 100.0D);
        PREFERENCE_MAX_WEIGHT = BUILDER
                .comment("Ceiling on the weight of any one item")
                .defineInRange("maxWeight", 20.0D, 1.0D, 100.0D);
        PREFERENCE_FAVOURITE_MOOD_BONUS = BUILDER
                .comment("Extra happiness on top of the usual gift reaction when the food eaten is the favourite")
                .defineInRange("favouriteMoodBonus", 1.0D, 0.0D, 20.0D);
        PREFERENCE_MISSING_AFTER_MINUTES = BUILDER
                .comment("Minutes without eating the favourite before the missing-it line unlocks")
                .defineInRange("missingAfterMinutes", 20, 0, 600);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    public static double followRange;

    public static double fearGoalThreshold = 70.0D;
    public static double happinessGoalThreshold = 70.0D;
    public static double boredomGoalThreshold = 70.0D;
    public static double curiosityGoalThreshold = 70.0D;
    public static double aiDeltaClamp = 5.0D;

    public static double memoryProximityRadius = 16.0D;
    public static int memoryCompanionshipTicks = 10 * TICKS_PER_MINUTE;
    public static float memoryCompanionshipWeight = 1.0F;
    public static int memoryAbsenceTicks = 20 * TICKS_PER_MINUTE;
    public static float memoryAbsenceWeight = -1.0F;
    public static float memoryProtectionWeight = 2.0F;
    public static int memoryProtectionWindowTicks = 10 * TICKS_PER_SECOND;
    public static float memoryAttackWeight = -2.0F;
    public static int memoryTriggerCooldownTicks = 5 * TICKS_PER_SECOND;
    public static float memoryRelationPerWeight = 0.5F;
    public static float memoryReparationFactor = 0.5F;
    public static float memoryGiftMoodScale = 4.0F;
    public static int memoryGiftCooldownTicks = 2 * TICKS_PER_SECOND;

    public static int speechCooldownTicks = 90 * TICKS_PER_SECOND;
    public static int speechRetryTicks = 10 * TICKS_PER_SECOND;
    public static int biomeDwellTicks = 5 * TICKS_PER_SECOND;
    public static int biomeRevisitTicks = 30 * TICKS_PER_MINUTE;
    public static int structureRevisitTicks = 30 * TICKS_PER_MINUTE;
    public static int speechQuotaSize = 5;
    public static int speechQuotaHits = 2;
    public static int dialogueTimeoutTicks = 60 * TICKS_PER_SECOND;

    public static int silenceFloorTicks = 20 * TICKS_PER_SECOND;
    public static int idleCheckTicks = 20 * TICKS_PER_SECOND;
    public static float idleChance = 0.08F;
    public static int idleCooldownTicks = 4 * TICKS_PER_MINUTE;
    public static float moodThresholdDeviation = 35.0F;
    public static float mobAttackChance = 0.25F;
    public static int mobAttackCooldownTicks = 60 * TICKS_PER_SECOND;
    public static int playerAttackCooldownTicks = 30 * TICKS_PER_SECOND;
    public static float stareChance = 0.70F;
    public static int stareCooldownTicks = 90 * TICKS_PER_SECOND;
    public static double stareRange = 8.0D;
    public static int stareTicks = 4 * TICKS_PER_SECOND;
    public static int stareBackTicks = 7 * TICKS_PER_SECOND;
    public static float weaponChance = 0.60F;
    public static int weaponCooldownTicks = 5 * TICKS_PER_MINUTE;
    public static int foodCooldownTicks = 30 * TICKS_PER_SECOND;
    public static int giftExchangeBudget = 2;
    public static int giftLockoutSeconds = 180;
    public static boolean speechSoundEnabled = false;

    public static boolean enableIdleSounds = true;
    public static int idleSoundCheckTicks = 15 * TICKS_PER_SECOND;
    public static float idleSoundChance = 0.30F;
    public static float idleSoundMoodThresholdDeviation = 35.0F;
    public static int bellCooldownTicks = 25 * TICKS_PER_SECOND;
    public static int sighCooldownTicks = 1 * TICKS_PER_MINUTE;
    public static int breathingCooldownTicks = 1 * TICKS_PER_MINUTE;
    public static int whistlingCooldownTicks = 2 * TICKS_PER_MINUTE;
    public static int hummingCooldownTicks = 2 * TICKS_PER_MINUTE;
    public static float bellVolume = 1.0F;
    public static float sighVolume = 0.26F;
    public static float breathingVolume = 0.09F;
    public static float whistlingVolume = 0.8F;
    public static float hummingVolume = 0.8F;

    public static float satietyDropPerTick = 0.55F / TICKS_PER_MINUTE;
    public static float satietyNutritionMultiplier = 3.0F;
    public static int satietyHungryThreshold = 60;
    public static int satietyStarvingThreshold = 25;
    public static float satietyLikedMultiplier = 1.25F;
    public static float satietyLovedMultiplier = 1.5F;
    public static float satietyIrritationFloorHungry = 25.0F;
    public static float satietyIrritationFloorStarving = 50.0F;
    public static float satietySadnessFloorStarving = 30.0F;
    public static float satietyHungryLineChance = 0.5F;
    public static float satietyStarvingLineChance = 0.8F;
    public static float satietyRegenPerTick = 1.0F / TICKS_PER_SECOND;
    public static float satietyRegenCostPerHealth = 0.08F;
    public static int satietyRegenDelayTicks = 5 * TICKS_PER_SECOND;

    public static float preferenceGainPerMeal = 1.5F;
    public static float preferenceDecayPerTick = 0.056F / TICKS_PER_MINUTE;
    public static float preferenceThreshold = 10.0F;
    public static float preferenceMaxWeight = 20.0F;
    public static float preferenceFavouriteMoodBonus = 1.0F;
    public static int preferenceMissingAfterTicks = 20 * TICKS_PER_MINUTE;

    /** Decay per tick for every axis, indexed by ordinal. Holds the axis defaults until the config loads. */
    private static final float[] MOOD_DECAY_PER_TICK = new float[MoodAxis.values().length];

    static {
        for (MoodAxis axis : MoodAxis.values()) {
            MOOD_DECAY_PER_TICK[axis.ordinal()] = axis.getDefaultDecayPerTick();
        }
    }

    /** How many points {@code axis} moves towards its baseline per tick. */
    public static float moodDecayPerTick(MoodAxis axis) {
        return MOOD_DECAY_PER_TICK[axis.ordinal()];
    }

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        followRange = FOLLOW_RANGE.get();

        for (Map.Entry<MoodAxis, ForgeConfigSpec.DoubleValue> entry : MOOD_DECAY_PER_MINUTE.entrySet()) {
            MOOD_DECAY_PER_TICK[entry.getKey().ordinal()] = (float) (entry.getValue().get() / TICKS_PER_MINUTE);
        }

        fearGoalThreshold = FEAR_GOAL_THRESHOLD.get();
        happinessGoalThreshold = HAPPINESS_GOAL_THRESHOLD.get();
        boredomGoalThreshold = BOREDOM_GOAL_THRESHOLD.get();
        curiosityGoalThreshold = CURIOSITY_GOAL_THRESHOLD.get();
        aiDeltaClamp = AI_DELTA_CLAMP.get();

        memoryProximityRadius = MEMORY_PROXIMITY_RADIUS.get();
        memoryCompanionshipTicks = MEMORY_COMPANIONSHIP_MINUTES.get() * TICKS_PER_MINUTE;
        memoryCompanionshipWeight = MEMORY_COMPANIONSHIP_WEIGHT.get().floatValue();
        memoryAbsenceTicks = MEMORY_ABSENCE_MINUTES.get() * TICKS_PER_MINUTE;
        memoryAbsenceWeight = MEMORY_ABSENCE_WEIGHT.get().floatValue();
        memoryProtectionWeight = MEMORY_PROTECTION_WEIGHT.get().floatValue();
        memoryProtectionWindowTicks = MEMORY_PROTECTION_WINDOW_SECONDS.get() * TICKS_PER_SECOND;
        memoryAttackWeight = MEMORY_ATTACK_WEIGHT.get().floatValue();
        memoryTriggerCooldownTicks = MEMORY_TRIGGER_COOLDOWN_SECONDS.get() * TICKS_PER_SECOND;
        memoryRelationPerWeight = MEMORY_RELATION_PER_WEIGHT.get().floatValue();
        memoryReparationFactor = MEMORY_REPARATION_FACTOR.get().floatValue();
        memoryGiftMoodScale = MEMORY_GIFT_MOOD_SCALE.get().floatValue();
        memoryGiftCooldownTicks = MEMORY_GIFT_COOLDOWN_SECONDS.get() * TICKS_PER_SECOND;

        speechCooldownTicks = SPEECH_COOLDOWN_SECONDS.get() * TICKS_PER_SECOND;
        speechRetryTicks = SPEECH_RETRY_SECONDS.get() * TICKS_PER_SECOND;
        biomeDwellTicks = BIOME_DWELL_SECONDS.get() * TICKS_PER_SECOND;
        biomeRevisitTicks = BIOME_REVISIT_MINUTES.get() * TICKS_PER_MINUTE;
        structureRevisitTicks = STRUCTURE_REVISIT_MINUTES.get() * TICKS_PER_MINUTE;
        speechQuotaSize = SPEECH_QUOTA_SIZE.get();
        speechQuotaHits = Math.min(SPEECH_QUOTA_HITS.get(), speechQuotaSize);
        dialogueTimeoutTicks = DIALOGUE_TIMEOUT_SECONDS.get() * TICKS_PER_SECOND;

        silenceFloorTicks = SILENCE_FLOOR_SECONDS.get() * TICKS_PER_SECOND;
        idleCheckTicks = IDLE_CHECK_SECONDS.get() * TICKS_PER_SECOND;
        idleChance = IDLE_CHANCE.get().floatValue();
        idleCooldownTicks = IDLE_COOLDOWN_MINUTES.get() * TICKS_PER_MINUTE;
        moodThresholdDeviation = MOOD_THRESHOLD_DEVIATION.get().floatValue();
        mobAttackChance = MOB_ATTACK_CHANCE.get().floatValue();
        mobAttackCooldownTicks = MOB_ATTACK_COOLDOWN_SECONDS.get() * TICKS_PER_SECOND;
        playerAttackCooldownTicks = PLAYER_ATTACK_COOLDOWN_SECONDS.get() * TICKS_PER_SECOND;
        stareChance = STARE_CHANCE.get().floatValue();
        stareCooldownTicks = STARE_COOLDOWN_SECONDS.get() * TICKS_PER_SECOND;
        stareRange = STARE_RANGE.get();
        stareTicks = STARE_SECONDS.get() * TICKS_PER_SECOND;
        stareBackTicks = STARE_BACK_SECONDS.get() * TICKS_PER_SECOND;
        weaponChance = WEAPON_CHANCE.get().floatValue();
        weaponCooldownTicks = WEAPON_COOLDOWN_MINUTES.get() * TICKS_PER_MINUTE;
        foodCooldownTicks = FOOD_COOLDOWN_SECONDS.get() * TICKS_PER_SECOND;
        giftExchangeBudget = GIFT_EXCHANGE_BUDGET.get();
        giftLockoutSeconds = GIFT_LOCKOUT_SECONDS.get();
        speechSoundEnabled = SPEECH_SOUND_ENABLED.get();

        enableIdleSounds = ENABLE_IDLE_SOUNDS.get();
        idleSoundCheckTicks = IDLE_SOUND_CHECK_SECONDS.get() * TICKS_PER_SECOND;
        idleSoundChance = IDLE_SOUND_CHANCE.get().floatValue();
        idleSoundMoodThresholdDeviation = IDLE_SOUND_MOOD_THRESHOLD_DEVIATION.get().floatValue();
        bellCooldownTicks = BELL_COOLDOWN_SECONDS.get() * TICKS_PER_SECOND;
        sighCooldownTicks = SIGH_COOLDOWN_MINUTES.get() * TICKS_PER_MINUTE;
        breathingCooldownTicks = BREATHING_COOLDOWN_MINUTES.get() * TICKS_PER_MINUTE;
        whistlingCooldownTicks = WHISTLING_COOLDOWN_MINUTES.get() * TICKS_PER_MINUTE;
        hummingCooldownTicks = HUMMING_COOLDOWN_MINUTES.get() * TICKS_PER_MINUTE;
        bellVolume = BELL_VOLUME.get().floatValue();
        sighVolume = SIGH_VOLUME.get().floatValue();
        breathingVolume = BREATHING_VOLUME.get().floatValue();
        whistlingVolume = WHISTLING_VOLUME.get().floatValue();
        hummingVolume = HUMMING_VOLUME.get().floatValue();

        satietyDropPerTick = (float) (SATIETY_DROP_PER_MINUTE.get() / TICKS_PER_MINUTE);
        satietyNutritionMultiplier = SATIETY_NUTRITION_MULTIPLIER.get().floatValue();
        satietyHungryThreshold = SATIETY_HUNGRY_THRESHOLD.get();
        satietyStarvingThreshold = SATIETY_STARVING_THRESHOLD.get();
        satietyLikedMultiplier = SATIETY_LIKED_MULTIPLIER.get().floatValue();
        satietyLovedMultiplier = SATIETY_LOVED_MULTIPLIER.get().floatValue();
        satietyIrritationFloorHungry = SATIETY_IRRITATION_FLOOR_HUNGRY.get().floatValue();
        satietyIrritationFloorStarving = SATIETY_IRRITATION_FLOOR_STARVING.get().floatValue();
        satietySadnessFloorStarving = SATIETY_SADNESS_FLOOR_STARVING.get().floatValue();
        satietyHungryLineChance = SATIETY_HUNGRY_LINE_CHANCE.get().floatValue();
        satietyStarvingLineChance = SATIETY_STARVING_LINE_CHANCE.get().floatValue();
        satietyRegenPerTick = (float) (SATIETY_REGEN_PER_SECOND.get() / TICKS_PER_SECOND);
        satietyRegenCostPerHealth = SATIETY_REGEN_COST_PER_HEALTH.get().floatValue();
        satietyRegenDelayTicks = SATIETY_REGEN_DELAY_SECONDS.get() * TICKS_PER_SECOND;

        preferenceGainPerMeal = PREFERENCE_GAIN_PER_MEAL.get().floatValue();
        preferenceDecayPerTick = (float) (PREFERENCE_DECAY_PER_MINUTE.get() / TICKS_PER_MINUTE);
        preferenceThreshold = PREFERENCE_THRESHOLD.get().floatValue();
        preferenceMaxWeight = PREFERENCE_MAX_WEIGHT.get().floatValue();
        preferenceFavouriteMoodBonus = PREFERENCE_FAVOURITE_MOOD_BONUS.get().floatValue();
        preferenceMissingAfterTicks = PREFERENCE_MISSING_AFTER_MINUTES.get() * TICKS_PER_MINUTE;
    }
}
