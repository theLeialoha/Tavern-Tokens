package dev.leialoha.mods.taverntokens.utils;

import org.apache.maven.artifact.versioning.ArtifactVersion;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.leialoha.mods.taverntokens.TavernTokens;

import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.minecraftforge.client.ClientCommandSourceStack;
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

    @Override
    public LiteralArgumentBuilder<? extends SharedSuggestionProvider> clientCommandLiteral(String name) {
        return Commands.literal(name);
    }

    @Override
    public <S extends SharedSuggestionProvider, T> RequiredArgumentBuilder<S, T> clientCommandArgument(String name, ArgumentType<T> argumentType) {
        return (RequiredArgumentBuilder<S, T>) Commands.argument(name, argumentType);
    }

    @Override
    public <S extends SharedSuggestionProvider> void sendFeedback(CommandContext<S> context, Component message) {
        if (context.getSource() instanceof ClientCommandSourceStack source)
            source.sendSuccess(() -> message, false);
    }

    @Override
    public <S extends SharedSuggestionProvider> void sendFeedbackError(CommandContext<S> context, Component message) {
        if (context.getSource() instanceof ClientCommandSourceStack source)
            source.sendFailure(message);
    }

}
