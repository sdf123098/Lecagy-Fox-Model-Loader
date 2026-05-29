package com.elfmcys.yesstevemodel.config;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

public class GeneralConfig {

    private static final String CATEGORY_GENERAL = "general";
    private static final String CATEGORY_INTEGRATION = "integration";

    public static boolean DISCLAIMER_SHOW = false;
    public static boolean PRINT_ANIMATION_ROULETTE_MSG = false;
    public static boolean DISABLE_SELF_MODEL = false;
    public static boolean DISABLE_OTHER_MODEL = false;
    public static boolean DISABLE_SELF_HANDS = false;
    public static boolean DISABLE_PROJECTILE_MODEL = false;
    public static boolean DISABLE_VEHICLE_MODEL = false;
    public static boolean DISABLE_EXTERNAL_FP_ANIM = false;
    public static boolean USE_COMPATIBILITY_RENDERER = false;
    public static boolean USE_GPU_RENDERER = false;
    public static boolean BLUR_GUI = true;
    public static boolean SHOW_MODEL_ID_FIRST = false;
    public static double SOUND_VOLUME = 100.0d;

    public static RouletteSettingsMode ROULETTE_SETTINGS_MODE = RouletteSettingsMode.MODERN;
    public static RouletteMode ROULETTE_MODE = RouletteMode.CLASSIC;
    public static TextureScreenMode TEXTURE_SCREEN_MODE = TextureScreenMode.MODERN;
    public static ModelInfoScreenMode MODEL_INFO_SCREEN_MODE = ModelInfoScreenMode.MODERN;

    public static boolean SOPHISTICATEDBACKPACK = true;
    public static boolean PARCOOL = true;

    public enum RouletteSettingsMode { MODERN, CLASSIC }
    public enum RouletteMode { MODERN, CLASSIC }
    public enum TextureScreenMode { MODERN, CLASSIC }
    public enum ModelInfoScreenMode { MODERN, CLASSIC }

    public static boolean effectiveModernRoulette() {
        return ROULETTE_MODE == RouletteMode.MODERN && ROULETTE_SETTINGS_MODE == RouletteSettingsMode.MODERN;
    }

    public static void init(Configuration config) {
        DISCLAIMER_SHOW = config.get(CATEGORY_GENERAL, "DisclaimerShow", false,
                "Whether to display disclaimer GUI").getBoolean();
        PRINT_ANIMATION_ROULETTE_MSG = config.get(CATEGORY_GENERAL, "PrintAnimationRouletteMsg", false,
                "Whether to print animation roulette play message").getBoolean();
        DISABLE_SELF_MODEL = config.get(CATEGORY_GENERAL, "DisableSelfModel", false,
                "Prevents rendering of self player's model").getBoolean();
        DISABLE_OTHER_MODEL = config.get(CATEGORY_GENERAL, "DisableOtherModel", false,
                "Prevents rendering of other player's model").getBoolean();
        DISABLE_SELF_HANDS = config.get(CATEGORY_GENERAL, "DisableSelfHands", false,
                "Prevents rendering of self player's hand").getBoolean();
        DISABLE_PROJECTILE_MODEL = config.get(CATEGORY_GENERAL, "DisableProjectileModel", false,
                "Prevents rendering of projectile model").getBoolean();
        DISABLE_VEHICLE_MODEL = config.get(CATEGORY_GENERAL, "DisableVehicleModel", false,
                "Prevents rendering of vehicle model").getBoolean();
        DISABLE_EXTERNAL_FP_ANIM = config.get(CATEGORY_GENERAL, "DisableExternalFirstPersonAnim", false,
                "Disable first person animation from other mods").getBoolean();
        USE_COMPATIBILITY_RENDERER = config.get(CATEGORY_GENERAL, "UseCompatibilityRenderer", false,
                "If rendering errors occur, try turning on this").getBoolean();
        USE_GPU_RENDERER = config.get(CATEGORY_GENERAL, "UseGpuRenderer", false,
                "Use GPU renderer (not available on 1.12.2)").getBoolean();
        BLUR_GUI = config.get(CATEGORY_GENERAL, "BlurGui", true, "Enable GUI blur").getBoolean();
        SHOW_MODEL_ID_FIRST = config.get(CATEGORY_GENERAL, "ShowModelIdFirst", false,
                "Display model ID first in model selection screen").getBoolean();
        SOUND_VOLUME = config.get(CATEGORY_GENERAL, "SoundVolume", 100.0d,
                "Volume when animation is played", 0.0d, 100.0d).getDouble();

        ROULETTE_SETTINGS_MODE = getEnum(config, CATEGORY_GENERAL, "RouletteSettingsMode",
                RouletteSettingsMode.MODERN, RouletteSettingsMode.class);
        ROULETTE_MODE = getEnum(config, CATEGORY_GENERAL, "RouletteMode",
                RouletteMode.CLASSIC, RouletteMode.class);
        TEXTURE_SCREEN_MODE = getEnum(config, CATEGORY_GENERAL, "TextureScreenMode",
                TextureScreenMode.MODERN, TextureScreenMode.class);
        MODEL_INFO_SCREEN_MODE = getEnum(config, CATEGORY_GENERAL, "ModelInfoScreenMode",
                ModelInfoScreenMode.MODERN, ModelInfoScreenMode.class);

        SOPHISTICATEDBACKPACK = config.get(CATEGORY_INTEGRATION, "SophisticatedBackpack", true,
                "Enable Sophisticated Backpacks compatibility").getBoolean();
        PARCOOL = config.get(CATEGORY_INTEGRATION, "Parcool", true,
                "Enable ParCool compatibility").getBoolean();

        ExtraPlayerRenderConfig.init(config);
        LoadingStateConfig.init(config);
    }

