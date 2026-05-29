package com.elfmcys.yesstevemodel.command.subcommands;

import com.elfmcys.yesstevemodel.event.CommandRegistry;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.S2CExecuteMolangPacket;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.Collections;
import java.util.List;

public class MoLangCommand {

    // /ysm molang execute <targets> <exp>
    // args[0] = "molang"
    // args[1] = "execute"
    // args[2] = targets (player name)
    // args[3..] = exp (greedy string)

    public static void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.molang.usage"));
            return;
        }

        if (!"execute".equals(args[1])) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.molang.usage"));
            return;
        }

        if (args.length < 4) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.molang.usage"));
            return;
        }

        List<EntityPlayerMP> targets = CommandRegistry.resolvePlayers(server, args[2]);
        if (targets.isEmpty()) {
            sender.sendMessage(new TextComponentTranslation("commands.generic.player.notFound"));
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 3; i < args.length; i++) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(args[i]);
        }
        String expression = sb.toString();

        NetworkHandler.sendToAll(new S2CExecuteMolangPacket(
                targets.stream().mapToInt(Entity::getEntityId).toArray(),
                expression
        ));
    }

    public static List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args) {
        // args[0] = "molang"
        if (args.length == 2) {
            return CommandBase.getListOfStringsMatchingLastWord(args, "execute");
        }
        if (args.length == 3) {
            return CommandBase.getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        return Collections.emptyList();
    }
}
