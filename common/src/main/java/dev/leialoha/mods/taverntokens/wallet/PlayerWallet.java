package dev.leialoha.mods.taverntokens.wallet;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.networking.PacketHandler;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public record PlayerWallet(ServerPlayer player) implements Wallet {

    @Override
    public boolean accepts(Item currency) {
        return inventory().isValidItem(new ItemStack(currency));
    }

    @Override
    public long count(Item currency) {
        return contents().getOrDefault(currency, 0L);
    }

    @Override
    public Map<Item, Long> contents() {
        Map<Item, Long> contents = new LinkedHashMap<>();
        for (WalletItemStack stack : inventory().stacks) {
            if (!stack.isEmpty() && !stack.hasTag())
                contents.merge(stack.getItem(), stack.getLongCount(), PlayerWallet::add);
        }
        return Collections.unmodifiableMap(contents);
    }

    @Override
    public long deposit(Item currency, long amount) {
        requirePositive(amount);
        if (!accepts(currency)) return 0;

        WalletInventory inventory = inventory();
        long remaining = amount;
        for (WalletItemStack stack : inventory.stacks) {
            if (!isPlain(stack, currency)) continue;
            long moved = Math.min(remaining, Math.max(0, stack.getMaxLongStackSize() - stack.getLongCount()));
            stack.grow(moved);
            remaining -= moved;
        }
        for (int slot = 0; slot < inventory.stacks.size() && remaining > 0; slot++) {
            if (!inventory.stacks.get(slot).isEmpty()) continue;
            WalletItemStack stack = new WalletItemStack(currency);
            long moved = Math.min(remaining, stack.getMaxLongStackSize());
            stack.setCount(moved);
            inventory.stacks.set(slot, stack);
            remaining -= moved;
        }
        update(inventory);
        return amount - remaining;
    }

    @Override
    public boolean withdraw(Item currency, long amount) {
        requirePositive(amount);
        if (count(currency) < amount) return false;

        WalletInventory inventory = inventory();
        long remaining = amount;
        for (int slot = inventory.stacks.size() - 1; slot >= 0 && remaining > 0; slot--) {
            WalletItemStack stack = inventory.stacks.get(slot);
            if (!isPlain(stack, currency)) continue;
            long moved = Math.min(remaining, stack.getLongCount());
            stack.shrink(moved);
            remaining -= moved;
        }
        update(inventory);
        return true;
    }

    private WalletInventory inventory() {
        return ((PlayerWithBagInventory) player).getWalletInventory();
    }

    private void update(WalletInventory inventory) {
        inventory.setChanged();
        if (!(player.containerMenu instanceof WalletContainerMenu menu)) return;
        for (int slot = 0; slot < menu.slots.size(); slot++) {
            if (menu.getSlot(slot) instanceof WalletSlot walletSlot)
                PacketHandler.updateWalletSlot(player, slot, walletSlot.getItem().save(new CompoundTag()));
        }
    }

    private static boolean isPlain(WalletItemStack stack, Item currency) {
        return !stack.isEmpty() && stack.is(currency) && !stack.hasTag();
    }

    private static long add(long left, long right) {
        return left > Long.MAX_VALUE - right ? Long.MAX_VALUE : left + right;
    }

    private static void requirePositive(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("The amount must be above 0, not " + amount);
    }
}
