package com.elfmcys.yesstevemodel.client.upload;

import net.minecraft.util.ResourceLocation;

import java.util.Optional;

public interface IResourceLocatable {
    Optional<ResourceLocation> getResourceLocation();
}