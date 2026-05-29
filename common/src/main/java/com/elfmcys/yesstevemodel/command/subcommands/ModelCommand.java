package com.elfmcys.yesstevemodel.command.subcommands;

import com.elfmcys.yesstevemodel.capability.AuthModelsCapability;
import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.event.CommandRegistry;
import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.elfmcys.yesstevemodel.model.format.ServerModelData;
import com.elfmcys.yesstevemodel.util.YSMMessageFormatter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.StopWatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class ModelCommand {

    public static final Gson GSON = new GsonBuilder().disableHtmlEscaping().excludeFieldsWithoutExposeAnnotation().create();

    // /ysm model <args>
    // args[0] = "model"
    // args[1] = "reload" | "set" | "disable"
    // For set: args[2] = targets, args[3] = model_id, args[4] = texture_id, args[5] = ignore_auth (optional)
    // For disable: args[2] = players, args[3] = value

    public static void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.model.usage"));
            return;
        }

        switch (args[1]) {
            case "reload":
                executeReload(server, sender);
                break;
            case "set":
                executeSet(server, sender, args);
                break;
            case "disable":
                executeDisable(server, sender, args);
                break;
            default:
                sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.model.usage"));
                break;
        }
    }

    public static List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args) {
        // args[0] = "model"
        if (args.length == 2) {
            return CommandBase.getListOfStringsMatchingLastWord(args, "reload", "set", "disable");
        }
        if (args.length > 2) {
            switch (args[1]) {
                case "set":
                    return getSetTabCompletions(server, sender, args);
                case "disable":
                    if (args.length == 3) {
                        return CommandBase.getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
                    }
                    if (args.length == 4) {
                        return CommandBase.getListOfStringsMatchingLastWord(args, "true", "false");
                    }
                    break;
                default:
                    break;
            }
        }
        return Collections.emptyList();
    }

    // --- Set model ---

    private static void executeSet(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.model.set.usage"));
            return;
        }

        List<EntityPlayerMP> targets = CommandRegistry.resolvePlayers(server, args[2]);
        if (targets.isEmpty()) {
            sender.sendMessage(new TextComponentTranslation("commands.generic.player.notFound"));
            return;
        }

        String modelName = args[3];
        String textureName = args[4];
        boolean ignoreAuth = args.length > 5 && Boolean.parseBoolean(args[5]);

        ServerModelData info = ServerModelManager.getServerModelInfo().get(modelName);
        if (info == null) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.export.not_exist", modelName));
            return;
        }

        if (Objects.equals(textureName, "-")) {
            textureName = info.getLoadedModelData().getModelProperties().getDefaultTexture();
            if (StringUtils.isBlank(textureName) || !info.getModelInfo().getTextures().contains(textureName)) {
                textureName = info.getModelInfo().getTextures().get(0);
            }
        }

        if (ServerModelManager.getServerModelInfo().get(modelName).getModelInfo().getTextures().isEmpty()) {
            return;
        }

        String finalTextureName = textureName;
        if (ignoreAuth) {
            for (EntityPlayerMP player : targets) {
                ModelInfoCapability.get(player).ifPresent(cap -> {
                    cap.setModelAndTexture(modelName, finalTextureName);
                    cap.setMandatory(true);
                    sender.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.set.success", modelName, player.getName()));
                });
            }
            return;
        }

        for (EntityPlayerMP player : targets) {
            ModelInfoCapability.get(player).ifPresent(cap -> {
                AuthModelsCapability.get(player).ifPresent(authCap -> {
                    if (!ServerModelManager.getAuthModels().contains(modelName) || authCap.containsModel(modelName)) {
                        cap.setModelAndTexture(modelName, finalTextureName);
                        cap.setMandatory(true);
                        sender.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.set.success", modelName, player.getName()));
                    } else {
                        sender.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.set.need_auth", modelName, player.getName()));
                    }
                });
            });
        }
    }

    // --- Reload ---

    private static void executeReload(MinecraftServer server, ICommandSender sender) {
        sender.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.reload.start"));
        StopWatch watch = StopWatch.createStarted();
        if (!ServerModelManager.loadModels(result -> {
            if (result.getErrorMessage() != null) {
                YSMMessageFormatter.sendServerMessage(sender, YSMMessageFormatter.withPrefix(result.getErrorMessage()));
            }
            if (result.isSuccess()) {
                YSMMessageFormatter.sendServerMessage(sender, new TextComponentTranslation("message.yes_steve_model.model.reload.complete", Double.valueOf(watch.getTime(TimeUnit.MICROSECONDS) / 1000.0d)));
                watch.reset();
                watch.start();
            }
        }, data -> {
            watch.stop();
            if (!data.isEnabled()) {
                YSMMessageFormatter.sendServerMessage(sender, YSMMessageFormatter.withPrefix(data.getDisplayComponent()));
                return;
            }
            if (!data.getUuidComponentMap().isEmpty()) {
                for (ITextComponent component : data.getUuidComponentMap().values()) {
                    YSMMessageFormatter.sendServerMessage(sender, YSMMessageFormatter.withPrefix(component));
                }
                if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
                    YSMMessageFormatter.sendServerMessage(sender, new TextComponentTranslation("message.yes_steve_model.model.sync.complete", Double.valueOf(watch.getTime(TimeUnit.MICROSECONDS) / 1000.0d)));
                }
            }
        })) {
            sender.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.reload.in_progress"));
        }
    }

    // --- Disable model ---

    private static void executeDisable(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.model.disable.usage"));
            return;
        }

        List<EntityPlayerMP> targets = CommandRegistry.resolvePlayers(server, args[2]);
        if (targets.isEmpty()) {
            sender.sendMessage(new TextComponentTranslation("commands.generic.player.notFound"));
            return;
        }

        boolean disabled = Boolean.parseBoolean(args[3]);
        String translationKey = disabled ? "message.yes_steve_model.model.disable.true" : "message.yes_steve_model.model.disable.false";

        for (EntityPlayerMP player : targets) {
            ModelInfoCapability.get(player).ifPresent(cap -> {
                cap.setDisabled(disabled);
                sender.sendMessage(new TextComponentTranslation(translationKey, player.getName()));
            });
        }
    }

    // --- Tab completions for "set" ---

    private static List<String> getSetTabCompletions(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length == 3) {
            return CommandBase.getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        if (args.length == 4) {
            return CommandBase.getListOfStringsMatchingLastWord(args, CommandRegistry.getModelIdSuggestions());
        }
        if (args.length == 5) {
            return CommandBase.getListOfStringsMatchingLastWord(args, CommandRegistry.getTextureIdSuggestions(args[3]));
        }
        if (args.length == 6) {
            return CommandBase.getListOfStringsMatchingLastWord(args, "true", "false");
        }
        return Collections.emptyList();
    }
}
