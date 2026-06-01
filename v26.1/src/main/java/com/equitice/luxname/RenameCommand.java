package com.equitice.luxname;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class RenameCommand {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(
                ClientCommands.literal("rename")
                    .then(ClientCommands.literal("clear")
                        .executes(RenameCommand::executeClear))
                    .then(ClientCommands.argument("name", StringArgumentType.greedyString())
                        .executes(RenameCommand::executeRename))
            )
        );
    }

    private static int executeRename(CommandContext<FabricClientCommandSource> ctx) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return 0;
        ItemStack held = client.player.getMainHandItem();
        if (held.isEmpty()) { ctx.getSource().sendError(Component.literal("Hold an item to rename it.")); return 0; }
        String legacy = ColorCodeParser.toLegacy(StringArgumentType.getString(ctx, "name"));
        RenameStorage.set(held, legacy);
        ctx.getSource().sendFeedback(Component.literal("Renamed to: ").append(ColorCodeParser.fromLegacy(legacy)));
        return 1;
    }

    private static int executeClear(CommandContext<FabricClientCommandSource> ctx) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return 0;
        ItemStack held = client.player.getMainHandItem();
        if (held.isEmpty()) { ctx.getSource().sendError(Component.literal("Hold an item to clear its rename.")); return 0; }
        if (RenameStorage.clear(held)) { ctx.getSource().sendFeedback(Component.literal("Cleared rename.")); }
        else { ctx.getSource().sendError(Component.literal("No rename set for this item.")); }
        return 1;
    }
}
