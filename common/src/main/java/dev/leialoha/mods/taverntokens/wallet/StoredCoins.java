package dev.leialoha.mods.taverntokens.wallet;

import java.util.Map;

import dev.leialoha.mods.taverntokens.item.BagItem;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.utils.Nbt;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class StoredCoins {

    private static final int MAX_LOOSE_STACKS = 9;

    private StoredCoins() {}

    public static ListTag write(Map<Item, Long> coins) {
        ListTag stored = new ListTag();
        coins.forEach((coin, amount) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("id", Currencies.id(coin));
            entry.putLong("Count", amount);
            stored.add(entry);
        });
        return stored;
    }

    public static void read(Map<Item, Long> coins, ListTag stored) {
        coins.clear();
        for (int index = 0; index < stored.size(); index++) {
            CompoundTag entry = Nbt.getCompound(stored, index);
            Item coin = Currencies.find(Nbt.getString(entry, "id"));
            long amount = Nbt.getLong(entry, "Count");
            if (coin != null && amount > 0) coins.put(coin, amount);
        }
    }

    public static void drop(Level level, BlockPos pos, Map<Item, Long> coins) {
        long stacks = 0;
        for (Map.Entry<Item, Long> entry : coins.entrySet()) {
            long size = new ItemStack(entry.getKey()).getMaxStackSize();
            stacks += Math.min(MAX_LOOSE_STACKS + 1, (entry.getValue() - 1) / size + 1);
        }
        if (stacks > MAX_LOOSE_STACKS) {
            dropBags(level, pos, coins);
            return;
        }
        coins.forEach((coin, amount) -> {
            for (long left = amount; left > 0; ) {
                ItemStack stack = new ItemStack(coin);
                stack.setCount((int) Math.min(left, stack.getMaxStackSize()));
                left -= stack.getCount();
                Block.popResource(level, pos, stack);
            }
        });
        coins.clear();
    }

    public static void dropBags(Level level, BlockPos pos, Map<Item, Long> coins) {
        if (coins.isEmpty()) return;
        ItemStack bag = newBag();
        for (Map.Entry<Item, Long> entry : coins.entrySet()) {
            if (!BagItem.fits(bag, entry.getKey(), entry.getValue(), level.registryAccess())) {
                Block.popResource(level, pos, bag);
                bag = newBag();
            }
            BagItem.fill(bag, entry.getKey(), entry.getValue(), level.registryAccess());
        }
        Block.popResource(level, pos, bag);
        coins.clear();
    }

    private static ItemStack newBag() {
        ItemStack bag = new ItemStack(ModItems.MONEY_BAG.get());
        BagItem.makeShadowed(bag, true);
        return bag;
    }
}
