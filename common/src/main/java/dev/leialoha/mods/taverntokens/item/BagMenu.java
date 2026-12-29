package dev.leialoha.mods.taverntokens.item;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;

import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.registry.ModMenus;
import dev.leialoha.mods.taverntokens.wallet.CoinMenu;
import dev.leialoha.mods.taverntokens.wallet.Currencies;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class BagMenu extends CoinMenu {

    public static final int FILL = FIRST_ACTION;
    public static final int CHOOSE = FIRST_ACTION + 1;
    public static final int SELECT = FIRST_ACTION + 2;
    public static final int COIN_SLOT = 0;
    public static final int LIST_SLOT = 1;
    public static final int COIN_X = 11;
    public static final int COIN_Y = 25;
    public static final int LIST_Y = 98;

    private final ServerPlayer owner;
    private final InteractionHand hand;
    private final LongSupplier available;
    private final LongSupplier choosing;
    private final LongSupplier[] amounts = new LongSupplier[CHOICES];
    private List<Map.Entry<Item, Long>> entries = List.of();
    private boolean choosesCoin;
    private Item coin;

    public BagMenu(int windowId, Inventory inventory) {
        this(windowId, null, InteractionHand.MAIN_HAND);
    }

    public BagMenu(int windowId, ServerPlayer owner, InteractionHand hand) {
        super(ModMenus.MONEY_BAG.get(), windowId, LIST_SLOT + CHOICES);
        this.owner = owner;
        this.hand = hand;
        addButtonDisplay(COIN_SLOT, COIN_X, COIN_Y);
        available = sync(owner == null ? null : () -> coin == null ? 0 : Wallet.of(owner).count(coin));
        choosing = sync(owner == null ? null : () -> choosesCoin ? 1 : 0);
        for (int index = 0; index < CHOICES; index++) {
            int shown = index;
            amounts[index] = sync(owner == null ? null : () -> shown < entries.size() ? entries.get(shown).getValue() : 0);
            addAmountDisplay(LIST_SLOT + index, gridX(index), gridY(LIST_Y, index), owner == null ? amounts[index] : null, () -> !isChoosing());
        }
        refresh();
    }

    public long available() {
        return available.getAsLong();
    }

    public boolean isChoosing() {
        return choosing.getAsLong() != 0;
    }

    public long amount(int index) {
        return amounts[index].getAsLong();
    }

    @Override
    protected void refresh() {
        if (owner == null) return;
        List<Item> coins = new ArrayList<>(Wallet.of(owner).contents().keySet());
        if (!coins.contains(coin)) coin = Currencies.step(coins, null, 0);
        if (coins.isEmpty()) choosesCoin = false;
        entries = new ArrayList<>((choosesCoin ? Wallet.of(owner).contents() : packed()).entrySet());
        show(COIN_SLOT, coin);
        for (int index = 0; index < CHOICES; index++) show(LIST_SLOT + index, index < entries.size() ? entries.get(index).getKey() : null);
    }

    private Map<Item, Long> packed() {
        Map<Item, Long> packed = new LinkedHashMap<>();
        for (WalletItemStack stack : BagItem.getContents(owner.getItemInHand(hand), owner.level().registryAccess()))
            packed.merge(stack.getItem(), stack.getLongCount(), Long::sum);
        return packed;
    }

    @Override
    protected boolean perform(Player player, int action) {
        if (owner == null) return false;
        switch (action) {
            case FILL -> {
                fill(takeTypedAmount());
                choosesCoin = false;
            }
            case CHOOSE -> choosesCoin = !choosesCoin;
            default -> {
                int index = action - SELECT;
                if (!choosesCoin || index < 0 || index >= entries.size()) return false;
                coin = entries.get(index).getKey();
                choosesCoin = false;
            }
        }
        refresh();
        return true;
    }

    private void fill(long amount) {
        ItemStack bag = owner.getItemInHand(hand);
        if (coin == null || amount <= 0 || !BagItem.isFillable(bag) || !BagItem.fits(bag, coin, amount, owner.level().registryAccess())) return;
        if (Wallet.of(owner).withdraw(coin, amount)) BagItem.fill(bag, coin, amount, owner.level().registryAccess());
    }

    @Override
    public boolean stillValid(Player player) {
        return owner == null || BagItem.isFillable(owner.getItemInHand(hand));
    }
}
