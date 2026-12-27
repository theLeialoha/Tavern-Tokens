package dev.leialoha.mods.taverntokens.wallet;

import dev.leialoha.mods.taverntokens.api.Wallet;

import net.minecraft.world.item.Item;

public record CoinExchange(Item from, long price, Item to, long reward, int reduction) {

    public static final int FULL_REDUCTION = 10000;

    public CoinExchange(Item from, long price, Item to, long reward) {
        this(from, price, to, reward, 0);
    }

    public boolean isReverseOf(CoinExchange other) {
        return from == other.to && price == other.reward && to == other.from && reward == other.price;
    }

    public static long times(long amount, long price, long reward) {
        if (amount <= 0 || price <= 0 || reward <= 0) return 0;
        return Math.min(amount / price, Long.MAX_VALUE / reward);
    }

    public static long received(long times, long reward, int reduction) {
        long total = times * reward;
        long kept = FULL_REDUCTION - reduction;
        return total / FULL_REDUCTION * kept + total % FULL_REDUCTION * kept / FULL_REDUCTION;
    }

    public static long minimum(long price, long reward, int reduction) {
        if (reduction == 0 || reward >= FULL_REDUCTION) return price;
        long kept = reward * (FULL_REDUCTION - reduction);
        return (FULL_REDUCTION + kept - 1) / kept * price;
    }

    public boolean exchange(Wallet wallet, long amount) {
        long times = times(amount, price, reward);
        long received = received(times, reward, reduction);
        if (received == 0 || !wallet.accepts(to) || !wallet.withdraw(from, times * price)) return false;
        long deposited = wallet.deposit(to, received);
        if (deposited == received) return true;
        if (deposited > 0) wallet.withdraw(to, deposited);
        wallet.deposit(from, times * price);
        return false;
    }
}
