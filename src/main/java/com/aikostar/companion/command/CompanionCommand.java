package com.aikostar.companion.command;

import com.aikostar.companion.Companion;
import com.aikostar.companion.Config;
import com.aikostar.companion.credentials.CredentialStore;
import com.aikostar.companion.ai.BodyPrompt;
import com.aikostar.companion.ai.MoodPrompt;
import com.aikostar.companion.ai.OpenRouterClient;
import com.aikostar.companion.ai.SpeechContext;
import com.aikostar.companion.bond.Bond;
import com.aikostar.companion.bond.BondTier;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.memory.MemoryEntry;
import com.aikostar.companion.memory.MemoryLog;
import com.aikostar.companion.memory.MemoryTriggers;
import com.aikostar.companion.memory.MemoryType;
import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;
import com.aikostar.companion.personality.Personality;
import com.aikostar.companion.personality.PersonalityPools;
import com.aikostar.companion.personality.PersonalityStore;
import com.aikostar.companion.preference.PreferenceLog;
import com.aikostar.companion.qna.QnaChains;
import com.aikostar.companion.qna.QnaEffect;
import com.aikostar.companion.qna.QnaEffects;
import com.aikostar.companion.qna.QnaQuestion;
import com.aikostar.companion.qna.QnaResponse;
import com.aikostar.companion.satiety.SatietyStage;
import com.aikostar.companion.satiety.SatietyState;
import com.aikostar.companion.sound.IdleSoundGroup;
import com.aikostar.companion.sound.IdleSoundMood;
import com.aikostar.companion.speech.Acquaintance;
import com.aikostar.companion.speech.AttackSpeech;
import com.aikostar.companion.speech.BiomeTrigger;
import com.aikostar.companion.speech.CompanionEventLog;
import com.aikostar.companion.speech.CompanionSpeech;
import com.aikostar.companion.speech.GiftPacing;
import com.aikostar.companion.speech.IdleChatter;
import com.aikostar.companion.speech.LocalSpeech;
import com.aikostar.companion.speech.RecentLines;
import com.aikostar.companion.speech.SpeechEvent;
import com.aikostar.companion.speech.SpeechEventType;
import com.aikostar.companion.speech.SpeechMood;
import com.aikostar.companion.speech.SpeechPools;
import com.aikostar.companion.speech.StareSpeech;
import com.aikostar.companion.speech.StructureTrigger;
import com.aikostar.companion.speech.VisitLog;
import com.aikostar.companion.speech.WeaponSpeech;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Registers the companion's commands, all of them OP-only debug tools: the mood, memory and speech
 * readouts, `/companion debug say <message>`, which drives one AI call by hand, and
 * `/companion say <pool>`, which forces one written line and costs nothing.
 *
 * <p>There is deliberately no player-facing command at all. The companion speaks because the world
 * made it speak (see {@link CompanionSpeech}), and the player answers it by typing into the chat
 * like a person (see {@link com.aikostar.companion.speech.DialogueChat}). Typing <em>at</em> it was
 * a scaffold, and it now lives under `debug` purely as a way to test an API key or a model without
 * hunting for a trigger.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CompanionCommand {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final double SEARCH_RANGE = 16.0D;
    /** Permission level of a server operator, required by the debug subcommands. */
    private static final int OP_PERMISSION_LEVEL = 2;

    /** How much of a held-back line the speech readout prints before cutting it short. */
    private static final int HELD_LINE_LENGTH = 24;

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
                                .executes(CompanionCommand::debugStare))
                        .then(Commands.literal("crouch")
                                .executes(CompanionCommand::debugCrouch))
                        .then(Commands.literal("hitkill")
                                .executes(CompanionCommand::debugHitKill))
                        .then(Commands.literal("swing")
                                .executes(CompanionCommand::debugSwing))
                        .then(Commands.literal("performance")
                                .executes(CompanionCommand::debugPerformance))
                        .then(Commands.literal("hold")
                                .executes(CompanionCommand::debugHold)))
                .then(Commands.literal("say")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .then(Commands.argument("pool", StringArgumentType.word())
                                .suggests(SPEECH_POOLS)
                                .executes(CompanionCommand::say)))
                .then(Commands.literal("mood")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .executes(CompanionCommand::mood)
                        .then(Commands.literal("set")
                                .then(Commands.argument("axis", StringArgumentType.word())
                                        .suggests(MOOD_AXES)
                                        .then(Commands.argument("value", FloatArgumentType.floatArg(
                                                        MoodState.MIN, MoodState.MAX))
                                                .executes(CompanionCommand::setMood)))))
                .then(Commands.literal("bond")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .executes(CompanionCommand::bond)
                        .then(Commands.literal("set")
                                .then(Commands.argument("value", IntegerArgumentType.integer())
                                        .executes(CompanionCommand::setBond)))
                        .then(Commands.literal("add")
                                .then(Commands.argument("value", IntegerArgumentType.integer())
                                        .executes(CompanionCommand::addBond))))
                .then(Commands.literal("personality")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(CompanionCommand::personality)
                                .then(Commands.argument("type", StringArgumentType.word())
                                        .suggests(PERSONALITIES)
                                        .executes(CompanionCommand::setPersonality))))
                .then(Commands.literal("qna")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .then(Commands.literal("reset")
                                .executes(CompanionCommand::resetQna))
                        .then(Commands.argument("question", StringArgumentType.word())
                                .suggests(QNA_QUESTIONS)
                                .executes(CompanionCommand::qna)))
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

    /**
     * Reads back the bond of whoever ran the command, with the tier it falls in.
     *
     * <p>The bond belongs to the player, not to the companion, so none of the three bond
     * subcommands need the Jester anywhere near — which is the point: the number outlives the
     * entity, and the screen has to be able to show it with the Jester in an unloaded chunk.
     */
    private static int bond(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players have a bond."));
            return 0;
        }

        reportBond(context.getSource(), player);
        return 1;
    }

    /**
     * Forces the bond to an exact value, clamped to 0..{@link Bond#MAX}.
     *
     * <p>The only way to hear the MAX tier without the 25 hours of play that earn it, and the only
     * way to hear LOW a second time — {@link Bond#add} refuses to go down, this does not.
     */
    private static int setBond(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players have a bond."));
            return 0;
        }

        Bond.set(player, IntegerArgumentType.getInteger(context, "value"));
        reportBond(context.getSource(), player);
        return 1;
    }

    /**
     * Adds to the bond, the same call every gain source makes.
     *
     * <p>A negative amount is refused out loud rather than swallowed: the bond never falls, and a
     * silent no-op here would read as a bug in the command instead of as the rule it is.
     */
    private static int addBond(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players have a bond."));
            return 0;
        }

        int delta = IntegerArgumentType.getInteger(context, "value");
        if (delta <= 0) {
            context.getSource().sendFailure(Component.literal(
                    "Bond never goes down - use `/companion bond set` to lower it."));
            return 0;
        }

        Bond.add(player, delta);
        reportBond(context.getSource(), player);
        return 1;
    }

    /** Prints `bond <n> / 1000 - <tier>`, the readout all three bond subcommands end on. */
    private static void reportBond(CommandSourceStack source, ServerPlayer player) {
        int value = Bond.get(player);
        BondTier tier = BondTier.of(value);
        String line = "bond " + value + " / " + Bond.MAX + " - " + tier.name();
        source.sendSuccess(() -> Component.literal(line).withStyle(ChatFormatting.GOLD), false);
    }

    /** Tab-completion for the axis argument of `/companion mood set`. */
    private static final SuggestionProvider<CommandSourceStack> MOOD_AXES = (context, builder) -> {
        for (MoodAxis axis : MoodAxis.values()) {
            builder.suggest(axis.getKey());
        }
        return builder.buildFuture();
    };

    /** Tab-completion for the type argument of `/companion personality`. */
    private static final SuggestionProvider<CommandSourceStack> PERSONALITIES = (context, builder) -> {
        for (Personality personality : Personality.values()) {
            builder.suggest(personality.id());
        }
        return builder.buildFuture();
    };

    /** `/companion personality <player>`: the personality of that player's Jester. */
    private static int personality(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(context, "player");
        Personality personality = PersonalityStore.get(target.serverLevel(), target.getUUID());
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.companion.personality.current", target.getDisplayName(),
                Component.translatable(personality.nameKey()), personality.id()), false);
        return 1;
    }

    /** `/companion personality <player> <type>`: changes the personality of that player's Jester. */
    private static int setPersonality(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(context, "player");
        String type = StringArgumentType.getString(context, "type");
        Personality personality = Personality.parse(type);
        if (personality == null) {
            context.getSource().sendFailure(Component.translatable(
                    "command.companion.personality.unknown", type));
            return 0;
        }

        PersonalityStore.set(target.serverLevel(), target.getUUID(), personality);
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.companion.personality.set", target.getDisplayName(),
                Component.translatable(personality.nameKey()), personality.id()), true);
        // Allowed anyway, so lines can be heard while they are being written — but said out loud.
        if (!PersonalityPools.isComplete(personality)) {
            int missing = PersonalityPools.missingLoaded(personality).size();
            context.getSource().sendSuccess(() -> Component.translatable(
                    "command.companion.personality.incomplete",
                    Component.translatable(personality.nameKey()), missing)
                    .withStyle(ChatFormatting.YELLOW), false);
        }
        return 1;
    }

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

    /** Tab-completion for the question argument of `/companion qna`. */
    private static final SuggestionProvider<CommandSourceStack> QNA_QUESTIONS = (context, builder) -> {
        for (QnaQuestion question : QnaQuestion.values()) {
            builder.suggest(question.getId());
        }
        return builder.buildFuture();
    };

    /**
     * Asks the companion one of the menu's questions, exactly as the screen will.
     *
     * <p>Same resolution, same chain advance, same line out of the same delivery — the screen of a
     * later task only replaces who types this. Which makes the whole Q&A system testable before any
     * interface exists, and stays useful afterwards: it is the only way to walk a sixteen-line chain
     * without sixteen trips through a menu.
     */
    private static int qna(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can ask a question."));
            return 0;
        }

        String id = StringArgumentType.getString(context, "question");
        QnaQuestion question = QnaQuestion.byId(id);
        if (question == null) {
            context.getSource().sendFailure(Component.literal("No such question: '" + id + "'"));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        int bond = Bond.get(player);
        // Read before resolving, since resolving is what advances it. The readout is the only way
        // to see which of the two halves of the rule answered: the bond tier only speaks at index
        // 0, and every index after it walks the chain, which is bond-independent on purpose.
        int index = QnaChains.peek(player, question, companion.level().getGameTime());

        QnaResponse response = QnaResponse.resolve(companion, player, question, bond);
        if (response == null) {
            // The automatic path drops this in silence; a command the player typed has to answer,
            // or a missing datapack file looks exactly like a question with nothing to say.
            context.getSource().sendFailure(Component.literal(
                    "Nothing came out of '" + id + "' - check data/companion/qna and the server log."));
            return 0;
        }

        if (!LocalSpeech.say(companion, response.line(), player)) {
            context.getSource().sendFailure(Component.literal("The line could not be delivered."));
            return 0;
        }

        if (response.givesBond()) {
            Bond.add(player, QnaResponse.QUESTION_GAIN);
        }

        // Depois da fala, e nao no lugar dela: o efeito acompanha a resposta, e vale em qualquer
        // ponto da corrente. Este e o mesmo ponto de engate que a tela vai usar.
        boolean changed = QnaEffects.apply(companion, player, question.getEffect(), response,
                BondTier.of(bond));
        if (question.getEffect() != QnaEffect.NONE) {
            String outcome = changed ? "applied" : "already in that state";
            context.getSource().sendSuccess(
                    () -> Component.literal("effect " + question.getEffect().name() + ": " + outcome)
                            .withStyle(ChatFormatting.DARK_GRAY), false);
        }

        // Sem o "no bond" a leitura mentiria nas tres ordens, que respondem pelo tier e nao pagam.
        String gain = response.givesBond() ? " (+" + QnaResponse.QUESTION_GAIN + " bond)" : " (no bond)";
        String source = response.first()
                ? "tier " + BondTier.of(bond).name() + gain
                : "chain index " + index;
        context.getSource().sendSuccess(
                () -> Component.literal("bond " + bond + " - " + source).withStyle(ChatFormatting.DARK_GRAY),
                false);
        return 1;
    }

    /**
     * Puts every question back to index 0 for the player who ran it.
     *
     * <p>What makes the bond tiers testable by hand. Only index 0 consults the tier, so without
     * this, checking that `bond set 900` changed the answer means waiting out the five minute
     * reset between every attempt.
     */
    private static int resetQna(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players have question chains."));
            return 0;
        }

        QnaChains.reset(player);
        context.getSource().sendSuccess(
                () -> Component.literal("Every question is back to index 0.").withStyle(ChatFormatting.GOLD), false);
        return 1;
    }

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
     * once the lines live in a datapack, the way to hear an edit: change the JSON, run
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
     * <p>Deliberately unlike the automatic path in one way: failures are printed instead of
     * swallowed, which is the entire point of the command. It touches neither the gates nor the
     * mood, and opens no dialogue — the line comes out and nothing waits on an answer, so testing a
     * key cannot leave a companion holding a conversation nobody started.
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
        // The owner's language off the store, exactly like a real trigger: a debug call that picked
        // its language any other way would be testing a prompt the mod never actually sends.
        String prompt = MoodPrompt.buildSpeech(companion.getMood(), companion.getPersonality(),
                Bond.tier(player), BodyPrompt.build(companion),
                world, CredentialStore.get(player.getUUID()).speechLanguage());
        LOGGER.debug("Companion debug say prompt:\n{}", prompt);

        CommandSourceStack source = context.getSource();
        source.sendSuccess(() -> CompanionSpeech.answer(player.getGameProfile().getName(), message),
                false);

        // Back to the server thread: the answer arrives on one of the HttpClient's own threads,
        // which must never touch entity state or the chat.
        OpenRouterClient.speak(prompt, message, player.getUUID()).whenComplete((fala, error) ->
                player.getServer().execute(() -> {
                    if (error != null) {
                        source.sendFailure(Component.literal("(" + OpenRouterClient.reason(error) + ")"));
                        return;
                    }
                    player.sendSystemMessage(CompanionSpeech.line(fala));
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
     * Segura a pose de crouch para conferir os valores de membro sem depender de um export do
     * Blockbench. Alterna: rodar de novo devolve o companion para idle/walk.
     */
    private static int debugCrouch(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can pose a companion."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        boolean on = companion.toggleCrouchPose();
        context.getSource().sendSuccess(() -> Component.literal("Crouch pose " + (on ? "on" : "off"))
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GRAY), false);
        return 1;
    }

    /**
     * Toca a animacao de hitkill uma vez, para conferir o export do Blockbench sem depender de um
     * combate de verdade. Nao alterna: cada execucao redispara do inicio.
     */
    private static int debugHitKill(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can pose a companion."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        companion.playHitKill();
        context.getSource().sendSuccess(() -> Component.literal("Hitkill animation triggered")
                .withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    /** Toca o swing uma vez, pelo mesmo caminho do combate: martelo na mao e trava de acao inclusos. */
    private static int debugSwing(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can pose a companion."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        companion.playSwing();
        context.getSource().sendSuccess(() -> Component.literal("Swing animation triggered")
                .withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    /**
     * Toca a performance uma vez. Nao alterna: cada execucao redispara do inicio.
     *
     * <p>Fora daqui ela sai pelo "Faz algo legal" do Q&amp;A, do bond MID para cima.
     */
    private static int debugPerformance(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can pose a companion."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        companion.playPerformance();
        context.getSource().sendSuccess(() -> Component.literal("Performance animation triggered")
                .withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    /**
     * Segura a pose de hold com a mao vazia, para conferir os 20 graus do braco sem ter que dar um
     * item ao Jester primeiro. Alterna, como o crouch.
     *
     * <p>Nao passa por cima das animacoes: com a pose presa, disparar swing, hitkill, golpe pesado,
     * performance ou sentar continua tirando o braco de cena — que e justamente o que este comando
     * serve para conferir.
     */
    private static int debugHold(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can pose a companion."));
            return 0;
        }

        CompanionEntity companion = findCompanion(player);
        if (companion == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        boolean on = companion.toggleHoldPose();
        context.getSource().sendSuccess(() -> Component.literal("Hold pose " + (on ? "on" : "off"))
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

        sendSatiety(source, companion);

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
                String line = String.format("%-12s %+6.2f / %+.2f  %dmin ago%s%s",
                        entry.getType().getKey(), entry.getWeight(), entry.getInitialWeight(),
                        ageMinutes, entry.isPermanent() ? " [permanent]" : "",
                        healing(entry));
                source.sendSuccess(() -> Component.literal(line).withStyle(ChatFormatting.GRAY), false);
            }
        }

        return 1;
    }

    /**
     * How far along a memory is at giving the relationship back, or "" for the kinds that never
     * took any. Without it the readout shows a grudge shrinking with no sign of where the
     * relationship it cost has got to, which is the half of the mechanic that is invisible in game.
     */
    private static String healing(MemoryEntry entry) {
        if (entry.getRelationDebt() == 0.0F) {
            return "";
        }
        return String.format("  [relacao %+.2f of %+.2f back]",
                -entry.getHealed(), -entry.getRelationDebt());
    }

    /**
     * The satiety line of the readout: where the meter is, which stage that puts him in, and how
     * long the current stage still has to run. Without the countdown there is no way to watch the
     * drop rate other than a stopwatch.
     */
    private static void sendSatiety(CommandSourceStack source, CompanionEntity companion) {
        SatietyState satiety = companion.getSatiety();
        float value = satiety.get();
        SatietyStage stage = satiety.stage();

        // Where the meter has to fall to for the stage to change, and 0 once there is no stage left.
        float next = switch (stage) {
            case SACIADO -> Config.satietyHungryThreshold;
            case COM_FOME -> Config.satietyStarvingThreshold;
            case FAMINTO -> SatietyState.MIN;
        };

        float perMinute = Config.satietyDropPerTick * 1200.0F;
        String countdown = perMinute <= 0.0F
                ? "hunger off"
                : String.format("%.1f min to %.0f", (value - next) / perMinute, next);
        String line = String.format("satiety %6.2f  %-8s (%s)", value, stage.getLabel(), countdown);
        source.sendSuccess(() -> Component.literal(line).withStyle(ChatFormatting.GRAY), false);

        long lastMeal = satiety.getLastMealTime();
        String meal = lastMeal == SatietyState.NEVER_ATE
                ? "last meal: never"
                : String.format("last meal: %.1f min ago",
                        Math.max(0L, companion.level().getGameTime() - lastMeal) / 1200.0F);
        source.sendSuccess(() -> Component.literal(meal).withStyle(ChatFormatting.DARK_GRAY), false);

        // Which axes hunger is currently holding up, and at what. Without this, an irritation that
        // stops falling and one that is being pushed look identical from the outside.
        String floors = switch (stage) {
            case SACIADO -> "mood floors: none";
            case COM_FOME -> String.format("mood floors: irritacao >= %.0f",
                    Config.satietyIrritationFloorHungry);
            case FAMINTO -> String.format("mood floors: irritacao >= %.0f, tristeza >= %.0f",
                    Config.satietyIrritationFloorStarving, Config.satietySadnessFloorStarving);
        };
        source.sendSuccess(() -> Component.literal(floors)
                .withStyle(stage.isHungry() ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY), false);

        sendPreferences(source, companion);
    }

    /**
     * The preference log: every item with its weight, heaviest first, marking the one past the
     * threshold and how long since each was last eaten.
     *
     * <p>This readout is the whole visible surface of the preference system until the lines that
     * read it exist, and the only honest way to calibrate numbers whose sums have to come out right
     * in two directions at once is to watch them move over hours of play.
     */
    private static void sendPreferences(CommandSourceStack source, CompanionEntity companion) {
        PreferenceLog preferences = companion.getPreferences();
        source.sendSuccess(() -> Component.literal("--- Food preferences (" + preferences.size()
                + "/" + PreferenceLog.MAX_ITEMS + ") ---").withStyle(ChatFormatting.GOLD), false);

        if (preferences.isEmpty()) {
            source.sendSuccess(() -> Component.literal("(nothing eaten yet)")
                    .withStyle(ChatFormatting.DARK_GRAY), false);
            return;
        }

        long now = companion.level().getGameTime();
        for (Item item : preferences.ranked()) {
            float weight = preferences.weightOf(item);
            boolean favourite = preferences.isFavourite(item);
            long lastEaten = preferences.lastEaten(item);
            String eaten = lastEaten == PreferenceLog.NEVER_EATEN
                    ? "never"
                    : String.format("%.1f min ago", Math.max(0L, now - lastEaten) / 1200.0F);

            String line = String.format("%-20s %6.2f/%.0f  %s%s",
                    item.getDescription().getString(), weight, Config.preferenceMaxWeight, eaten,
                    favourite ? "  [favourite]" : "");
            source.sendSuccess(() -> Component.literal(line)
                    .withStyle(favourite ? ChatFormatting.GREEN : ChatFormatting.GRAY), false);
        }
    }

    /**
     * Debug readout for the reactive speech system: the gates a trigger has to pass, the state of
     * the quota bag, what the place triggers are looking at right now, and everything already
     * spoken about.
     *
     * <p>Then the written half, in {@link #sendLocalSpeech}: the block the mood is calling for, the
     * gates of every occasion, and the lines being held back. Both halves in one command because
     * they share the silence floor — a line that never arrived was stopped by one system or the
     * other, and reading them separately is what makes that impossible to tell.
     *
     * <p>It is also what makes the NBT round-trip testable: read it, save and quit, come back, read
     * it again — the AI's cooldown and quota bag should have survived and the written cooldowns
     * should all be clear.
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

        // The only part of the system with no outward sign at all: whether the next thing typed
        // into the chat gets taken as an answer or goes out as ordinary chat.
        boolean waiting = companion.hasOpenDialogue();
        String dialogue = waiting
                ? "dialogue: waiting on a typed answer — \"" + companion.getDialogue().fala() + "\""
                : "dialogue: none open, chat goes through as normal";
        source.sendSuccess(() -> Component.literal(dialogue)
                .withStyle(waiting ? ChatFormatting.AQUA : ChatFormatting.GRAY), false);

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

        // Last, because it is the half that gets read: the written system is the one being
        // calibrated by ear, and the bottom of the chat is where the eye lands.
        sendLocalSpeech(source, companion);
        return 1;
    }

    /**
     * The written half of the readout: which block the mood is calling for and by how much, how
     * far each gate has left to run, and what the anti-repetition is holding back.
     *
     * <p>Every number here was chosen on paper, and this is what replaces them with numbers chosen
     * while playing. Which is why it reports distances rather than states: "neutral" and "irritation
     * missed the threshold by half a point" are the same word in the chat and opposite conclusions
     * about {@code moodThresholdDeviation}, and a companion that has said nothing for five minutes
     * is either a cadence that is too slow or a silence floor that keeps eating it, which nothing
     * visible from the outside distinguishes.
     */
    private static void sendLocalSpeech(CommandSourceStack source, CompanionEntity companion) {
        source.sendSuccess(() -> Component.literal("--- Local speech ---").withStyle(ChatFormatting.GOLD), false);

        long silence = companion.getEventLog().silenceRemaining();
        String floor = silence == 0L
                ? "silence floor: clear"
                : String.format("silence floor: %.1f/%.1f s left",
                        silence / 20.0F, Config.silenceFloorTicks / 20.0F);
        source.sendSuccess(() -> Component.literal(floor)
                .withStyle(silence == 0L ? ChatFormatting.GRAY : ChatFormatting.YELLOW), false);

        // Next to the silence floor because it is a gate of the same shape: what has to be read is
        // how far it still has to run, not which side of it the companion happens to be on.
        GiftPacing pacing = companion.getGiftPacing();
        String giftLine;
        if (pacing.isLocked()) {
            giftLine = String.format("gifts: locked, %.1f/%.0f s left",
                    pacing.lockRemaining() / 20.0F, Config.giftLockoutSeconds * 1.0F);
        } else {
            giftLine = "gifts: " + pacing.exchangesLeft() + "/" + Config.giftExchangeBudget + " left";
        }
        source.sendSuccess(() -> Component.literal(giftLine)
                .withStyle(pacing.isLocked() ? ChatFormatting.RED : ChatFormatting.GRAY), false);

        sendMoodBlock(source, companion);

        IdleChatter idle = companion.getIdleChatter();
        long idleCooldown = idle.cooldownRemaining();
        String idleLine = String.format("idle: next roll in %.1f s at %.0f%%, cooldown %s",
                idle.ticksToNextRoll() / 20.0F, Config.idleChance * 100.0F,
                idleCooldown == 0L ? "clear" : String.format("%.1f/%.1f min left",
                        idleCooldown / 1200.0F, idle.currentCooldownTicks() / 1200.0F));
        source.sendSuccess(() -> Component.literal(idleLine)
                .withStyle(idleCooldown == 0L ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY), false);

        sendHungerPreemption(source, companion);

        AttackSpeech attacks = companion.getAttackSpeech();
        StareSpeech stare = companion.getStareSpeech();
        WeaponSpeech weapons = companion.getWeaponSpeech();

        sendOccasion(source, "food", 1.0F,
                companion.getFoodSpeech().cooldownRemaining(), Config.foodCooldownTicks, null);
        sendOccasion(source, "player_attack", 1.0F,
                attacks.ownerCooldownRemaining(), Config.playerAttackCooldownTicks, null);
        sendOccasion(source, "mob_attack", Config.mobAttackChance,
                attacks.mobCooldownRemaining(), Config.mobAttackCooldownTicks, null);
        sendOccasion(source, "stared_at", Config.stareChance,
                stare.cooldownRemaining(), Config.stareCooldownTicks,
                "aim " + stare.getAimedTicks() + "/" + Config.stareTicks);
        for (WeaponSpeech.Weapon weapon : WeaponSpeech.Weapon.values()) {
            sendOccasion(source, weapon.pool(), Config.weaponChance,
                    weapons.cooldownRemaining(weapon), Config.weaponCooldownTicks,
                    weapons.getHeld() == weapon ? "held" : null);
        }
        // No gate of its own to print, and its absence from the list above would read as a trigger
        // that has not been built rather than as one that deliberately never declines.
        source.sendSuccess(() -> Component.literal("  player_death   always, no cooldown")
                .withStyle(ChatFormatting.DARK_GRAY), false);

        sendHeldLines(source, companion);
    }

    /**
     * The block the mood is calling for right now, with the distance to the threshold either way.
     *
     * <p>Runs the real {@link SpeechMood#select} — the same call {@link IdleChatter} makes, not a
     * copy of its rules — so the readout cannot drift from the decision. When it answers neutral the
     * axis that came closest is printed underneath, because that is the number the first calibration
     * question turns on: neutral vanishing and neutral never yielding are the same threshold set
     * wrong in opposite directions.
     */
    private static void sendMoodBlock(CommandSourceStack source, CompanionEntity companion) {
        MoodState mood = companion.getMood();
        boolean acquainted = companion.getAcquaintance().hasMet();
        SpeechMood.Selection selection = SpeechMood.select(mood, acquainted,
                companion.level().getRandom());

        String block = selection.isNeutral()
                ? String.format("block: %s (no axis stood out by +%.0f over its baseline)",
                        selection.pool(), Config.moodThresholdDeviation)
                : String.format("block: %s <- %s %.2f (baseline %.0f, deviation %+.2f, needs %+.0f)",
                        selection.pool(), selection.axis().getKey(), mood.get(selection.axis()),
                        selection.axis().getBaseline(), selection.deviation(),
                        Config.moodThresholdDeviation);
        source.sendSuccess(() -> Component.literal(block).withStyle(ChatFormatting.GOLD), false);

        if (selection.isNeutral()) {
            SpeechMood.NearMiss near = SpeechMood.strongest(mood);
            String miss = String.format("  closest: %s %+.2f, short by %.2f",
                    near.axis().getKey(), near.deviation(),
                    Config.moodThresholdDeviation - near.deviation());
            source.sendSuccess(() -> Component.literal(miss).withStyle(ChatFormatting.DARK_GRAY), false);
        } else if (!selection.tied().isEmpty()) {
            StringBuilder axes = new StringBuilder();
            for (MoodAxis axis : selection.tied()) {
                axes.append(axes.length() == 0 ? "" : ", ").append(axis.getKey());
            }
            String tie = "  tie between " + axes + " — drawn, so runs differ";
            source.sendSuccess(() -> Component.literal(tie).withStyle(ChatFormatting.DARK_GRAY), false);
        }

        // The one pool an axis reaches by falling, and the one that is locked away until the two
        // have bonded once. Printed whichever way it went: a distant block that never appears and
        // one that appears constantly are read off this line and the relationship above it.
        String distant = "  " + SpeechMood.DISTANT + ": "
                + (acquainted ? "unlocked" : "locked — never bonded, so it cannot be picked");
        source.sendSuccess(() -> Component.literal(distant).withStyle(ChatFormatting.DARK_GRAY), false);
    }

    /**
     * What hunger would do to the next idle line: how likely it is to take the slot, which pool it
     * would take it with, and why.
     *
     * <p>The draw itself is not run here — this is a readout, and one that spent a roll would be
     * reporting a different line from the one the player eventually hears. What it prints is
     * everything that is settled before the coin: the stage, its chance, and whether the
     * missing-favourite condition is met right now. Without it, "why did he talk about the weather
     * instead of being hungry" can only be answered by waiting for the next line.
     */
    private static void sendHungerPreemption(CommandSourceStack source, CompanionEntity companion) {
        SatietyStage stage = companion.getSatiety().stage();
        if (!stage.isHungry()) {
            source.sendSuccess(() -> Component.literal("  hunger: full — the mood block always wins")
                    .withStyle(ChatFormatting.DARK_GRAY), false);
            return;
        }

        float chance = stage == SatietyStage.FAMINTO
                ? Config.satietyStarvingLineChance
                : Config.satietyHungryLineChance;

        PreferenceLog preferences = companion.getPreferences();
        Item favourite = preferences.favourite();
        String pool = stage.getPoolName();
        String why = "";
        if (favourite != null && preferences.isFavourite(favourite)) {
            long lastEaten = preferences.lastEaten(favourite);
            long since = companion.level().getGameTime() - lastEaten;
            if (lastEaten == PreferenceLog.NEVER_EATEN || since >= Config.preferenceMissingAfterTicks) {
                pool = IdleChatter.FAVOURITE_MISSING;
                why = " ({item} = " + favourite.getDescription().getString() + ")";
            } else {
                why = String.format(" (%s eaten %.1f/%.1f min ago, too recent to miss)",
                        favourite.getDescription().getString(), since / 1200.0F,
                        Config.preferenceMissingAfterTicks / 1200.0F);
            }
        }

        String line = String.format("  hunger: %.0f%% chance of '%s' instead of the mood block%s",
                chance * 100.0F, pool, why);
        source.sendSuccess(() -> Component.literal(line).withStyle(ChatFormatting.YELLOW), false);
    }

    /** One occasion: what it costs to win, and how much of its cooldown is left to run. */
    private static void sendOccasion(CommandSourceStack source, String pool, float chance,
                                     long remaining, int cooldownTicks, String note) {
        boolean ready = remaining == 0L;
        String line = String.format("  %-14s %3.0f%%  %s%s", pool, chance * 100.0F,
                ready ? "ready" : String.format("%.1f/%.1f s",
                        remaining / 20.0F, cooldownTicks / 20.0F),
                note == null ? "" : "  " + note);
        source.sendSuccess(() -> Component.literal(line)
                .withStyle(ready ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY), false);
    }

    /**
     * The lines the anti-repetition currently refuses to say again, per pool.
     *
     * <p>Walks what has actually been spoken rather than every loaded pool, so the list is the
     * session's history and not a wall of empty names. The window is recomputed from the pool's
     * present size the way {@link LocalSpeech} does, which is what makes a pool under three lines
     * legible: it records its history and blocks none of it, and without that being said out loud
     * the readout looks like a bug.
     */
    private static void sendHeldLines(CommandSourceStack source, CompanionEntity companion) {
        RecentLines recent = companion.getRecentLines();
        Set<String> pools = recent.pools();
        source.sendSuccess(() -> Component.literal("--- Lines held back (" + pools.size() + " pools) ---")
                .withStyle(ChatFormatting.GOLD), false);
        if (pools.isEmpty()) {
            source.sendSuccess(() -> Component.literal("(nothing said yet this session)")
                    .withStyle(ChatFormatting.DARK_GRAY), false);
            return;
        }

        for (String pool : pools) {
            int size = SpeechPools.lines(companion.getPersonality(), companion.getOwnerLanguage(), pool).size();
            int window = RecentLines.window(size);
            if (window == 0) {
                String line = String.format("  %-14s pool of %d — window 0, nothing blocked", pool, size);
                source.sendSuccess(() -> Component.literal(line)
                        .withStyle(ChatFormatting.DARK_GRAY), false);
                continue;
            }

            StringBuilder held = new StringBuilder();
            int shown = 0;
            for (String said : recent.of(pool)) {
                if (shown++ >= window) {
                    break;
                }
                held.append(held.length() == 0 ? "" : " | ").append(shorten(said));
            }
            String line = String.format("  %-14s %d/%d of %d  %s", pool, shown, window, size, held);
            source.sendSuccess(() -> Component.literal(line).withStyle(ChatFormatting.GRAY), false);
        }
    }

    /** A line cut short enough that three of them fit on one chat row. */
    private static String shorten(String line) {
        return line.length() <= HELD_LINE_LENGTH ? line
                : line.substring(0, HELD_LINE_LENGTH - 1) + "…";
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
        String prompt = MoodPrompt.buildSpeech(companion.getMood(), companion.getPersonality(),
                Bond.tier(player), BodyPrompt.build(companion),
                world, CredentialStore.get(player.getUUID()).speechLanguage());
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
