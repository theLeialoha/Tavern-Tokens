package dev.leialoha.mods.taverntokens;

import java.nio.file.Path;

import dev.leialoha.mods.taverntokens.commands.TavernTokenCommands;
import dev.leialoha.mods.taverntokens.registry.FabricModKeybinds;
import dev.leialoha.mods.taverntokens.registry.ModCreativeTabs;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.registry.ModMenus;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistrationProvider;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistryEntry;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;

public class FabricTavernTokens extends TavernTokens implements ModInitializer, ClientModInitializer {

    @Override
    public void onInitialize() {
        init();

        register(ModItems.bootStrap());
        register(ModMenus.bootStrap());
        register(ModCreativeTabs.bootStrap());
    }

    @Override
    public void onInitializeClient() {
        initClient();

        FabricModKeybinds.register();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> {
            TavernTokenCommands.register(dispatcher, buildContext);
        });
    }

    @Override
    public Path getConfigFolder() {
        return FabricLoader.getInstance().getConfigDir();
    }

    private static <V> void register(ModRegistrationProvider<V> bootStrap) {
        Registry<V> registery = bootStrap.getRegistery();
        for (ModRegistryEntry<V> entry : bootStrap.getEntries()) {
            Registry.register(registery, entry.location, entry.value);
        }
    }

}