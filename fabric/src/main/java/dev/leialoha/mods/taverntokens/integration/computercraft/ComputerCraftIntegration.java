package dev.leialoha.mods.taverntokens.integration.computercraft;

import dev.leialoha.mods.taverntokens.registry.ModBlockEntities;

import dan200.computercraft.api.peripheral.PeripheralLookup;

public final class ComputerCraftIntegration {

    private ComputerCraftIntegration() {}

    public static void register() {
        PeripheralLookup.get().registerForBlockEntity((kiosk, side) -> new KioskPeripheral(kiosk), ModBlockEntities.WALLET_KIOSK.get());
    }
}
