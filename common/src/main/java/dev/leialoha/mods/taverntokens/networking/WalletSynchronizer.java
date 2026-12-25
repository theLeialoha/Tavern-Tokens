package dev.leialoha.mods.taverntokens.networking;

//? if >=1.21 {
/*import java.util.List;

import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;
import dev.leialoha.mods.taverntokens.wallet.WalletSlot;

import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerSynchronizer;
//? if >=26.1
//import net.minecraft.world.inventory.RemoteSlot;
import net.minecraft.world.item.ItemStack;

public record WalletSynchronizer(ServerPlayer player, ContainerSynchronizer original) implements ContainerSynchronizer {

    @Override
    //? if >=26.1 {
    /^public void sendInitialData(AbstractContainerMenu menu, List<ItemStack> stacks, ItemStack carried, int[] data) {
    ^///?} else {
    public void sendInitialData(AbstractContainerMenu menu, NonNullList<ItemStack> stacks, ItemStack carried, int[] data) {
    //?}
        original.sendInitialData(menu, stacks, carried, data);
        for (int slot = 0; slot < menu.slots.size(); slot++) {
            if (menu.getSlot(slot) instanceof WalletSlot walletSlot) sendWalletSlot(slot, walletSlot);
        }
    }

    @Override
    public void sendSlotChange(AbstractContainerMenu menu, int slot, ItemStack stack) {
        if (menu.getSlot(slot) instanceof WalletSlot walletSlot) sendWalletSlot(slot, walletSlot);
        else original.sendSlotChange(menu, slot, stack);
    }

    @Override
    public void sendCarriedChange(AbstractContainerMenu menu, ItemStack stack) {
        original.sendCarriedChange(menu, stack);
    }

    @Override
    public void sendDataChange(AbstractContainerMenu menu, int property, int value) {
        original.sendDataChange(menu, property, value);
    }

    //? if >=26.1 {
    /^@Override
    public RemoteSlot createSlot() {
        return original.createSlot();
    }
    ^///?}

    private void sendWalletSlot(int slot, WalletSlot walletSlot) {
        WalletItemStack stack = (WalletItemStack) walletSlot.getItem();
        PacketHandler.updateWalletSlot(player, slot, stack.write(player.level().registryAccess()));
    }
}
*///?}
