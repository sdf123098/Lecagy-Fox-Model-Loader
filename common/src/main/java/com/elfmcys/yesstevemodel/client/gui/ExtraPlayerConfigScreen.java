package com.elfmcys.yesstevemodel.client.gui;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.config.ExtraPlayerRenderConfig;
import com.elfmcys.yesstevemodel.config.GeneralConfig;
import com.elfmcys.yesstevemodel.config.LoadingStateConfig;
import net.minecraft.util.text.TextComponentString;
import org.jetbrains.annotations.Nullable;
import rip.ysm.gui.Option;
import rip.ysm.gui.OptionGroup;
import rip.ysm.gui.OptionScreen;
import rip.ysm.gui.components.BooleanOptionRow;
import rip.ysm.gui.components.EnumOptionRow;
import rip.ysm.gui.components.SliderOptionRow;

public class ExtraPlayerConfigScreen extends OptionScreen {

    public ExtraPlayerConfigScreen(@Nullable PlayerModelScreen modelScreen) {
        super(new TextComponentString("OpenYSM"), modelScreen);
    }

    @Override
    protected void registerGroups() {
        OptionGroup general = new OptionGroup("general")
                .add(new SliderOptionRow(0, 0, 0, 22, Option.ofDouble("sound_volume", () -> GeneralConfig.SOUND_VOLUME, value -> GeneralConfig.SOUND_VOLUME = value), 0.0d, 100.0d, 1.0d, "%"))
                .add(new BooleanOptionRow(0, 0, 0, 22, Option.ofBoolean("disable_self_model", () -> GeneralConfig.DISABLE_SELF_MODEL, value -> GeneralConfig.DISABLE_SELF_MODEL = value)))
                .add(new BooleanOptionRow(0, 0, 0, 22, Option.ofBoolean("disable_other_model", () -> GeneralConfig.DISABLE_OTHER_MODEL, value -> GeneralConfig.DISABLE_OTHER_MODEL = value)))
                .add(new BooleanOptionRow(0, 0, 0, 22, Option.ofBoolean("disable_self_hands", () -> GeneralConfig.DISABLE_SELF_HANDS, value -> GeneralConfig.DISABLE_SELF_HANDS = value)));

        OptionGroup rendering = new OptionGroup("rendering")
                .add(new BooleanOptionRow(0, 0, 0, 22, Option.ofBoolean("disable_player_render", () -> ExtraPlayerRenderConfig.DISABLE_PLAYER_RENDER, value -> ExtraPlayerRenderConfig.DISABLE_PLAYER_RENDER = value)))
                .add(new BooleanOptionRow(0, 0, 0, 22, Option.ofBoolean("disable_projectile_model", () -> GeneralConfig.DISABLE_PROJECTILE_MODEL, value -> GeneralConfig.DISABLE_PROJECTILE_MODEL = value)))
                .add(new BooleanOptionRow(0, 0, 0, 22, Option.ofBoolean("disable_vehicle_model", () -> GeneralConfig.DISABLE_VEHICLE_MODEL, value -> GeneralConfig.DISABLE_VEHICLE_MODEL = value)))
                .add(new BooleanOptionRow(0, 0, 0, 22, Option.ofBoolean("disable_external_first_person_anim", () -> GeneralConfig.DISABLE_EXTERNAL_FP_ANIM, value -> GeneralConfig.DISABLE_EXTERNAL_FP_ANIM = value)));

        OptionGroup performance = new OptionGroup("performance")
                .add(new BooleanOptionRow(0, 0, 0, 22, Option.ofBoolean("use_compatibility_renderer", () -> GeneralConfig.USE_COMPATIBILITY_RENDERER, value -> GeneralConfig.USE_COMPATIBILITY_RENDERER = value)))
                .add(new BooleanOptionRow(0, 0, 0, 22, Option.ofBoolean("use_gpu_renderer", () -> GeneralConfig.USE_GPU_RENDERER, value -> GeneralConfig.USE_GPU_RENDERER = value)));

        OptionGroup misc = new OptionGroup("misc")
                .add(new BooleanOptionRow(0, 0, 0, 22, Option.ofBoolean("print_animation_roulette_msg", () -> GeneralConfig.PRINT_ANIMATION_ROULETTE_MSG, value -> GeneralConfig.PRINT_ANIMATION_ROULETTE_MSG = value)))
                .add(new BooleanOptionRow(0, 0, 0, 22, Option.ofBoolean("disable_loading_state_screen", () -> LoadingStateConfig.DISABLE_LOADING_STATE_SCREEN, value -> LoadingStateConfig.DISABLE_LOADING_STATE_SCREEN = value)))
                .add(new EnumOptionRow<>(0, 0, 0, 22, Option.ofEnum("loading_state_position", () -> LoadingStateConfig.LOADING_STATE_POSITION, value -> LoadingStateConfig.LOADING_STATE_POSITION = value), LoadingStateConfig.Position.values()))
                .add(new EnumOptionRow<>(0, 0, 0, 22, Option.ofEnum("roulette_settings_mode", () -> GeneralConfig.ROULETTE_SETTINGS_MODE, value -> GeneralConfig.ROULETTE_SETTINGS_MODE = value), GeneralConfig.RouletteSettingsMode.values()))
                .add(new EnumOptionRow<>(0, 0, 0, 22, Option.ofEnum("roulette_mode", () -> GeneralConfig.ROULETTE_MODE, value -> GeneralConfig.ROULETTE_MODE = value), GeneralConfig.RouletteMode.values()))
                .add(new EnumOptionRow<>(0, 0, 0, 22, Option.ofEnum("texture_screen_mode", () -> GeneralConfig.TEXTURE_SCREEN_MODE, value -> GeneralConfig.TEXTURE_SCREEN_MODE = value), GeneralConfig.TextureScreenMode.values()))
                .add(new EnumOptionRow<>(0, 0, 0, 22, Option.ofEnum("model_info_screen_mode", () -> GeneralConfig.MODEL_INFO_SCREEN_MODE, value -> GeneralConfig.MODEL_INFO_SCREEN_MODE = value), GeneralConfig.ModelInfoScreenMode.values()))
                .add(new BooleanOptionRow(0, 0, 0, 22, Option.ofBoolean("blur_gui", () -> GeneralConfig.BLUR_GUI, value -> GeneralConfig.BLUR_GUI = value)));

        groups.add(general);
        groups.add(rendering);
        groups.add(performance);
        groups.add(misc);
    }

    @Override
    protected void onApply() {
        super.onApply();
        YesSteveModel.saveConfig();
    }
}
