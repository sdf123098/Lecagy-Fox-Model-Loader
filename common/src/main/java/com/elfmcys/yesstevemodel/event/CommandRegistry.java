package com.elfmcys.yesstevemodel.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.ClientModelManager;
import com.elfmcys.yesstevemodel.command.OpenYSMClientCommand;
import com.elfmcys.yesstevemodel.command.RootClientCommand;
import com.elfmcys.yesstevemodel.command.RootCommand;
import com.elfmcys.yesstevemodel.geckolib3.core.builder.Animation;
import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class CommandRegistry {

    private CommandRegistry() {
    }

    // --- Suggestion helpers (called from subcommand getTabCompletions) ---

    public static List<String> getModelIdSuggestions() {
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            return new ArrayList<>(ServerModelManager.getServerModelInfo().keySet());
        }
        return new ArrayList<>(ClientModelManager.getModelAssemblyMap().keySet());
    }

    public static List<String> getAnimationNameSuggestions() {
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            List<String> list = new ArrayList<>();
            list.add("stop");
            return list;
        }
        Object2ReferenceMap<String, Animation> map = ClientModelManager.getLocalModelContext().getAnimationBundle().getMainAnimations();
        List<String> list = new ArrayList<>(map.keySet());
        list.add("stop");
        return list;
    }

    public static List<String> getTextureIdSuggestions(String modelId) {
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            if (ServerModelManager.getServerModelInfo().containsKey(modelId)) {
                List<String> list = new ArrayList<>(ServerModelManager.getServerModelInfo().get(modelId).getModelInfo().getTextures());
                list.add(0, "-");
                return list;
            }
        } else if (ClientModelManager.getModelAssemblyMap().containsKey(modelId)) {
            List<String> list = ClientModelManager.getModelContext(modelId)
                    .map(ctx -> new ArrayList<>(ctx.getAnimationBundle().getTextures().getKeys()))
                    .orElseGet(ArrayList::new);
            list.add(0, "-");
            return list;
        }
        return Collections.emptyList();
    }

    // --- Player resolution helper ---

    /**
     * Resolves a player argument to a list of players.
     * Supports single player name or comma-separated list of names.
     */
    public static List<EntityPlayerMP> resolvePlayers(MinecraftServer server, String arg) {
        List<EntityPlayerMP> result = new ArrayList<>();
        if (arg == null || arg.isEmpty()) {
            return result;
        }

        // Support "@a" selector
        if ("@a".equals(arg)) {
            return new ArrayList<>(server.getPlayerList().getPlayers());
        }

        // Support "@p" selector (nearest player - for commands, just use the first online player)
        if ("@p".equals(arg)) {
            List<EntityPlayerMP> players = server.getPlayerList().getPlayers();
            if (!players.isEmpty()) {
                result.add(players.get(0));
            }
            return result;
        }

        // Support comma-separated player names
        String[] names = arg.split(",");
        for (String name : names) {
            String trimmed = name.trim();
            if (!trimmed.isEmpty()) {
                EntityPlayerMP player = server.getPlayerList().getPlayerByUsername(trimmed);
                if (player != null) {
                    result.add(player);
                }
            }
        }
        return result;
    }

    // --- Event registration ---

    public static void register() {
        // Client commands are registered via ClientCommandHandler
        if (FMLCommonHandler.instance().getSide() != Side.SERVER) {
            if (YesSteveModel.isAvailable()) {
                net.minecraftforge.client.ClientCommandHandler.instance.registerCommand(new RootClientCommand());
                net.minecraftforge.client.ClientCommandHandler.instance.registerCommand(new OpenYSMClientCommand());
            }
        }
    }

    public static void onServerStarting(FMLServerStartingEvent event) {
        // Register server commands
        event.registerServerCommand(new RootCommand());
    }
}
