package dev.leialoha.mods.taverntokens.kiosk;

import net.minecraft.world.item.Item;

public interface SaleListener {

    void onSale(String buyer, Item coin, long amount);
}
