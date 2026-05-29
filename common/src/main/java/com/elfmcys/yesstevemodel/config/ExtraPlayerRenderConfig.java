package com.elfmcys.yesstevemodel.config;

import net.minecraftforge.common.config.Configuration;

public class ExtraPlayerRenderConfig {

    private static final String CATEGORY = "extra_player_render";

    public static boolean DISABLE_PLAYER_RENDER = false;
    public static int PLAYER_POS_X = 10;
    public static int PLAYER_POS_Y = 10;
    public static double PLAYER_SCALE = 40.0d;
    public static double PLAYER_YAW_OFFSET = 5.0d;

    public static void init(Configuration config) {
        DISABLE_PLAYER_RENDER = config.get(CATEGORY, "DisablePlayerRender", false,
                "Whether to display player").getBoolean();
        PLAYER_POS_X = config.get(CATEGORY, "PlayerPosX", 10,
                "Player position x in screen", 0, Integer.MAX_VALUE).getInt();
        PLAYER_POS_Y = config.get(CATEGORY, "PlayerPosY", 10,
                "Player position y in screen", 0, Integer.MAX_VALUE).getInt();
        PLAYER_SCALE = config.get(CATEGORY, "PlayerScale", 40.0d,
                "Player scale in screen", 8.0d, 360.0d).getDouble();
        PLAYER_YAW_OFFSET = config.get(CATEGORY, "PlayerYawOffset", 5.0d,
                "Player yaw offset in screen").getDouble();
    }

    public static void save(Configuration config) {
        config.get(CATEGORY, "DisablePlayerRender", false,
                "Whether to display player").set(DISABLE_PLAYER_RENDER);
        config.get(CATEGORY, "PlayerPosX", 10,
                "Player position x in screen", 0, Integer.MAX_VALUE).set(PLAYER_POS_X);
        config.get(CATEGORY, "PlayerPosY", 10,
                "Player position y in screen", 0, Integer.MAX_VALUE).set(PLAYER_POS_Y);
        config.get(CATEGORY, "PlayerScale", 40.0d,
                "Player scale in screen", 8.0d, 360.0d).set(PLAYER_SCALE);
        config.get(CATEGORY, "PlayerYawOffset", 5.0d,
                "Player yaw offset in screen").set(PLAYER_YAW_OFFSET);
    }
}
