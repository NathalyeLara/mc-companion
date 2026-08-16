package com.aikostar.companion.command;

import com.aikostar.companion.Companion;
import com.aikostar.companion.Config;
import com.aikostar.companion.ai.OpenRouterClient;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.memory.MemoryEntry;
import com.aikostar.companion.memory.MemoryLog;
import com.aikostar.companion.memory.MemoryTriggers;
import com.aikostar.companion.memory.MemoryType;
import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

/**
 * Registers `/companion say <message>` so the player can chat with their nearby companion,
 * plus the OP-only `/companion mood` debug readout.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CompanionCommand {
    private static final double SEARCH_RANGE = 16.0D;
    /** Permission level of a server operator, required by the debug subcommands. */
    private static final int OP_PERMISSION_LEVEL = 2;

    @SubscribeEvent
    static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("companion")
                .then(Commands.literal("say")
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(CompanionCommand::say)))
                .then(Commands.literal("mood")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .executes(CompanionCommand::mood))
                .then(Commands.literal("status")
                        .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                        .executes(CompanionCommand::mood))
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

    /** Tab-completion for the memory type argument of `/companion remember`. */
    private static final SuggestionProvider<CommandSourceStack> MEMORY_TYPES = (context, builder) -> {
        for (MemoryType type : MemoryType.values()) {
            builder.suggest(type.getKey());
        }
        return builder.buildFuture();
    };

    private static int say(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can talk to their companion."));
            return 0;
        }

        String message = StringArgumentType.getString(context, "message");

        if (findCompanion(player) == null) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        context.getSource().sendSuccess(() -> Component.literal("<You> " + message), false);

        OpenRouterClient.chat(message).thenAccept(reply ->
                player.getServer().execute(() ->
                        player.sendSystemMessage(Component.literal("<Companion> " + reply))));

        return 1;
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
