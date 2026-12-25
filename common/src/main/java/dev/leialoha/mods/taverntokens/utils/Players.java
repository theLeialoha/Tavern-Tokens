package dev.leialoha.mods.taverntokens.utils;

import net.minecraft.network.chat.Component;
//? if >=26.1
//import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.player.Player;

public final class Players {

    private Players() {}

    public static boolean isAdmin(Player player) {
        //? if >=26.1 {
        /*return player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        *///?} else {
        return player.hasPermissions(2);
        //?}
    }

    public static void notify(Player player, Component message) {
        //? if >=26.1 {
        /*player.sendOverlayMessage(message);
        *///?} else {
        player.displayClientMessage(message, true);
        //?}
    }
}
