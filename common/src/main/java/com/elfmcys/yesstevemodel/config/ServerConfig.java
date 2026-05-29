package com.elfmcys.yesstevemodel.config;

import com.google.common.collect.Lists;
import net.minecraftforge.common.config.Configuration;

import java.util.Arrays;
import java.util.List;

public class ServerConfig {

    private static final String CATEGORY = "server";

    public static String DEFAULT_MODEL_ID = "default";
    public static String DEFAULT_MODEL_TEXTURE = "default";
    public static boolean CAN_SWITCH_MODEL = true;
    public static List<String> CLIENT_NOT_DISPLAY_MODELS = Lists.newArrayList();
    public static int THREAD_COUNT = 0;
    public static int BANDWIDTH_LIMIT = 5;
    public static int PLAYER_SYNC_TIMEOUT = 0;
    public static boolean LOW_BANDWIDTH_USAGE = false;
    public static int ACCEPT_SOUND_FX = 0;

    public static void init(Configuration config) {
        DEFAULT_MODEL_ID = config.get(CATEGORY, "DefaultModelId", "default",
                "The default model ID when a player first enters the game").getString();
        DEFAULT_MODEL_TEXTURE = config.get(CATEGORY, "DefaultModelTexture", "default",
                "The default model texture when a player first enters the game").getString();
        CAN_SWITCH_MODEL = config.get(CATEGORY, "CanSwitchModel", true,
                "Whether or not players are allowed to switch models").getBoolean();

        String[] defaultModels = {};
        CLIENT_NOT_DISPLAY_MODELS = Arrays.asList(config.get(CATEGORY, "ClientNotDisplayModels",
                defaultModels, "Models not displayed on client model selection screen").getStringList());

        int maxThreads = Math.max(2, Runtime.getRuntime().availableProcessors() - 1);
        THREAD_COUNT = config.get(CATEGORY, "ThreadCount", 0,
                "Concurrent level for processing models. 0 = AUTO", 0, maxThreads).getInt();
        BANDWIDTH_LIMIT = config.get(CATEGORY, "BandwidthLimit", 5,
                "Bandwidth limitation in Mbps", 1, 999).getInt();
        PLAYER_SYNC_TIMEOUT = config.get(CATEGORY, "PlayerSyncTimeout", 0,
                "Timeout for sync response. <=10 = AUTO (seconds)", 0, 120).getInt();
        LOW_BANDWIDTH_USAGE = config.get(CATEGORY, "LowBandwidthUsage", false,
                "Suppress network sync of partial features to reduce bandwidth").getBoolean();
        ACCEPT_SOUND_FX = config.get(CATEGORY, "AcceptSoundFX", 0,
                "0: Accept all, 1: Short sounds only, 2: Reject all", 0, 2).getInt();
    }
}
