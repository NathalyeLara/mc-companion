package com.aikostar.companion.command;

import com.aikostar.companion.Companion;
import com.aikostar.companion.Config;
import com.aikostar.companion.ai.MoodPrompt;
import com.aikostar.companion.ai.OpenRouterClient;
import com.aikostar.companion.ai.SpeechContext;
import com.aikostar.companion.ai.SpeechLanguage;
import com.aikostar.companion.ai.Tone;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.memory.MemoryEntry;
import com.aikostar.companion.memory.MemoryLog;
import com.aikostar.companion.memory.MemoryTriggers;
import com.aikostar.companion.memory.MemoryType;
import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;
import com.aikostar.companion.sound.IdleSoundGroup;
import com.aikostar.companion.sound.IdleSoundMood;
import com.aikostar.companion.speech.Acquaintance;
import com.aikostar.companion.speech.BiomeTrigger;
import com.aikostar.companion.speech.CompanionEventLog;
import com.aikostar.companion.speech.CompanionSpeech;
import com.aikostar.companion.speech.Dialogue;
import com.aikostar.companion.speech.LocalSpeech;
import com.aikostar.companion.speech.SpeechEvent;
import com.aikostar.companion.speech.SpeechEventType;
import com.aikostar.companion.speech.StructureTrigger;
import com.aikostar.companion.speech.VisitLog;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Registers the companion's commands: the OP-only debug tools — the mood, memory and speech
 * readouts, `/companion debug say <message>`, which drives one AI call by hand, and
 * `/companion say <pool>`, which forces one written line and costs nothing — plus
 * `/companion reply <n>`, which is not a debug tool and not for typing either.
 *
 * <p>There is deliberately no player-facing chat command. The companion speaks because the world
 * made it speak (see {@link CompanionSpeech}); typing at it was a scaffold, and it now lives under
 * `debug` purely as a way to test an API key or a model without hunting for a trigger. The player's
 * half of a conversation arrives through `reply`, which exists only as the target of a clicked chat
 * line.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CompanionCommand {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final double SEARCH_RANGE = 16.0D;
    /** Permission level of a server operator, required by the debug subcommands. */
    private static final int OP_PERMISSION_LEVEL = 2;

    @SubscribeEvent
    static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("companion")
                .then(Commands.literal("debug")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .then(Commands.literal("say")
                                .then(Commands.argument("message", StringArgumentType.greedyString())
                                        .executes(CompanionCommand::debugSay)))
                        .then(Commands.literal("sound")
                                .executes(CompanionCommand::debugSoundByMood)
                                .then(Commands.argument("group", StringArgumentType.word())
                                        .suggests(SOUND_GROUPS)
                                        .executes(CompanionCommand::debugSound)))
                        .then(Commands.literal("stare")
                                .executes(CompanionCommand::debugStare)))
                .then(Commands.literal("say")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .then(Commands.argument("pool", StringArgumentType.word())
                                .suggests(SPEECH_POOLS)
                                .executes(CompanionCommand::say)))
                .then(Commands.literal("reply")
                        .then(Commands.argument("option", IntegerArgumentType.integer())
                                .executes(CompanionCommand::reply)))
                .then(Commands.literal("mood")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .executes(CompanionCommand::mood)
                        .then(Commands.literal("set")
                                .then(Commands.argument("axis", StringArgumentType.word())
                                        .suggests(MOOD_AXES)
                                        .then(Commands.argument("value", FloatArgumentType.floatArg(
                                                        MoodState.MIN, MoodState.MAX))
                                                .executes(CompanionCommand::setMood)))))
                .then(Commands.literal("status")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .executes(CompanionCommand::mood))
                .then(Commands.literal("speech")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .executes(CompanionCommand::speech))
                .then(Commands.literal("prompt")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .executes(CompanionCommand::prompt))
                .then(Commands.literal("bind")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .executes(context -> bind(context, true)))
                .then(Commands.literal("unbind")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .executes(context -> bind(context, false)))
                .then(Commands.literal("remember")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .then(Commands.argument("type", StringArgumentType.word())
                                .suggests(MEMORY_TYPES)
                                .then(Commands.argument("weight", FloatArgumentType.floatArg(
                                                MemoryEntry.MIN_WEIGHT, MemoryEntry.MAX_WEIGHT))
                                        .executes(CompanionCommand::remember)))));
    }

    /** Tab-completion for the axis argument of `/companion mood set`. */
    private static final SuggestionProvider<CommandSourceStack> MOOD_AXES = (context, builder) -> {
        for (MoodAxis axis : MoodAxis.values()) {
            builder.suggest(axis.getKey());
        }
        return builder.buildFuture();
    };

    /** Tab-completion for the memory type argument of `/companion remember`. */
    private static final SuggestionProvider<CommandSourceStack> MEMORY_TYPES = (context, builder) -> {
        for (MemoryType type : MemoryType.values()) {
            builder.suggest(type.getKey());
        }
        return builder.buildFuture();
    };

    /** Tab-completion for the group argument of `/companion debug sound`. */
    private static final SuggestionProvider<CommandSourceStack> SOUND_GROUPS = (context, builder) -> {
        for (IdleSoundGroup group : IdleSoundGroup.values()) {
            builder.suggest(group.getKey());
        }
        return builder.buildFuture();
    };

    /** Tab-completion for the pool argument of `/companion say`. */
    private static final SuggestionProvider<CommandSourceStack> SPEECH_POOLS = (context, builder) -> {
        for (String pool : LocalSpeech.pools()) {
            builder.suggest(pool);
        }
        return builder.buildFuture();
    };

    /**
     * Forces one written line out of a named pool, bypassing every trigger and every gate.
     *
     * <p>The one way to hear a pool without setting up the situation that would produce it — and,
     * once Task 3 puts the lines in a datapack, the way to hear an edit: change the JSON, run
     * `/reload`, run this. It also makes the anti-repetition testable by hand, which nothing else
     * does: run it a dozen times and watch the lines not come back around.
     *
     * <p>Unlike `/companion debug say`, this spends nothing and touches no mood — it is the same
     * call the triggers will make, with the decision of when to make it taken by hand.
     */
    private static int say(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can make a companion speak."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        String pool = StringArgumentType.getString(context, "pool");
        if (!LocalSpeech.force(companion, pool)) {
            // The automatic path drops all of this in silence; a command the player typed has to
            // answer, or there is no way to tell an empty pool from an unbound companion.
            context.getSource().sendFailure(Component.literal(companion.getOwnerUUID() == null
                    ? "This companion has no owner to speak to — run /companion bind."
                    : "Nothing came out of pool '" + pool + "' — check the name and the server log."));
            return 0;
        }
        return 1;
    }

    /**
     * Exercises the whole speech route by hand: same prompt a real trigger builds, same parser,
     * with a typed message standing in for the cue. It is the only way to test an API key or a
     * new model without walking around hunting for a biome the companion has never seen.
     *
     * <p>Deliberately unlike the automatic path in two ways. Failures are printed instead of
     * swallowed — showing them is the entire point of the command — and the three parsed options
     * are dumped with their tones, so the phase-1 format can be eyeballed long before phase 2 puts
     * the options on screen. It touches neither the gates nor the mood.
     */
    private static int debugSay(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can talk to their companion."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        String world = SpeechContext.build(companion, reactedEvent(companion));
        if (world == null) {
            context.getSource().sendFailure(Component.literal(
                    "No owner near this companion — a real trigger would be dropped in silence."));
            return 0;
        }

        String message = StringArgumentType.getString(context, "message");
        String prompt = MoodPrompt.buildSpeech(companion.getMood(), world, SpeechLanguage.of(player),
                player.getGameProfile().getName());
        LOGGER.debug("Companion debug say prompt:\n{}", prompt);

        CommandSourceStack source = context.getSource();
        source.sendSuccess(() -> Component.literal("<You> " + message), false);

        // Back to the server thread: the answer arrives on one of the HttpClient's own threads,
        // which must never touch entity state or the chat.
        OpenRouterClient.speak(prompt, message).whenComplete((response, error) ->
                player.getServer().execute(() -> {
                    if (error != null) {
                        source.sendFailure(Component.literal("(" + OpenRouterClient.reason(error) + ")"));
                        return;
                    }
                    player.sendSystemMessage(CompanionSpeech.line(response.fala()));
                    for (Map.Entry<Tone, String> option : response.options().entrySet()) {
                        player.sendSystemMessage(Component.literal(
                                        " [" + option.getKey() + "] " + option.getValue())
                                .withStyle(ChatFormatting.DARK_GRAY));
                    }
                }));

        return 1;
    }

    /**
     * Plays one idle sound group at the nearest companion right now, past the roll, past the group
     * cooldown and past the {@code enableIdleSounds} switch.
     *
     * <p>It exists before the cadence does, on purpose. Without it, a wrong file path in
     * {@code sounds.json} would only surface minutes later as "the roll never seems to land", and
     * the two look nothing alike from the outside.
     *
     * <p>The volume is the one from the config, not 1.0: volume is also range here, so a command
     * that played every group at full blast would be testing something the game never does.
     */
    private static int debugSound(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can make a companion sound off."));
            return 0;
        }

        String key = StringArgumentType.getString(context, "group");
        IdleSoundGroup group = IdleSoundGroup.byKey(key);
        if (group == null) {
            StringBuilder groups = new StringBuilder();
            for (IdleSoundGroup known : IdleSoundGroup.values()) {
                groups.append(groups.length() == 0 ? "" : ", ").append(known.getKey());
            }
            context.getSource().sendFailure(Component.literal(
                    "Unknown sound group '" + key + "'. Try one of: " + groups));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        group.playAt(companion);
        return 1;
    }

    /**
     * Turns the stare readout on the action bar on and off.
     *
     * <p>The one occasion that cannot be inspected by a command that prints to the chat: reading the
     * chat means looking away from the companion, which is the exact thing being measured, so the
     * answer would always be "0/80". The action bar is the only surface that survives being stared
     * past — it says what the aim ray is hitting, how full the four second timer is, and how each
     * roll came out.
     */
    private static int debugStare(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can watch a companion."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        boolean on = companion.getStareSpeech().toggleDebug();
        context.getSource().sendSuccess(() -> Component.literal("Stare readout " + (on ? "on" : "off"))
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GRAY), false);
        return 1;
    }

    /**
     * Runs the real mood selection — the same {@link IdleSoundMood#select} the cadence calls, not a
     * copy of its rules — plays what comes out, and reports why that group won.
     *
     * <p>Ignores the coin and the group cooldown. A debug command that could silently decline to
     * answer would leave "the mood picked nothing" and "the group was still on cooldown"
     * indistinguishable, which is the one confusion this command exists to remove.
     *
     * <p>The reasoning is the point of the readout, not the sound. A sigh with no explanation only
     * says a sigh happened; the axis, its value and its deviation say which axis earned it and by
     * how much. A draw is called out for the same reason: without it, two runs in a row answering
     * differently reads as a bug rather than as the tie it is.
     */
    private static int debugSoundByMood(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can make a companion sound off."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        MoodState mood = companion.getMood();
        IdleSoundMood.Selection selection = IdleSoundMood.select(mood, companion.level().getRandom());
        selection.group().playAt(companion);

        CommandSourceStack source = context.getSource();
        String headline = selection.isNeutral()
                ? String.format("%s (neutral — no axis stood out by +%.0f over its baseline)",
                        selection.group().getKey(), Config.idleSoundMoodThresholdDeviation)
                : String.format("%s <- %s %.2f (baseline %.0f, deviation %+.2f)",
                        selection.group().getKey(), selection.axis().getKey(),
                        mood.get(selection.axis()), selection.axis().getBaseline(), selection.deviation());
        source.sendSuccess(() -> Component.literal(headline).withStyle(ChatFormatting.GOLD), false);

        if (!selection.tied().isEmpty()) {
            StringBuilder axes = new StringBuilder();
            for (MoodAxis axis : selection.tied()) {
                axes.append(axes.length() == 0 ? "" : ", ").append(axis.getKey());
            }
            String tie = "tie between " + axes + " — drawn, so runs differ";
            source.sendSuccess(() -> Component.literal(tie).withStyle(ChatFormatting.GRAY), false);
        }

        return 1;
    }

    /**
     * The other end of a clicked option. Not meant to be typed: the number it takes is the position
     * of the option in a shuffled list only the server knows the meaning of, so typing one by hand
     * is guessing at a lottery ticket. It carries no {@code requires} because the click has to work
     * for an ordinary player, which is precisely why it does its own checking.
     *
     * <p>The command runs as whoever clicked it, and a chat line is visible to nobody but its owner
     * only until they screenshot it or read it out loud. {@link #findAnsweringCompanion} is where
     * that is settled: it only ever looks at companions belonging to the caller, so another player
     * running this by hand finds no dialogue and moves nothing.
     *
     * <p>Every way of failing lands in the same place. A number with no option behind it, a dialogue
     * already answered, one that timed out, a companion that wandered off, someone else's line
     * entirely — all of them get "that moment has already passed" instead of a command error,
     * because from the player's side they are all the same event: they clicked and it was too late.
     */
    private static int reply(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            // Nothing clicked a chat line here — a console or a command block did.
            return 0;
        }

        int displayed = IntegerArgumentType.getInteger(context, "option");
        CompanionEntity companion = findAnsweringCompanion(player);
        Dialogue dialogue = companion == null ? null : companion.getDialogue();
        Dialogue.Option option = dialogue == null ? null : dialogue.option(displayed);
        if (option == null) {
            player.sendSystemMessage(CompanionSpeech.expired());
            return 0;
        }

        // Off the table before anything else: the reply call is what answers it now, and a second
        // click on the same line must not open a second one.
        companion.setDialogue(null);

        LOGGER.info("Companion dialogue answered by {}: [{}] {} ({})",
                player.getGameProfile().getName(), displayed, option.text(), option.tone());
        player.sendSystemMessage(Component.literal("<You> " + option.text()));
        CompanionSpeech.react(companion, player, dialogue, option);
        return 1;
    }

    /**
     * The companion whose open dialogue this player is answering: their own, nearest first.
     *
     * <p>Ownership is part of the search rather than a check afterwards, so a player clicking a line
     * that was never theirs simply finds nothing. A dialogue past its deadline counts as no dialogue
     * at all, which is what turns a late click into "that moment has already passed" — the options
     * stay in the chat log forever, so clicking a stale one is normal, not a mistake. Range is the
     * same one the debug commands use —
     * the companion follows its owner around, and one that has drifted further than that has taken
     * the moment with it.
     */
    private static CompanionEntity findAnsweringCompanion(ServerPlayer player) {
        List<CompanionEntity> candidates = player.level().getEntitiesOfClass(
                CompanionEntity.class, player.getBoundingBox().inflate(SEARCH_RANGE),
                companion -> companion.hasOpenDialogue()
                        && player.getUUID().equals(companion.getOwnerUUID()));

        return candidates.stream()
                .min(Comparator.comparingDouble(player::distanceToSqr))
                .orElse(null);
    }

    /**
     * What the companion is taken to be reacting to right now: the newest thing in its event log,
     * or a stand-in when nothing has happened yet, so the debug commands work anywhere.
     */
    private static SpeechEvent reactedEvent(CompanionEntity companion) {
        List<SpeechEvent> recent = companion.getEventLog().recent(1);
        return recent.isEmpty()
                ? new SpeechEvent(SpeechEventType.PRESENTE, "are just standing around with your owner,"
                        + " with nothing in particular happening", "nada", companion.level().getGameTime())
                : recent.get(0);
    }

    /**
     * Debug stand-in for the activation mechanic: makes the caller the owner of the nearest
     * companion, or drops that bond. Every memory trigger keys off the owner, so nothing fires
     * until a companion is bound.
     */
    private static int bind(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context, boolean bind) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can bind a companion."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        companion.setOwner(bind ? player.getUUID() : null);
        context.getSource().sendSuccess(() -> Component.literal(bind
                ? "Companion bound to " + player.getGameProfile().getName() + "."
                : "Companion unbound."), false);
        return 1;
    }

    /** Debug readout: dumps the 13 mood axes (and, later, the active memories) into the chat. */
    private static int mood(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can inspect a companion."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        CommandSourceStack source = context.getSource();
        MoodState mood = companion.getMood();

        source.sendSuccess(() -> Component.literal("--- Companion mood ---").withStyle(ChatFormatting.GOLD), false);

        boolean owned = player.getUUID().equals(companion.getOwnerUUID());
        String ownerLine = companion.getOwnerUUID() == null
                ? "owner: none (memory triggers are off — run /companion bind)"
                : "owner: " + (owned ? "you" : companion.getOwnerUUID().toString());
        source.sendSuccess(() -> Component.literal(ownerLine)
                .withStyle(owned ? ChatFormatting.GRAY : ChatFormatting.RED), false);
        for (MoodAxis axis : MoodAxis.values()) {
            String line = String.format("%-13s %6.2f", axis.getKey(), mood.get(axis));
            source.sendSuccess(() -> Component.literal(line).withStyle(ChatFormatting.GRAY), false);
        }

        // The latch behind the distant lines, printed under the axes because it is read off one of
        // them: without it there is no telling a companion that never bonded from one that drifted.
        boolean met = companion.getAcquaintance().hasMet();
        String acquaintance = String.format("met: %s (relacao %.2f, point %.2f)",
                met ? "yes" : "not yet", mood.get(MoodAxis.RELACAO), Acquaintance.point());
        source.sendSuccess(() -> Component.literal(acquaintance)
                .withStyle(met ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY), false);

        // The other latch, next to it: whether the opening line has been spent. Both are once-ever
        // and persisted, and neither can be told from the outside by watching the companion.
        boolean greeted = companion.getFirstMeeting().hasGreeted();
        String greeting = "first meeting: " + (greeted ? "already said" : "still owed");
        source.sendSuccess(() -> Component.literal(greeting)
                .withStyle(greeted ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY), false);

        MemoryTriggers triggers = companion.getMemoryTriggers();
        String timers = String.format("convivencia %.1f/%.1f min | abandono %.1f/%.1f min",
                triggers.getCompanionshipTicks() / 1200.0F, Config.memoryCompanionshipTicks / 1200.0F,
                triggers.getAbsenceTicks() / 1200.0F, Config.memoryAbsenceTicks / 1200.0F);
        source.sendSuccess(() -> Component.literal(timers).withStyle(ChatFormatting.DARK_GRAY), false);

        MemoryLog memories = companion.getMemories();
        source.sendSuccess(() -> Component.literal("--- Memories (" + memories.size() + ") ---")
                .withStyle(ChatFormatting.GOLD), false);
        if (memories.isEmpty()) {
            source.sendSuccess(() -> Component.literal("(none)").withStyle(ChatFormatting.DARK_GRAY), false);
        } else {
            long now = companion.level().getGameTime();
            for (MemoryEntry entry : memories.getEntries()) {
                long ageMinutes = Math.max(0L, (now - entry.getTimestamp()) / 1200L);
                String line = String.format("%-12s %+6.2f / %+.2f  %dmin ago%s",
                        entry.getType().getKey(), entry.getWeight(), entry.getInitialWeight(),
                        ageMinutes, entry.isPermanent() ? " [permanent]" : "");
                source.sendSuccess(() -> Component.literal(line).withStyle(ChatFormatting.GRAY), false);
            }
        }

        return 1;
    }

    /**
     * Debug readout for the reactive speech system: the gates a trigger has to pass, the state of
     * the quota bag, what the place triggers are looking at right now, and everything already
     * spoken about.
     *
     * <p>Phase 1 does not deliver the line to the chat yet, so this is the only way to see whether
     * walking into a village actually registered — and it is what makes the NBT round-trip
     * testable: read it, save and quit, come back, read it again.
     */
    private static int speech(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can inspect a companion."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        CommandSourceStack source = context.getSource();
        CompanionEventLog log = companion.getEventLog();
        long now = companion.level().getGameTime();

        source.sendSuccess(() -> Component.literal("--- Companion speech ---").withStyle(ChatFormatting.GOLD), false);

        boolean canSpeak = log.canSpeak();
        source.sendSuccess(() -> Component.literal("gate: owner near " + (canSpeak ? "yes" : "NO")
                        + " | call in flight " + (log.isPendingCall() ? "YES" : "no"))
                .withStyle(canSpeak && !log.isPendingCall() ? ChatFormatting.GRAY : ChatFormatting.RED), false);

        String cooldown = log.getLastSpeechTime() == CompanionEventLog.NEVER_SPOKE
                ? "cooldown: never spoke"
                : String.format("cooldown: %.1f/%.1f s left",
                        Math.max(0L, Config.speechCooldownTicks - (now - log.getLastSpeechTime())) / 20.0F,
                        Config.speechCooldownTicks / 20.0F);
        source.sendSuccess(() -> Component.literal(cooldown).withStyle(ChatFormatting.GRAY), false);

        // Shown in draw order, so "consume 3 tokens, quit, come back" is verifiable by eye.
        List<Boolean> tokens = log.getQuota().remaining();
        StringBuilder bag = new StringBuilder("quota bag: ");
        if (tokens.isEmpty()) {
            bag.append("(empty — reshuffles on the next draw)");
        } else {
            for (Boolean token : tokens) {
                bag.append(token ? 'F' : '.');
            }
            bag.append("   (F = speaks, . = silence)");
        }
        source.sendSuccess(() -> Component.literal(bag.toString()).withStyle(ChatFormatting.GRAY), false);

        BiomeTrigger biomes = companion.getBiomeTrigger();
        String biomeLine = String.format("biome: %s  dwell %.1f/%.1f s",
                biomes.getCurrentBiome() == null ? "(unknown)" : biomes.getCurrentBiome(),
                biomes.getDwellTicks() / 20.0F, Config.biomeDwellTicks / 20.0F);
        source.sendSuccess(() -> Component.literal(biomeLine).withStyle(ChatFormatting.GRAY), false);

        StructureTrigger structures = companion.getStructureTrigger();
        String structureLine = "structure: " + (structures.getCurrentStructure() == null
                ? "(none — out in the open)"
                : structures.getCurrentStructure().toString());
        source.sendSuccess(() -> Component.literal(structureLine).withStyle(ChatFormatting.GRAY), false);

        sendVisits(source, "Biomes spoken about", biomes.getVisited(), Config.biomeRevisitTicks, now);
        sendVisits(source, "Structures spoken about", structures.getVisited(), Config.structureRevisitTicks, now);

        source.sendSuccess(() -> Component.literal("--- Recent events (" + log.size() + ", not saved) ---")
                .withStyle(ChatFormatting.GOLD), false);
        if (log.isEmpty()) {
            source.sendSuccess(() -> Component.literal("(none)").withStyle(ChatFormatting.DARK_GRAY), false);
        } else {
            for (SpeechEvent event : log.recent(CompanionEventLog.MAX_ENTRIES)) {
                String line = String.format("%-10s %ds ago  %s",
                        event.type().getKey(), Math.max(0L, now - event.timestamp()) / 20L, event.shortLabel());
                source.sendSuccess(() -> Component.literal(line).withStyle(ChatFormatting.GRAY), false);
            }
        }

        return 1;
    }

    /**
     * Debug readout: the exact system prompt the companion would be given right now, context block
     * and all, without spending an API call on it.
     *
     * <p>Reacted to the newest event in the log, or to a stand-in when nothing has happened yet, so
     * the world context can be inspected anywhere — walk into a cave, run this, and read back what
     * the model would see.
     */
    private static int prompt(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can inspect a companion."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        String world = SpeechContext.build(companion, reactedEvent(companion));
        if (world == null) {
            context.getSource().sendFailure(Component.literal(
                    "No owner near this companion — a real trigger would be dropped in silence."));
            return 0;
        }

        CommandSourceStack source = context.getSource();
        source.sendSuccess(() -> Component.literal("--- System prompt ---").withStyle(ChatFormatting.GOLD), false);
        String prompt = MoodPrompt.buildSpeech(companion.getMood(), world, SpeechLanguage.of(player),
                player.getGameProfile().getName());
        for (String line : prompt.split("\n")) {
            source.sendSuccess(() -> Component.literal(line.isEmpty() ? " " : line)
                    .withStyle(ChatFormatting.GRAY), false);
        }
        return 1;
    }

    /** One visit log, each place with how long ago it was mentioned and whether it is due again. */
    private static void sendVisits(CommandSourceStack source, String title, VisitLog visited,
                                   int revisitTicks, long now) {
        source.sendSuccess(() -> Component.literal("--- " + title + " (" + visited.size() + ") ---")
                .withStyle(ChatFormatting.GOLD), false);
        if (visited.size() == 0) {
            source.sendSuccess(() -> Component.literal("(none)").withStyle(ChatFormatting.DARK_GRAY), false);
            return;
        }

        for (Map.Entry<ResourceLocation, Long> entry : visited.entries().entrySet()) {
            boolean due = visited.isDue(entry.getKey(), now, revisitTicks);
            String line = String.format("%s  %.1f min ago%s",
                    entry.getKey(), Math.max(0L, now - entry.getValue()) / 1200.0F, due ? "  [due again]" : "");
            source.sendSuccess(() -> Component.literal(line)
                    .withStyle(due ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY), false);
        }
    }

    /**
     * Debug helper: forces one axis to a value, so the behaviour goals can be exercised before
     * the triggers that would raise those axes on their own exist. Decay starts pulling the
     * value back towards its baseline on the very next tick.
     */
    private static int setMood(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can inspect a companion."));
            return 0;
        }

        MoodAxis axis = MoodAxis.byKey(StringArgumentType.getString(context, "axis"));
        if (axis == null) {
            context.getSource().sendFailure(Component.literal("Unknown mood axis."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        float value = FloatArgumentType.getFloat(context, "value");
        companion.getMood().set(axis, value);
        context.getSource().sendSuccess(() -> Component.literal(
                String.format("%s set to %.2f.", axis.getKey(), value)), false);
        return 1;
    }

    /**
     * Debug helper: plants a memory by hand, so the log can be exercised before the real
     * triggers exist.
     */
    private static int remember(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can inspect a companion."));
            return 0;
        }

        MemoryType type = MemoryType.byKey(StringArgumentType.getString(context, "type"));
        if (type == null) {
            context.getSource().sendFailure(Component.literal("Unknown memory type."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        float weight = FloatArgumentType.getFloat(context, "weight");
        if (weight == 0.0F) {
            context.getSource().sendFailure(Component.literal("A weight of 0 would leave no trace."));
            return 0;
        }

        companion.getMemoryTriggers().record(type, weight);
        context.getSource().sendSuccess(() -> Component.literal(
                String.format("Remembered %s (%+.2f).", type.getKey(), weight)), false);
        return 1;
    }

    /**
     * The companion this player should be talking to: their own if one is in range, otherwise
     * the closest ownerless/foreign one. Null when nothing is nearby.
     */
    private static CompanionEntity findCompanion(ServerPlayer player) {
        List<CompanionEntity> nearby = player.level().getEntitiesOfClass(
                CompanionEntity.class, player.getBoundingBox().inflate(SEARCH_RANGE));

        return nearby.stream()
                .min(Comparator
                        .comparing((CompanionEntity c) -> !player.getUUID().equals(c.getOwnerUUID()))
                        .thenComparingDouble(player::distanceToSqr))
                .orElse(null);
    }
}
