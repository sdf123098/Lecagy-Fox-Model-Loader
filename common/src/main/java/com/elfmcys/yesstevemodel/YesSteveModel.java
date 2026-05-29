package com.elfmcys.yesstevemodel;

import com.elfmcys.yesstevemodel.config.GeneralConfig;
import com.elfmcys.yesstevemodel.config.ServerConfig;
import com.elfmcys.yesstevemodel.event.YsmEventBootstrap;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

public class YesSteveModel {

    public static final String MOD_ID = "yes_steve_model";

    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

    private static Configuration config;

    private static boolean available = true;

    private static String errorMessage = "";

    private YesSteveModel() {
    }

    public static void init() {
        LOGGER.info("Initializing OpenYSM Legacy");
        try {
            initConfig();
            NetworkHandler.init();
            YsmEventBootstrap.register();
            setAvailable(true, "");
        } catch (RuntimeException e) {
            setAvailable(false, e.getMessage());
            throw e;
        }
    }

    private static void initConfig() {
        File configDir = Loader.instance().getConfigDir();
        config = new Configuration(new File(configDir, "openysm.cfg"));
        GeneralConfig.init(config);
        ServerConfig.init(config);
        if (config.hasChanged()) {
            config.save();
        }
    }

    public static Configuration getConfig() {
        return config;
    }

    public static void saveConfig() {
        if (config == null) {
            return;
        }
        GeneralConfig.save(config);
        if (config.hasChanged()) {
            config.save();
        }
    }

    public static boolean isAvailable() {
        return available;
    }

    public static boolean isOnAndroid() {
        return false;
    }

    public static void sendUnavailableMessage() {
        LOGGER.warn("OpenYSM is not available: {}", getErrorMessage());
    }

    public static net.minecraft.util.text.ITextComponent getUnavailableComponent() {
        return new net.minecraft.util.text.TextComponentString("OpenYSM is not available: " + getErrorMessage());
    }

    public static String getErrorMessage() {
        return errorMessage == null || errorMessage.isEmpty() ? "Unknown error" : errorMessage;
    }

    public static void setAvailable(boolean available, String errorMessage) {
        YesSteveModel.available = available;
        YesSteveModel.errorMessage = errorMessage;
    }
}
