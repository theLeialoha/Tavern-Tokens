package dev.leialoha.mods.taverntokens.utils;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.leialoha.mods.taverntokens.TavernTokens;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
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

    @Override
    public LiteralArgumentBuilder<? extends SharedSuggestionProvider> clientCommandLiteral(String name) {
        return ClientCommandManager.literal(name);
    }

    @Override
    public <S extends SharedSuggestionProvider, T> RequiredArgumentBuilder<S, T> clientCommandArgument(String name, ArgumentType<T> argumentType) {
        return (RequiredArgumentBuilder<S, T>) ClientCommandManager.argument(name, argumentType);
    }

    @Override
    public <S extends SharedSuggestionProvider> void sendFeedback(CommandContext<S> context, Component message) {
        if (context.getSource() instanceof FabricClientCommandSource source)
            source.sendFeedback(message);
    }

    @Override
    public <S extends SharedSuggestionProvider> void sendFeedbackError(CommandContext<S> context, Component message) {
        if (context.getSource() instanceof FabricClientCommandSource source)
            source.sendError(message);
    }

}
