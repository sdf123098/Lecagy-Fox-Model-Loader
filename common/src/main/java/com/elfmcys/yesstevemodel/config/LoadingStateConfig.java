package com.elfmcys.yesstevemodel.config;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

public class LoadingStateConfig {

    private static final String CATEGORY = "loading_state_screen";

    public static boolean DISABLE_LOADING_STATE_SCREEN = false;
    public static Position LOADING_STATE_POSITION = Position.TOP_CENTER;

    public enum Position {
        TOP_LEFT, TOP_CENTER, TOP_RIGHT,
        BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT
    }

    public static void init(Configuration config) {
        DISABLE_LOADING_STATE_SCREEN = config.get(CATEGORY, "DisableLoadingStateScreen", false,
                "Whether to disable loading state screen").getBoolean();

        Property posProp = config.get(CATEGORY, "LoadingStatePosition", Position.TOP_CENTER.name(),
                "Position: TOP_LEFT, TOP_CENTER, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT");
        try {
            LOADING_STATE_POSITION = Position.valueOf(posProp.getString());
        } catch (IllegalArgumentException e) {
            LOADING_STATE_POSITION = Position.TOP_CENTER;
        }
    }

    public static void save(Configuration config) {
        config.get(CATEGORY, "DisableLoadingStateScreen", false,
                "Whether to disable loading state screen").set(DISABLE_LOADING_STATE_SCREEN);
        config.get(CATEGORY, "LoadingStatePosition", Position.TOP_CENTER.name(),
                "Position: TOP_LEFT, TOP_CENTER, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT").set(LOADING_STATE_POSITION.name());
    }
}
