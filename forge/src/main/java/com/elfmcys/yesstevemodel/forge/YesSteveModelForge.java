package com.elfmcys.yesstevemodel.forge;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.*;
import com.elfmcys.yesstevemodel.client.event.ClientSetupEvent;
import com.elfmcys.yesstevemodel.event.CommandRegistry;
import com.elfmcys.yesstevemodel.event.ServerStartupEvent;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.relauncher.Side;
import javax.annotation.Nullable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = YesSteveModel.MOD_ID,
     name = "Legacy Fox Model Loader",
     version = YesSteveModelForge.VERSION,
     acceptedMinecraftVersions = "[1.12.2,1.13)")
public final class YesSteveModelForge {

    public static final String VERSION = "1.0.0";
    private static final Logger LOGGER = LogManager.getLogger(YesSteveModel.MOD_ID);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LOGGER.info("OpenYSM Legacy pre-initialization");
        registerCapabilities();
        YesSteveModel.init();
    }

    private void registerCapabilities() {
        Capability.IStorage<ModelInfoCapability> modelInfoStorage = new Capability.IStorage<ModelInfoCapability>() {
            @Nullable @Override public NBTBase writeNBT(Capability<ModelInfoCapability> capability, ModelInfoCapability instance, EnumFacing side) { return null; }
            @Override public void readNBT(Capability<ModelInfoCapability> capability, ModelInfoCapability instance, EnumFacing side, NBTBase nbt) {}
        };
        Capability.IStorage<AuthModelsCapability> authStorage = new Capability.IStorage<AuthModelsCapability>() {
            @Nullable @Override public NBTBase writeNBT(Capability<AuthModelsCapability> capability, AuthModelsCapability instance, EnumFacing side) { return null; }
            @Override public void readNBT(Capability<AuthModelsCapability> capability, AuthModelsCapability instance, EnumFacing side, NBTBase nbt) {}
        };
        Capability.IStorage<StarModelsCapability> starStorage = new Capability.IStorage<StarModelsCapability>() {
            @Nullable @Override public NBTBase writeNBT(Capability<StarModelsCapability> capability, StarModelsCapability instance, EnumFacing side) { return null; }
            @Override public void readNBT(Capability<StarModelsCapability> capability, StarModelsCapability instance, EnumFacing side, NBTBase nbt) {}
        };
        Capability.IStorage<VehicleModelCapability> vehicleModelStorage = new Capability.IStorage<VehicleModelCapability>() {
            @Nullable @Override public NBTBase writeNBT(Capability<VehicleModelCapability> capability, VehicleModelCapability instance, EnumFacing side) { return null; }
            @Override public void readNBT(Capability<VehicleModelCapability> capability, VehicleModelCapability instance, EnumFacing side, NBTBase nbt) {}
        };
        Capability.IStorage<ProjectileModelCapability> projModelStorage = new Capability.IStorage<ProjectileModelCapability>() {
            @Nullable @Override public NBTBase writeNBT(Capability<ProjectileModelCapability> capability, ProjectileModelCapability instance, EnumFacing side) { return null; }
            @Override public void readNBT(Capability<ProjectileModelCapability> capability, ProjectileModelCapability instance, EnumFacing side, NBTBase nbt) {}
        };
        Capability.IStorage<PlayerCapability> playerStorage = new Capability.IStorage<PlayerCapability>() {
            @Nullable @Override public NBTBase writeNBT(Capability<PlayerCapability> capability, PlayerCapability instance, EnumFacing side) { return null; }
            @Override public void readNBT(Capability<PlayerCapability> capability, PlayerCapability instance, EnumFacing side, NBTBase nbt) {}
        };
        Capability.IStorage<VehicleCapability> vehicleStorage = new Capability.IStorage<VehicleCapability>() {
            @Nullable @Override public NBTBase writeNBT(Capability<VehicleCapability> capability, VehicleCapability instance, EnumFacing side) { return null; }
            @Override public void readNBT(Capability<VehicleCapability> capability, VehicleCapability instance, EnumFacing side, NBTBase nbt) {}
        };
        Capability.IStorage<ProjectileCapability> projStorage = new Capability.IStorage<ProjectileCapability>() {
            @Nullable @Override public NBTBase writeNBT(Capability<ProjectileCapability> capability, ProjectileCapability instance, EnumFacing side) { return null; }
            @Override public void readNBT(Capability<ProjectileCapability> capability, ProjectileCapability instance, EnumFacing side, NBTBase nbt) {}
        };

        CapabilityManager.INSTANCE.register(ModelInfoCapability.class, modelInfoStorage, ModelInfoCapability::new);
        CapabilityManager.INSTANCE.register(AuthModelsCapability.class, authStorage, AuthModelsCapability::new);
        CapabilityManager.INSTANCE.register(StarModelsCapability.class, starStorage, StarModelsCapability::new);
        CapabilityManager.INSTANCE.register(VehicleModelCapability.class, vehicleModelStorage, VehicleModelCapability::new);
        CapabilityManager.INSTANCE.register(ProjectileModelCapability.class, projModelStorage, ProjectileModelCapability::new);
        CapabilityManager.INSTANCE.register(PlayerCapability.class, playerStorage, () -> { throw new UnsupportedOperationException(); });
        CapabilityManager.INSTANCE.register(VehicleCapability.class, vehicleStorage, () -> { throw new UnsupportedOperationException(); });
        CapabilityManager.INSTANCE.register(ProjectileCapability.class, projStorage, () -> { throw new UnsupportedOperationException(); });
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        LOGGER.info("OpenYSM Legacy initialization");
        if (net.minecraftforge.fml.common.FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            ForgeClientSetupHooks.onClientInit(event);
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        LOGGER.info("OpenYSM Legacy post-initialization");
        if (net.minecraftforge.fml.common.FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            ForgeClientSetupHooks.onClientPostInit(event);
        }
    }

    @Mod.EventHandler
    public void onServerStarting(FMLServerStartingEvent event) {
        CommandRegistry.onServerStarting(event);
    }

    @Mod.EventHandler
    public void onServerAboutToStart(FMLServerAboutToStartEvent event) {
        ServerStartupEvent.onServerAboutToStart(event);
    }

    @Mod.EventHandler
    public void onLoadComplete(FMLLoadCompleteEvent event) {
        if (net.minecraftforge.fml.common.FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            ClientSetupEvent.onClientStarted(event);
        }
    }
}
