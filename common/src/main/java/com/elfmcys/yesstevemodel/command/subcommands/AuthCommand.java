package com.elfmcys.yesstevemodel.command.subcommands;

import com.elfmcys.yesstevemodel.capability.AuthModelsCapability;
import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.event.CommandRegistry;
import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.S2CSyncAuthModelsPacket;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class AuthCommand {

    // /ysm auth <targets> <subcommand> [model_id]
    // args[0] = "auth"
    // args[1] = targets (player name)
    // args[2] = "add" | "remove" | "all" | "clear"
    // args[3] = model_id (for add/remove)

    public static void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        // Need at least: /ysm auth <targets> <sub>
        if (args.length < 3) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.auth.usage"));
            return;
        }

        List<EntityPlayerMP> targets = CommandRegistry.resolvePlayers(server, args[1]);
        if (targets.isEmpty()) {
            sender.sendMessage(new TextComponentTranslation("commands.generic.player.notFound"));
            return;
        }

        String sub = args[2];
        switch (sub) {
            case "add":
                executeAdd(server, sender, args, targets);
                break;
            case "remove":
                executeRemove(server, sender, args, targets);
                break;
            case "all":
                executeAll(sender, targets);
                break;
            case "clear":
                executeClear(sender, targets);
                break;
            default:
                sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.auth.usage"));
                break;
        }
    }

    public static List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args) {
        // args[0] = "auth"
        if (args.length == 2) {
            return CommandBase.getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        if (args.length == 3) {
            return CommandBase.getListOfStringsMatchingLastWord(args, "add", "remove", "all", "clear");
        }
        if (args.length == 4) {
            String sub = args[2];
            if ("add".equals(sub) || "remove".equals(sub)) {
                return CommandBase.getListOfStringsMatchingLastWord(args, CommandRegistry.getModelIdSuggestions());
            }
        }
        return Collections.emptyList();
    }

    private static void executeAdd(MinecraftServer server, ICommandSender sender, String[] args, List<EntityPlayerMP> targets) {
        if (args.length < 4) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.auth.add.usage"));
            return;
        }
        String modelId = args[3];
        if (!ServerModelManager.getServerModelInfo().containsKey(modelId)) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.export.not_exist", modelId));
            return;
        }
        for (EntityPlayerMP player : targets) {
            AuthModelsCapability.get(player).ifPresent(ownModelCap -> {
                ownModelCap.addModel(modelId);
                NetworkHandler.sendToClientPlayer(new S2CSyncAuthModelsPacket(ownModelCap.getAuthModels()), player);
                sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.auth_model.add.info", modelId, player.getName()));
            });
        }
    }

    private static void executeAll(ICommandSender sender, List<EntityPlayerMP> targets) {
        for (EntityPlayerMP player : targets) {
            AuthModelsCapability.get(player).ifPresent(ownModelCap -> {
                Set<String> keySet = ServerModelManager.getServerModelInfo().keySet();
                Objects.requireNonNull(ownModelCap);
                keySet.forEach(ownModelCap::addModel);
                NetworkHandler.sendToClientPlayer(new S2CSyncAuthModelsPacket(ownModelCap.getAuthModels()), player);
                sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.auth_model.all.info", player.getName()));
            });
        }
    }

    private static void executeRemove(MinecraftServer server, ICommandSender sender, String[] args, List<EntityPlayerMP> targets) {
        if (args.length < 4) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.auth.remove.usage"));
            return;
        }
        String modelName = args[3];
        for (EntityPlayerMP player : targets) {
            AuthModelsCapability.get(player).ifPresent(ownModelsCap -> {
                ownModelsCap.removeModel(modelName);
                ModelInfoCapability.get(player).ifPresent(modelIdCap -> {
                    if (ServerModelManager.getAuthModels().contains(modelIdCap.getModelId()) && !ownModelsCap.containsModel(modelIdCap.getModelId())) {
                        modelIdCap.resetToDefault();
                    }
                });
                NetworkHandler.sendToClientPlayer(new S2CSyncAuthModelsPacket(ownModelsCap.getAuthModels()), player);
                sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.auth_model.remove.info", modelName, player.getName()));
            });
        }
    }

    private static void executeClear(ICommandSender sender, List<EntityPlayerMP> targets) {
        for (EntityPlayerMP player : targets) {
            AuthModelsCapability.get(player).ifPresent(ownModelCap -> {
                ownModelCap.clear();
                ModelInfoCapability.get(player).ifPresent(modelIdCap -> {
                    if (ServerModelManager.getAuthModels().contains(modelIdCap.getModelId())) {
                        modelIdCap.resetToDefault();
                    }
                });
                NetworkHandler.sendToClientPlayer(new S2CSyncAuthModelsPacket(ownModelCap.getAuthModels()), player);
                sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.auth_model.clear.info", player.getName()));
            });
        }
    }
}
