package com.equitice.luxname;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class RenameCommand {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(
                ClientCommandManager.literal("rename")
                    .then(ClientCommandManager.literal("clear")
                        .executes(RenameCommand::executeClear))
                    .then(ClientCommandManager.argument("name", StringArgumentType.greedyString())
                        .executes(RenameCommand::executeRename))
            )
        );
    }

    private static int executeRename(CommandContext<FabricClientCommandSource> ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return 0;
        ItemStack held = client.player.getMainHandStack();
        if (held.isEmpty()) { ctx.getSource().sendError(Text.literal("Hold an item to rename it.")); return 0; }
        String legacy = ColorCodeParser.toLegacy(StringArgumentType.getString(ctx, "name"));
        RenameStorage.set(held, legacy);
        ctx.getSource().sendFeedback(Text.literal("Renamed to: ").append(ColorCodeParser.fromLegacy(legacy)));
        return 1;
    }

    private static int executeClear(CommandContext<FabricClientCommandSource> ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return 0;
        ItemStack held = client.player.getMainHandStack();
        if (held.isEmpty()) { ctx.getSource().sendError(Text.literal("Hold an item to clear its rename.")); return 0; }
        if (RenameStorage.clear(held)) { ctx.getSource().sendFeedback(Text.literal("Cleared rename.")); }
        else { ctx.getSource().sendError(Text.literal("No rename set for this item.")); }
        return 1;
    }
}
