package com.elfmcys.yesstevemodel.command;

import com.elfmcys.yesstevemodel.command.subcommands.client.CacheCommand;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.Collections;
import java.util.List;

public class OpenYSMClientCommand extends CommandBase {

    @Override
    public String getName() {
        return "openysm";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "commands.openysm.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return true;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws net.minecraft.command.CommandException {
        if (args.length < 1) {
            sender.sendMessage(new TextComponentTranslation(getUsage(sender)));
            return;
        }

        switch (args[0]) {
            case "cache":
                CacheCommand.execute(server, sender, args);
                break;
            default:
                sender.sendMessage(new TextComponentTranslation(getUsage(sender)));
                break;
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos pos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "cache");
        }
        if (args.length > 1 && "cache".equals(args[0])) {
            if (args.length == 2) {
                return getListOfStringsMatchingLastWord(args, "dump");
            }
        }
        return Collections.emptyList();
    }
}
