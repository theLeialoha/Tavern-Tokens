package dev.leialoha.mods.taverntokens.utils;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.leialoha.mods.taverntokens.TavernTokens;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
*///?} else {
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
//?}
//? if >=1.21 {
/*import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
*///?}
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab.Builder;

public class PlatformHookImpl implements PlatformHook {

    @Override
    public Builder newCreativeTab() {
        //? if >=26.1 {
        /*return FabricCreativeModeTab.builder();
        *///?} else {
        return FabricItemGroup.builder();
        //?}
    }

    //? if >=1.21 {
    /*@Override
    public void sendToServer(CustomPacketPayload payload) {
        if (ClientPlayNetworking.canSend(payload.type())) ClientPlayNetworking.send(payload);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (ServerPlayNetworking.canSend(player, payload.type())) ServerPlayNetworking.send(player, payload);
    }
    *///?}

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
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
    public <S> LiteralArgumentBuilder<S> clientCommandLiteral(String name) {
        return (LiteralArgumentBuilder<S>) ClientCommandManager.literal(name);
    }

    @Override
    public <S, T> RequiredArgumentBuilder<S, T> clientCommandArgument(String name, ArgumentType<T> argumentType) {
        return (RequiredArgumentBuilder<S, T>) ClientCommandManager.argument(name, argumentType);
    }

    @Override
    public <S> void sendFeedback(CommandContext<S> context, Component message) {
        if (context.getSource() instanceof FabricClientCommandSource source)
            source.sendFeedback(message);
    }

    @Override
    public <S> void sendFeedbackError(CommandContext<S> context, Component message) {
        if (context.getSource() instanceof FabricClientCommandSource source)
            source.sendError(message);
    }

}
