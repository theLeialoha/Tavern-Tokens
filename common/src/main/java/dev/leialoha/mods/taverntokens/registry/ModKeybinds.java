package dev.leialoha.mods.taverntokens.registry;

import com.mojang.blaze3d.platform.InputConstants;
import dev.leialoha.mods.taverntokens.TavernTokens;

import net.minecraft.client.KeyMapping;

public abstract class ModKeybinds {

    //? if >=26.1
    //public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(TavernTokens.id("main"));

    public static KeyMapping OPEN_WALLET = new KeyMapping(
            "key." + TavernTokens.MOD_ID + ".wallet", // The translation key of the keybinding's name
            InputConstants.Type.KEYSYM, // The type of the keybinding, KEYSYM for keyboard, MOUSE for mouse.
            InputConstants.KEY_R, // The keycode of the key
            //? if >=26.1 {
            /*CATEGORY
            *///?} else {
            "key.category." + TavernTokens.MOD_ID // The translation key of the keybinding's category.
            //?}
    );

    public static void register() {
    }

}
