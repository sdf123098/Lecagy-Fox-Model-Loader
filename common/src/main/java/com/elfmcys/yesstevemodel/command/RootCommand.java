package com.elfmcys.yesstevemodel.command;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.command.subcommands.*;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.Collections;
import java.util.List;

public class RootCommand extends CommandBase {

    @Override
    public String getName() {
        return "ysm";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "commands.yes_steve_model.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws net.minecraft.command.CommandException {
        if (!YesSteveModel.isAvailable()) {
            if (sender instanceof EntityPlayer) {
                sender.sendMessage(YesSteveModel.getUnavailableComponent());
            } else {
                sender.sendMessage(new TextComponentString(YesSteveModel.getErrorMessage()));
            }
            return;
        }

        if (args.length < 1) {
            sender.sendMessage(new TextComponentTranslation(getUsage(sender)));
            return;
        }

        String sub = args[0];
        switch (sub) {
            case "model":
                ModelCommand.execute(server, sender, args);
                break;
            case "auth":
                AuthCommand.execute(server, sender, args);
                break;
            case "export":
                ExportCommand.execute(server, sender, args);
                break;
            case "play":
                PlayAnimationCommand.execute(server, sender, args);
                break;
            case "molang":
                MoLangCommand.execute(server, sender, args);
                break;
            case "ping":
                PingCommand.execute(server, sender, args);
                break;
            default:
                sender.sendMessage(new TextComponentTranslation(getUsage(sender)));
                break;
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos pos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "model", "auth", "export", "play", "molang", "ping");
        }
        if (args.length > 1) {
            switch (args[0]) {
                case "model":
                    return ModelCommand.getTabCompletions(server, sender, args);
                case "auth":
                    return AuthCommand.getTabCompletions(server, sender, args);
                case "export":
                    return ExportCommand.getTabCompletions(server, sender, args);
                case "play":
                    return PlayAnimationCommand.getTabCompletions(server, sender, args);
                case "molang":
                    return MoLangCommand.getTabCompletions(server, sender, args);
                default:
                    break;
            }
        }
        return Collections.emptyList();
    }
}
