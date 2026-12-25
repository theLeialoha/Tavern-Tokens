package dev.leialoha.mods.taverntokens.registry;

//? if >=26.1 {
/*import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
*///?} else {
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//?}

public class FabricModKeybinds extends ModKeybinds {

    public static void register() {
        //? if >=26.1 {
        /*KeyMapping.Category.register(CATEGORY.id());
        KeyMappingHelper.registerKeyMapping(ModKeybinds.OPEN_WALLET);
        *///?} else {
        KeyBindingHelper.registerKeyBinding(ModKeybinds.OPEN_WALLET);
        //?}
    }
}
