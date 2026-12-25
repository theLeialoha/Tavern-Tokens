package dev.leialoha.mods.taverntokens.registry;

import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

public class NeoForgeModKeybinds extends ModKeybinds {

    public static void registerKeybinds(RegisterKeyMappingsEvent event) {
        //? if >=26.1
        //event.registerCategory(CATEGORY);
        event.register(ModKeybinds.OPEN_WALLET);
    }
}
