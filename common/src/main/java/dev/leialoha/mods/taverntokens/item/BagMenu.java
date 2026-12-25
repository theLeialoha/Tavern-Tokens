package dev.leialoha.mods.taverntokens.item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongSupplier;

import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.registry.ModMenus;
import dev.leialoha.mods.taverntokens.wallet.CoinMenu;
import dev.leialoha.mods.taverntokens.wallet.Currencies;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class BagMenu extends CoinMenu {

    public static final int FILL = FIRST_ACTION;
    public static final int BAG_SLOT = 0;
    public static final int COIN_SLOT = 1;
    public static final int BAG_X = 80;
    public static final int BAG_Y = 22;
    public static final int COIN_X = 25;
    public static final int COIN_Y = 49;

    private final ServerPlayer owner;
    private final InteractionHand hand;
    private final LongSupplier available;
    private Item coin;

    public BagMenu(int windowId, Inventory inventory) {
        this(windowId, null, InteractionHand.MAIN_HAND);
    }

    public BagMenu(int windowId, ServerPlayer owner, InteractionHand hand) {
        super(ModMenus.MONEY_BAG.get(), windowId, 2);
        this.owner = owner;
        this.hand = hand;
        addDisplay(BAG_SLOT, BAG_X, BAG_Y, () -> true);
        addDisplay(COIN_SLOT, COIN_X, COIN_Y, () -> true);
        available = sync(owner == null ? null : () -> coin == null ? 0 : Wallet.of(owner).count(coin));
        refresh();
    }

    public long available() {
        return available.getAsLong();
    }

    @Override
    protected void refresh() {
        if (owner == null) return;
        List<Item> coins = coins();
        if (!coins.contains(coin)) coin = Currencies.step(coins, null, 0);
        show(BAG_SLOT, owner.getItemInHand(hand).copy());
        show(COIN_SLOT, coin);
    }

    @Override
    protected boolean perform(Player player, int action) {
        if (owner == null) return false;
        switch (action) {
            case PREVIOUS_COIN -> coin = Currencies.step(coins(), coin, -1);
            case NEXT_COIN -> coin = Currencies.step(coins(), coin, 1);
            case FILL -> fill(takeTypedAmount());
            default -> {
                return false;
            }
        }
        return true;
    }

    private void fill(long amount) {
        ItemStack bag = owner.getItemInHand(hand);
        if (coin == null || amount <= 0 || !BagItem.isFillable(bag) || !BagItem.fits(bag, coin, amount, owner.level().registryAccess())) return;
        if (Wallet.of(owner).withdraw(coin, amount)) BagItem.fill(bag, coin, amount, owner.level().registryAccess());
    }

    private List<Item> coins() {
        return new ArrayList<>(Wallet.of(owner).contents().keySet());
    }

    @Override
    public boolean stillValid(Player player) {
        return owner == null || BagItem.isFillable(owner.getItemInHand(hand));
    }
}
