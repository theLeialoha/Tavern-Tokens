package dev.leialoha.mods.taverntokens.utils;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.network.chat.Component;
//? if >=1.21 {
/*import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
*///?}
import net.minecraft.world.item.CreativeModeTab;

public interface PlatformHook {

    static PlatformHook get() {
        return PlatformHandler.HOOK;
    }

    default ModLoader getLoader() {
        return ModLoader.get();
    }

    String getVersion();
    String getMinecraftVersion();
    boolean isModLoaded(String modId);

    CreativeModeTab.Builder newCreativeTab();

    //? if >=1.21 {
    /*void sendToServer(CustomPacketPayload payload);
    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);
    *///?}

    <S> LiteralArgumentBuilder<S> clientCommandLiteral(String name);
    <S, T> RequiredArgumentBuilder<S, T> clientCommandArgument(String name, ArgumentType<T> argumentType);

    <S> void sendFeedback(CommandContext<S> context, Component message);
    <S> void sendFeedbackError(CommandContext<S> context, Component message);

    class PlatformHandler {
        protected static final PlatformHook HOOK = detectPlatform();

        private static PlatformHook detectPlatform() {
            try {
                String packageName = PlatformHandler.class.getPackageName();
                Class<?> clazz = Class.forName(packageName + "." + "PlatformHookImpl");
                if (!PlatformHook.class.isAssignableFrom(clazz))
                    throw new IllegalAccessError("Class \"" + clazz + "\" does not implment " + PlatformHook.class.getSimpleName());
                return (PlatformHook) clazz.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

}
