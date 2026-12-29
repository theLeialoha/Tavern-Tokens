package dev.leialoha.mods.taverntokens.wallet;

import java.util.Comparator;
import java.util.List;

import dev.leialoha.mods.taverntokens.registry.ModTags;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class Currencies {

    private static final long EXACT_LIMIT = 1_000_000_000L;

    private Currencies() {}

    public static List<Item> coins() {
        return BuiltInRegistries.ITEM.stream().filter(Currencies::isCoin).sorted(Comparator.comparing(Currencies::id)).toList();
    }

    public static boolean isCoin(Item item) {
        return new ItemStack(item).is(ModTags.COINS) || RegisteredItems.isCoin(item);
    }

    public static boolean isCurrency(Item item) {
        return new ItemStack(item).is(ModTags.VALID_CURRENCY) || RegisteredItems.contains(item);
    }

    public static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    public static Item find(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location == null ? null : BuiltInRegistries.ITEM.getOptional(location).orElse(null);
    }

    public static Item step(List<Item> coins, Item current, int steps) {
        if (coins.isEmpty()) return null;
        int index = coins.indexOf(current);
        return index < 0 ? coins.get(0) : coins.get(Math.floorMod(index + steps, coins.size()));
    }

    public static String format(long amount) {
        return amount < EXACT_LIMIT ? exact(amount) : shorten(amount);
    }

    public static String exact(long amount) {
        return String.format("%,d", amount);
    }

    public static String shorten(long amount) {
        if (amount >= 1000 && amount < 100_000) return String.format("%.1fK", amount / 100 / 10.0);
        String[] units = {"", "K", "M", "B", "T", "Qa", "Qi"};
        int unit = 0;
        while (amount >= 1000) {
            amount /= 1000;
            unit++;
        }
        return amount + units[unit];
    }
}