    public static void save(Configuration config) {
        config.get(CATEGORY_GENERAL, "DisclaimerShow", false,
                "Whether to display disclaimer GUI").set(DISCLAIMER_SHOW);
        config.get(CATEGORY_GENERAL, "PrintAnimationRouletteMsg", false,
                "Whether to print animation roulette play message").set(PRINT_ANIMATION_ROULETTE_MSG);
        config.get(CATEGORY_GENERAL, "DisableSelfModel", false,
                "Prevents rendering of self player's model").set(DISABLE_SELF_MODEL);
        config.get(CATEGORY_GENERAL, "DisableOtherModel", false,
                "Prevents rendering of other player's model").set(DISABLE_OTHER_MODEL);
        config.get(CATEGORY_GENERAL, "DisableSelfHands", false,
                "Prevents rendering of self player's hand").set(DISABLE_SELF_HANDS);
        config.get(CATEGORY_GENERAL, "DisableProjectileModel", false,
                "Prevents rendering of projectile model").set(DISABLE_PROJECTILE_MODEL);
        config.get(CATEGORY_GENERAL, "DisableVehicleModel", false,
                "Prevents rendering of vehicle model").set(DISABLE_VEHICLE_MODEL);
        config.get(CATEGORY_GENERAL, "DisableExternalFirstPersonAnim", false,
                "Disable first person animation from other mods").set(DISABLE_EXTERNAL_FP_ANIM);
        config.get(CATEGORY_GENERAL, "UseCompatibilityRenderer", false,
                "If rendering errors occur, try turning on this").set(USE_COMPATIBILITY_RENDERER);
        config.get(CATEGORY_GENERAL, "UseGpuRenderer", false,
                "Use GPU renderer (not available on 1.12.2)").set(USE_GPU_RENDERER);
        config.get(CATEGORY_GENERAL, "BlurGui", true, "Enable GUI blur").set(BLUR_GUI);
        config.get(CATEGORY_GENERAL, "ShowModelIdFirst", false,
                "Display model ID first in model selection screen").set(SHOW_MODEL_ID_FIRST);
        config.get(CATEGORY_GENERAL, "SoundVolume", 100.0d,
                "Volume when animation is played", 0.0d, 100.0d).set(SOUND_VOLUME);

        setEnum(config, CATEGORY_GENERAL, "RouletteSettingsMode", ROULETTE_SETTINGS_MODE, RouletteSettingsMode.class);
        setEnum(config, CATEGORY_GENERAL, "RouletteMode", ROULETTE_MODE, RouletteMode.class);
        setEnum(config, CATEGORY_GENERAL, "TextureScreenMode", TEXTURE_SCREEN_MODE, TextureScreenMode.class);
        setEnum(config, CATEGORY_GENERAL, "ModelInfoScreenMode", MODEL_INFO_SCREEN_MODE, ModelInfoScreenMode.class);

        config.get(CATEGORY_INTEGRATION, "SophisticatedBackpack", true,
                "Enable Sophisticated Backpacks compatibility").set(SOPHISTICATEDBACKPACK);
        config.get(CATEGORY_INTEGRATION, "Parcool", true,
                "Enable ParCool compatibility").set(PARCOOL);

        ExtraPlayerRenderConfig.save(config);
        LoadingStateConfig.save(config);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Enum<T>> T getEnum(Configuration config, String category, String key,
                                                  T defaultValue, Class<T> enumClass) {
        Property prop = config.get(category, key, defaultValue.name(),
                "Valid values: " + java.util.Arrays.toString(enumClass.getEnumConstants()));
        try {
            return (T) Enum.valueOf(enumClass, prop.getString());
        } catch (IllegalArgumentException e) {
            return defaultValue;
        }
    }

    private static <T extends Enum<T>> void setEnum(Configuration config, String category, String key,
                                                   T value, Class<T> enumClass) {
        config.get(category, key, value.name(),
                "Valid values: " + java.util.Arrays.toString(enumClass.getEnumConstants())).set(value.name());
    }
}
