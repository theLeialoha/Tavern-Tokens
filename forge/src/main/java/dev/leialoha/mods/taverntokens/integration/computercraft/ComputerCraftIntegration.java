package dev.leialoha.mods.taverntokens.integration.computercraft;

import dev.leialoha.mods.taverntokens.kiosk.KioskBlockEntity;

import dan200.computercraft.api.ForgeComputerCraftAPI;
import net.minecraftforge.common.util.LazyOptional;

public final class ComputerCraftIntegration {

    private ComputerCraftIntegration() {}

    public static void register() {
        ForgeComputerCraftAPI.registerPeripheralProvider((level, pos, side) ->
            level.getBlockEntity(pos) instanceof KioskBlockEntity kiosk ? LazyOptional.of(() -> new KioskPeripheral(kiosk)) : LazyOptional.empty());
    }
}
