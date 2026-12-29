package dev.leialoha.mods.taverntokens.api;

import java.util.function.Supplier;

import dev.leialoha.mods.taverntokens.wallet.RegisteredExchanges;
import dev.leialoha.mods.taverntokens.wallet.RegisteredItems;

import net.minecraft.resources.ResourceLocation;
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

    public static void registerExchange(ResourceLocation id, Exchange exchange) {
        RegisteredExchanges.register(id, exchange);
    }

    public static void replaceExchange(ResourceLocation id, Exchange exchange) {
        RegisteredExchanges.replace(id, exchange);
    }

    public static void removeExchange(ResourceLocation id) {
        RegisteredExchanges.remove(id);
    }
}
