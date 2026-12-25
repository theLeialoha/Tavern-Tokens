package dev.leialoha.mods.taverntokens.utils;

import org.apache.maven.artifact.versioning.ArtifactVersion;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.leialoha.mods.taverntokens.TavernTokens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.neoforged.neoforge.client.ClientCommandSourceStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;

public class PlatformHookImpl implements PlatformHook {

    @Override
    public Builder newCreativeTab() {
        return CreativeModeTab.builder();
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null && connection.hasChannel(payload.type())) connection.send(new ServerboundCustomPayloadPacket(payload));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (player.connection.hasChannel(payload.type())) PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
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
    public <S> LiteralArgumentBuilder<S> clientCommandLiteral(String name) {
        return (LiteralArgumentBuilder<S>) Commands.literal(name);
    }

    @Override
    public <S, T> RequiredArgumentBuilder<S, T> clientCommandArgument(String name, ArgumentType<T> argumentType) {
        return (RequiredArgumentBuilder<S, T>) Commands.argument(name, argumentType);
    }

    @Override
    public <S> void sendFeedback(CommandContext<S> context, Component message) {
        if (context.getSource() instanceof ClientCommandSourceStack source)
            source.sendSuccess(() -> message, false);
    }

    @Override
    public <S> void sendFeedbackError(CommandContext<S> context, Component message) {
        if (context.getSource() instanceof ClientCommandSourceStack source)
            source.sendFailure(message);
    }

}
