package com.elfmcys.yesstevemodel.command.subcommands;

import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.event.CommandRegistry;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.Collections;
import java.util.List;

public class PlayAnimationCommand {

    private static final String STOP = "stop";

    // /ysm play <targets> <animation>
    // args[0] = "play"
    // args[1] = targets (player name)
    // args[2] = animation

    public static void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.play.usage"));
            return;
        }

        List<EntityPlayerMP> targets = CommandRegistry.resolvePlayers(server, args[1]);
        if (targets.isEmpty()) {
            sender.sendMessage(new TextComponentTranslation("commands.generic.player.notFound"));
            return;
        }

        String animation = args[2];
        for (EntityPlayerMP player : targets) {
            ModelInfoCapability.get(player).ifPresent(cap -> {
                if (STOP.equals(animation)) {
                    cap.stopAnimation(player);
                } else {
                    cap.playAnimation(player, animation);
                }
            });
        }
    }

    public static List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length == 2) {
            return CommandBase.getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        if (args.length == 3) {
            return CommandBase.getListOfStringsMatchingLastWord(args, CommandRegistry.getAnimationNameSuggestions());
        }
        return Collections.emptyList();
    }
}
