package dev.leialoha.mods.taverntokens.kiosk;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModMenus;
import dev.leialoha.mods.taverntokens.utils.Players;
import dev.leialoha.mods.taverntokens.wallet.CoinMenu;
import dev.leialoha.mods.taverntokens.wallet.Currencies;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;

public class KioskMenu extends CoinMenu {

    public static final int BUY = FIRST_ACTION;
    public static final int SET_PRICE = FIRST_ACTION + 1;
    public static final int COLLECT = FIRST_ACTION + 2;
    public static final int TOGGLE_COMPUTERS = FIRST_ACTION + 3;

    public static final int PRICE_SLOT = 0;
    public static final int COIN_SLOT = 1;
    public static final int STORED_SLOT = 2;
    public static final int STORED_SHOWN = 5;

    public static final int PRICE_X = 80;
    public static final int PRICE_Y = 34;
    public static final int COIN_X = 25;
    public static final int COIN_Y = 33;
    public static final int STORED_X = 16;
    public static final int STORED_Y = 78;
    public static final int STORED_SPACING = 32;

    private static final int VISITOR = 0;
    private static final int ADMIN = 1;
    private static final int OWNER = 2;

    private final KioskBlockEntity kiosk;
    private final LongSupplier price;
    private final LongSupplier balance;
    private final LongSupplier access;
    private final LongSupplier computersAllowed;
    private final LongSupplier[] stored = new LongSupplier[STORED_SHOWN];
    private final List<Item> currencies;
    private List<Map.Entry<Item, Long>> storedCoins = List.of();
    private Item coin;
    private Boolean managing;

    public KioskMenu(int windowId, Inventory inventory) {
        this(windowId, inventory, null);
    }

    public KioskMenu(int windowId, Inventory inventory, KioskBlockEntity kiosk) {
        super(ModMenus.WALLET_KIOSK.get(), windowId, STORED_SLOT + STORED_SHOWN);
        this.kiosk = kiosk;
        addDisplay(PRICE_SLOT, PRICE_X, PRICE_Y, () -> !isManaging());
        addDisplay(COIN_SLOT, COIN_X, COIN_Y, this::isManaging);
        for (int index = 0; index < STORED_SHOWN; index++)
            addDisplay(STORED_SLOT + index, STORED_X + index * STORED_SPACING, STORED_Y, this::isManaging);

        boolean client = kiosk == null;
        Player player = inventory.player;
        price = sync(client ? null : kiosk::price);
        balance = sync(client ? null : () -> balance(player));
        access = sync(client ? null : () -> kiosk.isOwner(player) ? OWNER : Players.isAdmin(player) ? ADMIN : VISITOR);
        computersAllowed = sync(client ? null : () -> kiosk.areComputersAllowed() ? 1 : 0);
        for (int index = 0; index < STORED_SHOWN; index++) {
            int shown = index;
            stored[index] = sync(client ? null : () -> shown < storedCoins.size() ? storedCoins.get(shown).getValue() : 0);
        }

        currencies = client ? List.of() : Currencies.all();
        coin = client ? null : kiosk.priceCoin() != null ? kiosk.priceCoin() : Currencies.step(currencies, null, 0);
        refresh();
    }

    public long price() {
        return price.getAsLong();
    }

    public long balance() {
        return balance.getAsLong();
    }

    public long stored(int index) {
        return stored[index].getAsLong();
    }

    public boolean areComputersAllowed() {
        return computersAllowed.getAsLong() != 0;
    }

    public boolean canManage() {
        return access.getAsLong() != VISITOR;
    }

    public boolean isManaging() {
        return canManage() && (managing == null ? access.getAsLong() == OWNER : managing);
    }

    public void setManaging(boolean managing) {
        this.managing = managing;
    }

    private long balance(Player player) {
        Item currency = kiosk.priceCoin();
        return currency != null && player instanceof ServerPlayer buyer ? Wallet.of(buyer).count(currency) : 0;
    }

    @Override
    protected void refresh() {
        if (kiosk == null) return;
        storedCoins = new ArrayList<>(kiosk.coins().entrySet());
        storedCoins.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        show(PRICE_SLOT, kiosk.priceCoin());
        show(COIN_SLOT, coin);
        for (int index = 0; index < STORED_SHOWN; index++)
            show(STORED_SLOT + index, index < storedCoins.size() ? storedCoins.get(index).getKey() : null);
    }

    @Override
    protected boolean perform(Player player, int action) {
        if (kiosk == null || !(player instanceof ServerPlayer serverPlayer)) return false;
        if (action == BUY) {
            buy(serverPlayer);
            return true;
        }
        if (!kiosk.isManagedBy(player)) return false;
        switch (action) {
            case PREVIOUS_COIN -> coin = Currencies.step(currencies, coin, -1);
            case NEXT_COIN -> coin = Currencies.step(currencies, coin, 1);
            case SET_PRICE -> kiosk.setPrice(coin, takeTypedAmount());
            case COLLECT -> kiosk.collect(serverPlayer);
            case TOGGLE_COMPUTERS -> kiosk.setComputersAllowed(!kiosk.areComputersAllowed());
            default -> {
                return false;
            }
        }
        return true;
    }

    private void buy(ServerPlayer buyer) {
        if (kiosk.isPriceNew()) Players.notify(buyer, Component.translatable(TavernTokens.getTranslationKey("screen", "wallet_kiosk", "price_changed")));
        else kiosk.sell(buyer);
    }

    @Override
    public boolean stillValid(Player player) {
        return kiosk == null || !kiosk.isRemoved()
            && stillValid(ContainerLevelAccess.create(kiosk.getLevel(), kiosk.getBlockPos()), player, ModBlocks.WALLET_KIOSK.get());
    }
}
