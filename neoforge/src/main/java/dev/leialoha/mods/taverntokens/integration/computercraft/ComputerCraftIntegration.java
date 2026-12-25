package dev.leialoha.mods.taverntokens.integration.computercraft;

import dev.leialoha.mods.taverntokens.registry.ModBlockEntities;

import dan200.computercraft.api.peripheral.PeripheralCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public final class ComputerCraftIntegration {

    private ComputerCraftIntegration() {}

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(PeripheralCapability.get(), ModBlockEntities.WALLET_KIOSK.get(), (kiosk, side) -> new KioskPeripheral(kiosk));
    }
}
