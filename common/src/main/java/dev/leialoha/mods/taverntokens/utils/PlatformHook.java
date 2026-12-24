package dev.leialoha.mods.taverntokens.utils;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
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

    CreativeModeTab.Builder newCreativeTab();

    <S extends SharedSuggestionProvider> LiteralArgumentBuilder<S> clientCommandLiteral(String name);
    <S extends SharedSuggestionProvider, T> RequiredArgumentBuilder<S, T> clientCommandArgument(String name, ArgumentType<T> argumentType);

    <S extends SharedSuggestionProvider> void sendFeedback(CommandContext<S> context, Component message);
    <S extends SharedSuggestionProvider> void sendFeedbackError(CommandContext<S> context, Component message);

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
