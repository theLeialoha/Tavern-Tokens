package dev.leialoha.mods.taverntokens.interfaces;

import dev.leialoha.mods.taverntokens.wallet.WalletInventory;

public interface PlayerWithBagInventory {

    public WalletInventory walletInventory = null;

    default WalletInventory getWalletInventory() {
        return null;
    }

}
