package dev.leialoha.mods.taverntokens.api;

import java.util.function.Supplier;

import dev.leialoha.mods.taverntokens.wallet.RegisteredItems;

import net.minecraft.world.item.Item;

public final class TavernTokensApi {

    private TavernTokensApi() {}

    public static void registerCoin(Supplier<? extends Item> coin) {
        registerCoin(coin, ItemData.SERVER_CONFIG);
    }

    public static void registerCoin(Supplier<? extends Item> coin, ItemData data) {
        RegisteredItems.register(coin, true, data);
    }

    public static void registerItem(Supplier<? extends Item> item) {
        registerItem(item, ItemData.SERVER_CONFIG);
    }

    public static void registerItem(Supplier<? extends Item> item, ItemData data) {
        RegisteredItems.register(item, false, data);
    }
}
