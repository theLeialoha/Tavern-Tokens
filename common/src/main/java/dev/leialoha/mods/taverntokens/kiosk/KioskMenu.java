package dev.leialoha.mods.taverntokens.kiosk;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;

import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModMenus;
import dev.leialoha.mods.taverntokens.wallet.CoinMenu;
import dev.leialoha.mods.taverntokens.wallet.Currencies;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;

public class KioskMenu extends CoinMenu {

    public static final int SET_PRICE = FIRST_ACTION;
    public static final int COLLECT = FIRST_ACTION + 1;
    public static final int TOGGLE_COMPUTERS = FIRST_ACTION + 2;

    public static final int CHOOSE = FIRST_ACTION + 3;
    public static final int PREVIOUS_PAGE = FIRST_ACTION + 4;
    public static final int NEXT_PAGE = FIRST_ACTION + 5;
    public static final int SELECT = FIRST_ACTION + 6;
    public static final int SET_SIGNAL = SELECT + CHOICES;

    public static final int COIN_SLOT = 0;
    public static final int STORED_SLOT = 1;
    public static final int STORED_SHOWN = 5;
    public static final int CHOICE_SLOT = STORED_SLOT + STORED_SHOWN;

    public static final int COIN_X = 11;
    public static final int COIN_Y = 33;
    public static final int STORED_X = 16;
    public static final int STORED_Y = 78;
    public static final int STORED_SPACING = 32;
    public static final int CHOICES_Y = 76;

    private final KioskBlockEntity kiosk;
    private final LongSupplier price;
    private final LongSupplier computersAllowed;
    private final LongSupplier signalTicks;
    private final LongSupplier choosing;
    private final LongSupplier shownPage;
    private final LongSupplier pages;
    private final LongSupplier[] stored = new LongSupplier[STORED_SHOWN];
    private final List<Item> coins;
    private List<Map.Entry<Item, Long>> storedCoins = List.of();
    private Item coin;
    private boolean choosesCoin;
    private int page;

    public KioskMenu(int windowId, Inventory inventory) {
        this(windowId, inventory, null);
    }

    public KioskMenu(int windowId, Inventory inventory, KioskBlockEntity kiosk) {
        super(ModMenus.WALLET_KIOSK.get(), windowId, CHOICE_SLOT + CHOICES);
        this.kiosk = kiosk;
        addButtonDisplay(COIN_SLOT, COIN_X, COIN_Y);
        for (int index = 0; index < STORED_SHOWN; index++)
            addDisplay(STORED_SLOT + index, STORED_X + index * STORED_SPACING, STORED_Y, () -> !isChoosing());
        for (int index = 0; index < CHOICES; index++) addButtonDisplay(CHOICE_SLOT + index, gridX(index), gridY(CHOICES_Y, index));

        boolean client = kiosk == null;
        price = sync(client ? null : kiosk::price);
        computersAllowed = sync(client ? null : () -> kiosk.areComputersAllowed() ? 1 : 0);
        choosing = sync(client ? null : () -> choosesCoin ? 1 : 0);
        shownPage = sync(client ? null : () -> page);
        pages = sync(client ? null : this::countPages);
        signalTicks = sync(client ? null : kiosk::signalTicks);
        for (int index = 0; index < STORED_SHOWN; index++) {
            int shown = index;
            stored[index] = sync(client ? null : () -> shown < storedCoins.size() ? storedCoins.get(shown).getValue() : 0);
        }

        coins = client ? List.of() : Currencies.coins();
        coin = client ? null : kiosk.priceCoin() != null ? kiosk.priceCoin() : Currencies.step(coins, null, 0);
        refresh();
    }

    public long price() {
        return price.getAsLong();
    }

    public long stored(int index) {
        return stored[index].getAsLong();
    }

    public boolean areComputersAllowed() {
        return computersAllowed.getAsLong() != 0;
    }

    public int signalTicks() {
        return (int) signalTicks.getAsLong();
    }

    public boolean isChoosing() {
        return choosing.getAsLong() != 0;
    }

    public boolean hasPages() {
        return pages.getAsLong() > 1;
    }

    public boolean canPageBack() {
        return shownPage.getAsLong() > 0;
    }

    public boolean canPageForward() {
        return shownPage.getAsLong() < pages.getAsLong() - 1;
    }

    private int countPages() {
        return (coins.size() + CHOICES - 1) / CHOICES;
    }

    private Item choice(int index) {
        int position = page * CHOICES + index;
        return choosesCoin && position < coins.size() ? coins.get(position) : null;
    }

    @Override
    protected void refresh() {
        if (kiosk == null) return;
        storedCoins = new ArrayList<>(kiosk.coins().entrySet());
        storedCoins.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        show(COIN_SLOT, coin);
        for (int index = 0; index < STORED_SHOWN; index++)
            show(STORED_SLOT + index, index < storedCoins.size() ? storedCoins.get(index).getKey() : null);
        for (int index = 0; index < CHOICES; index++) show(CHOICE_SLOT + index, choice(index));
    }

    @Override
    protected boolean perform(Player player, int action) {
        if (kiosk == null || !(player instanceof ServerPlayer serverPlayer) || !kiosk.isManagedBy(player)) return false;
        switch (action) {
            case CHOOSE -> {
                choosesCoin = !choosesCoin && !coins.isEmpty();
                page = Math.max(0, coins.indexOf(coin)) / CHOICES;
            }
            case PREVIOUS_PAGE -> page = Math.max(0, page - 1);
            case NEXT_PAGE -> page = Math.max(0, Math.min(countPages() - 1, page + 1));
            case SET_PRICE -> kiosk.setPrice(coin, takeTypedAmount());
            case COLLECT -> kiosk.collect(serverPlayer);
            case TOGGLE_COMPUTERS -> kiosk.setComputersAllowed(!kiosk.areComputersAllowed());
            default -> {
                if (action < SET_SIGNAL) return select(action - SELECT);
                int step = action - SET_SIGNAL;
                if (step >= SignalLength.STEPS) return false;
                kiosk.setSignalTicks(SignalLength.ticks(step));
            }
        }
        return true;
    }

    private boolean select(int index) {
        if (index < 0 || choice(index) == null) return false;
        coin = choice(index);
        choosesCoin = false;
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return kiosk == null || !kiosk.isRemoved()
            && stillValid(ContainerLevelAccess.create(kiosk.getLevel(), kiosk.getBlockPos()), player, ModBlocks.WALLET_KIOSK.get());
    }
}
