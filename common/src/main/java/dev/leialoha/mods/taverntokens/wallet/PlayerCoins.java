package dev.leialoha.mods.taverntokens.wallet;

import java.util.ArrayList;
import java.util.List;

import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.item.BagItem;

import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public record PlayerCoins(ServerPlayer player, Item coin) {

    public long count() {
        long total = Wallet.of(player).count(coin);
        for (ItemStack stack : carried()) {
            total = add(total, isCoin(stack) ? stack.getCount() : BagItem.count(stack, coin, registries()));
        }
        return total;
    }

    public boolean withdraw(long amount) {
        if (amount <= 0 || count() < amount) return false;
        List<ItemStack> carried = carried();
        long remaining = amount;
        for (ItemStack stack : carried) {
            if (!isCoin(stack)) continue;
            int moved = (int) Math.min(remaining, stack.getCount());
            stack.shrink(moved);
            remaining -= moved;
        }
        for (ItemStack stack : carried) remaining -= BagItem.take(stack, coin, remaining, registries());
        player.getInventory().setChanged();
        return remaining == 0 || Wallet.of(player).withdraw(coin, remaining);
    }

    private List<ItemStack> carried() {
        Inventory inventory = player.getInventory();
        List<ItemStack> stacks = new ArrayList<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) stacks.add(inventory.getItem(slot));
        return stacks;
    }

    private boolean isCoin(ItemStack stack) {
        return stack.is(coin) && !WalletItemStack.hasData(stack);
    }

    private HolderLookup.Provider registries() {
        return player.level().registryAccess();
    }

    private static long add(long left, long right) {
        return left > Long.MAX_VALUE - right ? Long.MAX_VALUE : left + right;
    }
}
