package dev.leialoha.mods.taverntokens.wallet;

import java.util.List;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.registry.ModMenus;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

public class ExchangeMenu extends CoinMenu {

    public static final int EXCHANGE = FIRST_ACTION;
    public static final int SCROLL_UP = FIRST_ACTION + 1;
    public static final int SCROLL_DOWN = FIRST_ACTION + 2;
    public static final int SHOW_EXCHANGES = FIRST_ACTION + 3;
    public static final int SHOW_BACK = FIRST_ACTION + 4;
    public static final int SELECT = FIRST_ACTION + 5;
    public static final int ROWS = 6;
    public static final int LIST_WIDTH = 130;
    public static final int ROW_X = 8;
    public static final int ROW_Y = 19;
    public static final int ROW_WIDTH = 104;
    public static final int ROW_HEIGHT = 20;
    public static final int FROM_SLOT = 0;
    public static final int TO_SLOT = 1;
    public static final int FROM_X = LIST_WIDTH + 47;
    public static final int TO_X = LIST_WIDTH + 113;
    public static final int COIN_Y = 24;
    public static final int CHANGE_TICKS = 20;

    private final ServerPlayer owner;
    private final LongSupplier price;
    private final LongSupplier reward;
    private final LongSupplier reduction;
    private final LongSupplier backOffered;
    private final LongSupplier backShown;
    private final LongSupplier available;
    private final LongSupplier count;
    private final LongSupplier scrolled;
    private final LongSupplier selectedIndex;
    private final LongSupplier[] prices = new LongSupplier[ROWS];
    private final LongSupplier[] rewards = new LongSupplier[ROWS];
    private final Tab forward = new Tab(CoinConversion::exchanges);
    private final Tab back = new Tab(CoinConversion::exchangesBack);
    private Tab tab = forward;
    private int changeTicks;

    public ExchangeMenu(int windowId, Inventory inventory) {
        this(windowId, (ServerPlayer) null);
    }

    public ExchangeMenu(int windowId, ServerPlayer owner) {
        super(ModMenus.COIN_EXCHANGE.get(), windowId, 2 + 2 * ROWS);
        this.owner = owner;
        addDisplay(FROM_SLOT, FROM_X, COIN_Y, () -> true);
        addDisplay(TO_SLOT, TO_X, COIN_Y, () -> true);
        price = sync(owner == null ? null : () -> tab.selected == null ? 0 : tab.selected.price());
        reward = sync(owner == null ? null : () -> tab.selected == null ? 0 : tab.selected.reward());
        reduction = sync(owner == null ? null : () -> tab.selected == null ? 0 : tab.selected.reduction());
        backOffered = sync(owner == null ? null : () -> back.exchanges.isEmpty() ? 0 : 1);
        backShown = sync(owner == null ? null : () -> tab == back ? 1 : 0);
        available = sync(owner == null ? null : () -> tab.selected == null ? 0 : Wallet.of(owner).count(tab.selected.from()));
        count = sync(owner == null ? null : () -> tab.exchanges.size());
        scrolled = sync(owner == null ? null : () -> tab.offset);
        selectedIndex = sync(owner == null ? null : () -> tab.exchanges.indexOf(tab.selected));
        for (int row = 0; row < ROWS; row++) {
            int shown = row;
            int y = ROW_Y + row * ROW_HEIGHT + 2;
            addButtonDisplay(2 + 2 * row, ROW_X + 3, y);
            addButtonDisplay(3 + 2 * row, ROW_X + ROW_WIDTH - 19, y);
            prices[row] = sync(owner == null ? null : () -> inRow(shown) == null ? 0 : inRow(shown).price());
            rewards[row] = sync(owner == null ? null : () -> inRow(shown) == null ? 0 : inRow(shown).reward());
        }
        if (owner == null) return;
        Wallet wallet = Wallet.of(owner);
        forward.selectAffordable(wallet);
        back.selectAffordable(wallet);
        if (forward.exchanges.isEmpty() && !back.exchanges.isEmpty()) tab = back;
        refresh();
        changeTicks = 0;
    }

