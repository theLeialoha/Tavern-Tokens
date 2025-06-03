package com.traverse.taverntokens.utils;

import com.traverse.taverntokens.TavernTokens;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.world.item.CreativeModeTab.Builder;

public class PlatformHookImpl implements PlatformHook {

    @Override
    public Builder newCreativeTab() {
        return FabricItemGroup.builder();
    }

    @Override
    public String getVersion() {
        return FabricLoader.getInstance()
            .getModContainer(TavernTokens.MOD_ID)
            .map(ModContainer::getMetadata)
            .map(ModMetadata::getVersion)
            .map(Version::getFriendlyString)
            .orElse(null);
    }
    
    @Override
    public String getMinecraftVersion() {
        
        return FabricLoader.getInstance()
            .getModContainer("minecraft")
            .map(ModContainer::getMetadata)
            .map(ModMetadata::getVersion)
            .map(Version::getFriendlyString)
            .orElse(null);
    }

}
