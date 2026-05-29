package com.redstonedev.thehiddentree.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.redstonedev.thehiddentree.event.FakeTreeManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * /treedude run oak - spawns the oak tree disguise near the player. It then behaves normally
 * (reveals the Killer Tree when the player approaches or breaks one of its blocks).
 */
public class TreeDudeCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("treedude")
                        .requires(src -> src.hasPermission(0))
                        .then(Commands.literal("run")
                                .then(Commands.literal("oak")
                                        .executes(TreeDudeCommand::spawnOak))));
    }

    private static int spawnOak(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("This command must be run by a player."));
            return 0;
        }
        ServerLevel level = source.getLevel();
        boolean ok = FakeTreeManager.placeNearPlayer(level, player);
        if (ok) {
            source.sendSuccess(Component.literal("An oak tree appears nearby... or is it?"), false);
            return 1;
        } else {
            source.sendFailure(Component.literal("Couldn't find a spot for the tree nearby."));
            return 0;
        }
    }
}
