package dev.leialoha.mods.taverntokens.wallet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.ItemData;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class RegisteredItems {

    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static volatile Map<Item, Entry> resolved;

    private RegisteredItems() {}

    public static synchronized void register(Supplier<? extends Item> item, boolean coin, ItemData data) {
        ENTRIES.add(new Entry(Objects.requireNonNull(item, "item"), coin, Objects.requireNonNull(data, "data")));
        resolved = null;
    }

    public static boolean contains(Item item) {
        return resolved().containsKey(item);
    }

    public static boolean isCoin(Item item) {
        Entry entry = resolved().get(item);
        return entry != null && entry.coin;
    }

    public static ItemData data(Item item) {
        Entry entry = resolved().get(item);
        return entry == null ? ItemData.SERVER_CONFIG : entry.data;
    }

    private static Map<Item, Entry> resolved() {
        Map<Item, Entry> items = resolved;
        return items == null ? resolve() : items;
    }

    private static synchronized Map<Item, Entry> resolve() {
        if (resolved != null) return resolved;
        Map<Item, Entry> items = new HashMap<>();
        for (Entry entry : ENTRIES) {
            Item item = find(entry.item);
            if (item != null) items.put(item, entry);
            else TavernTokens.LOGGER.error("Skipping a registered coin or item that does not exist");
        }
        resolved = Map.copyOf(items);
        return resolved;
    }

    static Item find(Supplier<? extends Item> supplier) {
        try {
            Item item = supplier.get();
            return item == Items.AIR ? null : item;
        } catch (RuntimeException e) {
            TavernTokens.LOGGER.error("Cannot get a registered coin or item", e);
            return null;
        }
    }

    private record Entry(Supplier<? extends Item> item, boolean coin, ItemData data) {}
}
