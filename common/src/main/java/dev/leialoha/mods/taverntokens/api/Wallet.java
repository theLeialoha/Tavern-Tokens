package dev.leialoha.mods.taverntokens.api;

import java.util.Map;

import dev.leialoha.mods.taverntokens.wallet.PlayerWallet;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

public interface Wallet {

    static Wallet of(ServerPlayer player) {
        return new PlayerWallet(player);
    }

    boolean accepts(Item currency);

    long count(Item currency);

    Map<Item, Long> contents();

    long deposit(Item currency, long amount);

    boolean withdraw(Item currency, long amount);
}
