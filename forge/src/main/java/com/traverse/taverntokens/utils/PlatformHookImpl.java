package com.traverse.taverntokens.utils;

import org.apache.maven.artifact.versioning.ArtifactVersion;

import com.traverse.taverntokens.TavernTokens;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModInfo;

public class PlatformHookImpl implements PlatformHook {

    @Override
    public Builder newCreativeTab() {
        return CreativeModeTab.builder();
    }

    @Override
    public String getVersion() {
        return ModList.get()
            .getModContainerById(TavernTokens.MOD_ID)
            .map(ModContainer::getModInfo)
            .map(IModInfo::getVersion)
            .map(ArtifactVersion::toString)
            .orElse(null);
    }

    @Override
    public String getMinecraftVersion() {
        return ModList.get()
            .getModFileById("minecraft")
            .versionString();
    }

}
