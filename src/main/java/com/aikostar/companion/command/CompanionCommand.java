package com.aikostar.companion.command;

import com.aikostar.companion.Companion;
import com.aikostar.companion.ai.OpenRouterClient;
import com.aikostar.companion.entity.CompanionEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Registers `/companion say <message>` so the player can chat with their nearby companion. */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CompanionCommand {
    private static final double SEARCH_RANGE = 16.0D;

    @SubscribeEvent
    static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("companion")
                .then(Commands.literal("say")
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(CompanionCommand::say))));
    }

    private static int say(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            context.getSource().sendFailure(Component.literal("Only players can talk to their companion."));
            return 0;
        }

        String message = StringArgumentType.getString(context, "message");

        List<CompanionEntity> nearby = player.level().getEntitiesOfClass(
                CompanionEntity.class, player.getBoundingBox().inflate(SEARCH_RANGE));
        if (nearby.isEmpty()) {
            context.getSource().sendFailure(Component.literal("No companion nearby."));
            return 0;
        }

        context.getSource().sendSuccess(() -> Component.literal("<You> " + message), false);

        OpenRouterClient.chat(message).thenAccept(reply ->
                player.getServer().execute(() ->
                        player.sendSystemMessage(Component.literal("<Companion> " + reply))));

        return 1;
    }
}
