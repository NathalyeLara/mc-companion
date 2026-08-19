package com.aikostar.companion;

import com.aikostar.companion.ai.SpeechLanguage;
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

    /**
     * What {@code speechLanguage} falls back to, and what it ships as.
     *
     * <p>Read off {@link SpeechLanguage#DEFAULT} rather than spelled out again: that class is what
     * would name the language if this option ever went back to following the owner's client, and two
     * copies of "English" is one more than the number of places that answer should live in.
     */
    private static final String DEFAULT_SPEECH_LANGUAGE = SpeechLanguage.DEFAULT;

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.DoubleValue FOLLOW_RANGE = BUILDER
            .comment("How far the companion may stray from its owner before following again")
            .defineInRange("followRange", 10.0D, 1.0D, 64.0D);

    private static final ForgeConfigSpec.ConfigValue<String> OPENROUTER_API_KEY = BUILDER
            .comment("API key from https://openrouter.ai/settings/keys. Leave empty to disable chat.")
            .define("openrouterApiKey", "");

    private static final ForgeConfigSpec.ConfigValue<String> OPENROUTER_MODEL = BUILDER
            .comment("OpenRouter model slug used for companion chat")
            .define("openrouterModel", "nvidia/nemotron-nano-9b-v2:free");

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
    private static final ForgeConfigSpec.DoubleValue MEMORY_GIFT_MOOD_SCALE;
    private static final ForgeConfigSpec.IntValue MEMORY_GIFT_COOLDOWN_SECONDS;

    private static final ForgeConfigSpec.IntValue SPEECH_COOLDOWN_SECONDS;
    private static final ForgeConfigSpec.IntValue BIOME_DWELL_SECONDS;
    private static final ForgeConfigSpec.IntValue BIOME_REVISIT_MINUTES;
    private static final ForgeConfigSpec.IntValue STRUCTURE_REVISIT_MINUTES;
    private static final ForgeConfigSpec.IntValue SPEECH_QUOTA_SIZE;
    private static final ForgeConfigSpec.IntValue SPEECH_QUOTA_HITS;
    private static final ForgeConfigSpec.IntValue DIALOGUE_TIMEOUT_SECONDS;
    private static final ForgeConfigSpec.ConfigValue<String> SPEECH_LANGUAGE;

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
        SPEECH_LANGUAGE = BUILDER
                .comment("Language the AI writes its lines in, by name ('English', 'Brazilian Portuguese', ...).",
                        "Fixed rather than read off the owner's client because the written local lines are",
                        "English only: following the client would make the companion bilingual, switching",
                        "language between one line and the next. Blank falls back to English.")
                .define("speechLanguage", DEFAULT_SPEECH_LANGUAGE);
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
                .comment("Bell volume; also sets how far it carries, with 1.0 worth about 16 blocks")
                .defineInRange("bellVolume", 1.0D, 0.0D, 1.0D);
        SIGH_VOLUME = BUILDER
                .comment("Sigh volume; about 8 blocks")
                .defineInRange("sighVolume", 0.5D, 0.0D, 1.0D);
        BREATHING_VOLUME = BUILDER
                .comment("Breathing volume; about 3 blocks")
                .defineInRange("breathingVolume", 0.2D, 0.0D, 1.0D);
        WHISTLING_VOLUME = BUILDER
                .comment("Whistling volume; about 13 blocks")
                .defineInRange("whistlingVolume", 0.8D, 0.0D, 1.0D);
        HUMMING_VOLUME = BUILDER
                .comment("Humming volume; about 13 blocks")
                .defineInRange("hummingVolume", 0.8D, 0.0D, 1.0D);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    public static double followRange;
    public static String openrouterApiKey;
    public static String openrouterModel;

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
    public static float memoryGiftMoodScale = 4.0F;
    public static int memoryGiftCooldownTicks = 2 * TICKS_PER_SECOND;

    public static int speechCooldownTicks = 90 * TICKS_PER_SECOND;
    public static int biomeDwellTicks = 5 * TICKS_PER_SECOND;
    public static int biomeRevisitTicks = 30 * TICKS_PER_MINUTE;
    public static int structureRevisitTicks = 30 * TICKS_PER_MINUTE;
    public static int speechQuotaSize = 5;
    public static int speechQuotaHits = 2;
    public static int dialogueTimeoutTicks = 60 * TICKS_PER_SECOND;
    public static String speechLanguage = DEFAULT_SPEECH_LANGUAGE;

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
    public static float sighVolume = 0.5F;
    public static float breathingVolume = 0.2F;
    public static float whistlingVolume = 0.8F;
    public static float hummingVolume = 0.8F;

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
        openrouterApiKey = OPENROUTER_API_KEY.get();
        openrouterModel = OPENROUTER_MODEL.get();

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
        memoryGiftMoodScale = MEMORY_GIFT_MOOD_SCALE.get().floatValue();
        memoryGiftCooldownTicks = MEMORY_GIFT_COOLDOWN_SECONDS.get() * TICKS_PER_SECOND;

        speechCooldownTicks = SPEECH_COOLDOWN_SECONDS.get() * TICKS_PER_SECOND;
        biomeDwellTicks = BIOME_DWELL_SECONDS.get() * TICKS_PER_SECOND;
        biomeRevisitTicks = BIOME_REVISIT_MINUTES.get() * TICKS_PER_MINUTE;
        structureRevisitTicks = STRUCTURE_REVISIT_MINUTES.get() * TICKS_PER_MINUTE;
        speechQuotaSize = SPEECH_QUOTA_SIZE.get();
        speechQuotaHits = Math.min(SPEECH_QUOTA_HITS.get(), speechQuotaSize);
        dialogueTimeoutTicks = DIALOGUE_TIMEOUT_SECONDS.get() * TICKS_PER_SECOND;
        // A blank value is a config someone emptied rather than an instruction to write in no
        // language at all: the prompt needs a name to put in the sentence, so it gets the default.
        String language = SPEECH_LANGUAGE.get().trim();
        speechLanguage = language.isEmpty() ? DEFAULT_SPEECH_LANGUAGE : language;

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
    }
}
