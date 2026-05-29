package com.elfmcys.yesstevemodel.command;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.animation.molang.struct.RoamingStruct;
import com.elfmcys.yesstevemodel.client.entity.GeoEntity;
import com.elfmcys.yesstevemodel.client.entity.RoamingPropertyHolder;
import com.elfmcys.yesstevemodel.client.renderer.AnimationDebugOverlay;
import com.elfmcys.yesstevemodel.command.subcommands.client.DebugCommand;
import com.elfmcys.yesstevemodel.command.subcommands.client.MoLangCommand;
import com.elfmcys.yesstevemodel.command.subcommands.client.WatchCommand;
import com.elfmcys.yesstevemodel.geckolib3.core.controller.IAnimationController;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.binding.ContextBinding;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.geckolib3.resource.GeckoLibCache;
import com.elfmcys.yesstevemodel.molang.runtime.Struct;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class RootClientCommand extends CommandBase {

    @Override
    public String getName() {
        return "ysmclient";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "commands.ysmclient.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return isCurrentClientPlayer(sender);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws net.minecraft.command.CommandException {
        if (!isCurrentClientPlayer(sender)) {
            return;
        }

        if (args.length < 1) {
            sender.sendMessage(new TextComponentTranslation(getUsage(sender)));
            return;
        }

        switch (args[0]) {
            case "molang":
                MoLangCommand.execute(server, sender, args);
                break;
            case "watch":
                WatchCommand.execute(server, sender, args);
                break;
            case "debug":
                DebugCommand.execute(server, sender, args);
                break;
            default:
                sender.sendMessage(new TextComponentTranslation(getUsage(sender)));
                break;
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos pos) {
        if (!isCurrentClientPlayer(sender)) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "molang", "watch", "debug");
        }
        if (args.length > 1) {
            switch (args[0]) {
                case "molang":
                    return MoLangCommand.getTabCompletions(server, sender, args);
                case "watch":
                    return WatchCommand.getTabCompletions(server, sender, args);
                default:
                    break;
            }
        }
        return Collections.emptyList();
    }

    // --- Suggestion helpers for client tab completion ---

    public static List<String> getVarsSuggestions(String prefix) {
        List<String> suggestions = new ArrayList<>();
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            return suggestions;
        }
        getActiveGeoModel().ifPresent(geo -> {
            geo.getEvaluationContext().forEachPropertyName(str -> suggestions.add(String.format("v.%s", str)));
            if (geo instanceof RoamingPropertyHolder) {
                Struct struct = ((RoamingPropertyHolder) geo).getServerVarContainer();
                if (struct instanceof RoamingStruct) {
                    RoamingStruct roamingStruct = (RoamingStruct) struct;
                    roamingStruct.forEachVar(str2 -> {
                        if (roamingStruct.getProperty(StringPool.getName(str2)) != null) {
                            suggestions.add(String.format("v.roaming.%s", str2));
                        }
                    });
                }
            }
            GeckoLibCache.getGlobalBindings().forEach((namespace, obj) -> {
                if (obj instanceof ContextBinding) {
                    ((ContextBinding) obj).getKeys().forEach(key -> {
                        suggestions.add(String.format("%s.%s", namespace, key));
                    });
                }
            });
            for (String s : geo.getModelAssembly().getExpressionCache().getFunctions().keySet()) {
                suggestions.add(String.format("fn.%s", s));
            }
        });
        return suggestions.stream()
                .filter(s -> s.startsWith(prefix))
                .collect(Collectors.toList());
    }

    public static List<String> getControllersSuggestions(String prefix) {
        List<String> suggestions = new ArrayList<>();
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            return suggestions;
        }
        getActiveGeoModel().ifPresent(geo -> {
            geo.getAnimationData().getAnimationControllers().stream()
                    .map(IAnimationController::getName)
                    .forEach(suggestions::add);
        });
        return suggestions.stream()
                .filter(s -> s.startsWith(prefix))
                .collect(Collectors.toList());
    }

    // --- Internal helpers ---

    private static boolean isCurrentClientPlayer(ICommandSender sender) {
        if (!(sender instanceof EntityPlayer)) {
            return false;
        }
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            return false;
        }
        EntityPlayer player = (EntityPlayer) sender;
        Minecraft mc = Minecraft.getMinecraft();
        return mc != null && mc.player != null && player.getUniqueID().equals(mc.player.getUniqueID());
    }

    private static Optional<GeoEntity<?>> getActiveGeoModel() {
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            return Optional.empty();
        }
        GeoEntity<?> geoEntity = AnimationDebugOverlay.getActiveModel();
        if (geoEntity == null) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && mc.player != null) {
                geoEntity = PlayerCapability.get(mc.player).orElse(null);
            }
        }
        return Optional.ofNullable(geoEntity);
    }
}