    public static void open(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider((windowId, inventory, user) -> new ExchangeMenu(windowId, player),
            Component.translatable(TavernTokens.getTranslationKey("screen", "exchange"))));
    }

    public long price() {
        return price.getAsLong();
    }

    public long reward() {
        return reward.getAsLong();
    }

    public int reduction() {
        return (int) reduction.getAsLong();
    }

    public boolean canShowBack() {
        return backOffered.getAsLong() > 0;
    }

    public boolean isShowingBack() {
        return backShown.getAsLong() > 0;
    }

    public long available() {
        return available.getAsLong();
    }

    public long price(int row) {
        return prices[row].getAsLong();
    }

    public long reward(int row) {
        return rewards[row].getAsLong();
    }

    public boolean isSelected(int row) {
        return selectedIndex.getAsLong() == scrolled.getAsLong() + row;
    }

    public boolean canScrollUp() {
        return scrolled.getAsLong() > 0;
    }

    public boolean canScrollDown() {
        return scrolled.getAsLong() + ROWS < count.getAsLong();
    }

    private CoinExchange inRow(int row) {
        return tab.offset + row < tab.exchanges.size() ? tab.exchanges.get(tab.offset + row) : null;
    }

    @Override
    protected void refresh() {
        if (owner == null) return;
        if (changeTicks > 0) changeTicks--;
        CoinExchange shownBefore = tab.selected;
        forward.update();
        back.update();
        if (tab == back && back.exchanges.isEmpty()) tab = forward;
        CoinExchange selected = tab.selected;
        if (selected == null || !selected.equals(shownBefore)) changeTicks = CHANGE_TICKS;
        show(FROM_SLOT, selected == null ? (Item) null : selected.from());
        show(TO_SLOT, selected == null ? (Item) null : selected.to());
        for (int row = 0; row < ROWS; row++) {
            CoinExchange shown = inRow(row);
            show(2 + 2 * row, shown == null ? (Item) null : shown.from());
            show(3 + 2 * row, shown == null ? (Item) null : shown.to());
        }
    }

    @Override
    protected boolean perform(Player player, int action) {
        if (owner == null) return false;
        switch (action) {
            case SCROLL_UP -> tab.offset--;
            case SCROLL_DOWN -> tab.offset++;
            case EXCHANGE -> exchange(takeTypedAmount());
            case SHOW_EXCHANGES -> tab = forward;
            case SHOW_BACK -> {
                if (back.exchanges.isEmpty()) return false;
                tab = back;
            }
            default -> {
                int row = action - SELECT;
                if (row < 0 || row >= ROWS || inRow(row) == null) return false;
                tab.selected = inRow(row);
            }
        }
        refresh();
        return true;
    }

    private void exchange(long amount) {
        CoinExchange selected = tab.selected;
        if (selected == null || changeTicks > 0 || !tab.offered.get().contains(selected)) return;
        Wallet wallet = Wallet.of(owner);
        long times = CoinExchange.times(amount, selected.price(), selected.reward());
        if (CoinExchange.received(times, selected.reward(), selected.reduction()) == 0 || wallet.count(selected.from()) < amount) return;
        if (!selected.exchange(wallet, amount))
            owner.sendSystemMessage(Component.translatable(TavernTokens.getTranslationKey("screen", "exchange", "no_room")));
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    private static final class Tab {

        private final Supplier<List<CoinExchange>> offered;
        private List<CoinExchange> exchanges = List.of();
        private CoinExchange selected;
        private int offset;

        private Tab(Supplier<List<CoinExchange>> offered) {
            this.offered = offered;
        }

        private void selectAffordable(Wallet wallet) {
            exchanges = offered.get();
            selected = exchanges.stream().filter(exchange -> wallet.count(exchange.from()) >= exchange.price()).findFirst().orElse(null);
            offset = exchanges.indexOf(selected) - ROWS + 1;
            update();
        }

        private void update() {
            exchanges = offered.get();
            if (!exchanges.contains(selected)) selected = exchanges.isEmpty() ? null : exchanges.get(0);
            offset = Math.max(0, Math.min(offset, exchanges.size() - ROWS));
        }
    }
}
