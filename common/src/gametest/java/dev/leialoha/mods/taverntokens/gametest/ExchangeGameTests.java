package dev.leialoha.mods.taverntokens.gametest;

import java.util.List;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.wallet.CoinConversion;
import dev.leialoha.mods.taverntokens.wallet.CoinExchange;
import dev.leialoha.mods.taverntokens.wallet.CoinMenu;
import dev.leialoha.mods.taverntokens.wallet.ExchangeMenu;

import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.GameTests;
import dev.silentsean.mod.testkit.TestCleanup;
import dev.silentsean.mod.testkit.TestPlayer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;

@GameTests(TavernTokens.MOD_ID)
public final class ExchangeGameTests {

    private static final String TEMPLATE = "testkit/floor_3x3x3";

    private ExchangeGameTests() {}

    @GameTestCase(template = TEMPLATE)
    public static void conversionsAreReadFromText(GameTestHelper helper) {
        Item copper = ModItems.COPPER_COIN.get();
        Item iron = ModItems.IRON_COIN.get();
        check(helper, CoinConversion.parse("9 copper_coin <-> 1 taverntokens:iron_coin").equals(new CoinConversion(9, copper, 1, iron, true)), "both ways");
        check(helper, CoinConversion.parse(" 9 copper_coin->2 iron_coin ").equals(new CoinConversion(9, copper, 2, iron, false)), "one way");
        for (String wrong : List.of("", "copper_coin -> iron_coin", "9 copper_coin <- 1 iron_coin", "0 copper_coin -> 1 iron_coin", "-9 copper_coin -> 1 iron_coin",
            "9 copper_coin -> 1 nothing", "9 copper_coin -> 1 copper_coin", "9 copper_coin -> 1 Iron!", "9999999999999999999 copper_coin -> 1 iron_coin"))
            check(helper, !CoinConversion.isValid(wrong), "refusing '" + wrong + "'");
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE, batch = "taverntokens.exchange.menu")
    public static void coinsAreExchangedAtTheRatio(GameTestHelper helper) {
        TestCleanup.after(helper, () -> TavernTokens.CONFIG.coinConversions.set(""));
        TavernTokens.CONFIG.coinConversions.set("9 copper_coin <-> 1 iron_coin, broken, 5 iron_coin -> 2 gold_coin, 1 minecraft:stone -> 64 gold_coin");
        Item copper = ModItems.COPPER_COIN.get();
        Item iron = ModItems.IRON_COIN.get();
        Item gold = ModItems.GOLD_COIN.get();
        check(helper, CoinConversion.exchanges().equals(List.of(new CoinExchange(copper, 9, iron, 1), new CoinExchange(iron, 5, gold, 2))), "only offering coins");
        check(helper, CoinConversion.exchangesBack().equals(List.of(new CoinExchange(iron, 1, copper, 9))), "only going back where it is allowed");

        TestPlayer player = new TestPlayer(helper);
        Wallet wallet = Wallet.of(player);
        wallet.deposit(copper, 100);
        ExchangeMenu menu = new ExchangeMenu(1, player);
        type(menu, player, "8");
        type(menu, player, "101");
        type(menu, player, "0");
        checkWallet(helper, wallet, 100, 0, 0);
        type(menu, player, "100");
        checkWallet(helper, wallet, 1, 11, 0);
        menu.clickMenuButton(player, ExchangeMenu.SHOW_BACK);
        type(menu, player, "1");
        checkWallet(helper, wallet, 10, 10, 0);
        menu.clickMenuButton(player, ExchangeMenu.SHOW_EXCHANGES);
        menu.clickMenuButton(player, ExchangeMenu.SELECT + 1);
        type(menu, player, "9");
        checkWallet(helper, wallet, 10, 5, 2);

        TavernTokens.CONFIG.coinConversions.set("1 iron_coin -> 1 copper_coin");
        type(menu, player, "5");
        menu.broadcastChanges();
        type(menu, player, "5");
        checkWallet(helper, wallet, 10, 5, 2);
        for (int tick = 0; tick < ExchangeMenu.CHANGE_TICKS; tick++) menu.broadcastChanges();
        type(menu, player, "5");
        checkWallet(helper, wallet, 15, 0, 2);

        TavernTokens.CONFIG.coinConversions.set("");
        menu.broadcastChanges();
        type(menu, player, "5");
        check(helper, !menu.clickMenuButton(player, ExchangeMenu.SELECT), "not selecting an empty row");
        checkWallet(helper, wallet, 15, 0, 2);
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE, batch = "taverntokens.exchange.reduction")
    public static void goingBackToSmallerCoinsIsReduced(GameTestHelper helper) {
        TestCleanup.after(helper, () -> {
            TavernTokens.CONFIG.coinConversions.set("");
            TavernTokens.CONFIG.conversionReduction.set(0f);
        });
        TavernTokens.CONFIG.coinConversions.set("9 copper_coin <-> 1 iron_coin, 1 gold_coin <-> 2 iron_coin, 1 gold_coin -> 20 copper_coin");
        TavernTokens.CONFIG.conversionReduction.set(12.5f);
        Item copper = ModItems.COPPER_COIN.get();
        Item iron = ModItems.IRON_COIN.get();
        Item gold = ModItems.GOLD_COIN.get();
        check(helper, CoinConversion.exchanges().equals(List.of(new CoinExchange(copper, 9, iron, 1), new CoinExchange(gold, 1, iron, 2, 1250),
            new CoinExchange(gold, 1, copper, 20))), "only reducing the way to smaller coins");
        check(helper, CoinConversion.exchangesBack().equals(List.of(new CoinExchange(iron, 1, copper, 9, 1250), new CoinExchange(iron, 2, gold, 1))),
            "only reducing the way back to smaller coins");

        TestPlayer player = new TestPlayer(helper);
        Wallet wallet = Wallet.of(player);
        wallet.deposit(iron, 11);
        ExchangeMenu menu = new ExchangeMenu(1, player);
        menu.clickMenuButton(player, ExchangeMenu.SHOW_BACK);
        check(helper, menu.reduction() == 1250, "telling the player about the reduction");
        type(menu, player, "1");
        checkWallet(helper, wallet, 7, 10, 0);
        type(menu, player, "10");
        checkWallet(helper, wallet, 85, 0, 0);

        TavernTokens.CONFIG.conversionReduction.set(60f);
        wallet.deposit(gold, 2);
        menu.broadcastChanges();
        for (int tick = 0; tick < ExchangeMenu.CHANGE_TICKS; tick++) menu.broadcastChanges();
        menu.clickMenuButton(player, ExchangeMenu.SHOW_EXCHANGES);
        menu.clickMenuButton(player, ExchangeMenu.SELECT + 1);
        check(helper, CoinExchange.minimum(menu.price(), menu.reward(), menu.reduction()) == 2, "asking for enough coins");
        type(menu, player, "1");
        checkWallet(helper, wallet, 85, 0, 2);
        type(menu, player, "2");
        checkWallet(helper, wallet, 85, 1, 0);

        TavernTokens.CONFIG.conversionReduction.set(100f);
        check(helper, CoinConversion.exchanges().size() == 2 && CoinConversion.exchangesBack().size() == 1, "turning the way back off");
        check(helper, CoinExchange.received(1, Long.MAX_VALUE, 5000) == Long.MAX_VALUE / 2, "reducing the largest number");
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE, batch = "taverntokens.exchange.list")
    public static void theListScrollsAndKeepsTheSelection(GameTestHelper helper) {
        TestCleanup.after(helper, () -> TavernTokens.CONFIG.coinConversions.set(""));
        TavernTokens.CONFIG.coinConversions.set("1 copper_coin -> 1 iron_coin, 2 copper_coin -> 1 iron_coin, 3 copper_coin -> 1 iron_coin, "
            + "4 copper_coin -> 1 iron_coin, 5 copper_coin -> 1 iron_coin, 6 copper_coin -> 1 iron_coin, 7 copper_coin -> 1 iron_coin, 8 copper_coin -> 1 iron_coin");
        TestPlayer player = new TestPlayer(helper);
        ExchangeMenu menu = new ExchangeMenu(1, player);
        check(helper, menu.isSelected(0) && !menu.canScrollUp() && menu.canScrollDown(), "starting at the top");
        menu.clickMenuButton(player, ExchangeMenu.SCROLL_UP);
        check(helper, menu.price(0) == 1 && !menu.canScrollUp(), "staying at the top");
        for (int step = 0; step < 5; step++) menu.clickMenuButton(player, ExchangeMenu.SCROLL_DOWN);
        check(helper, menu.price(0) == 3 && menu.price(ExchangeMenu.ROWS - 1) == 8 && !menu.canScrollDown(), "stopping at the bottom");
        check(helper, menu.price() == 1 && !menu.isSelected(0), "keeping the selection while scrolling");
        menu.clickMenuButton(player, ExchangeMenu.SELECT + ExchangeMenu.ROWS - 2);
        check(helper, menu.price() == 7 && menu.reward() == 1 && menu.isSelected(ExchangeMenu.ROWS - 2), "selecting a scrolled row");
        check(helper, !menu.clickMenuButton(player, ExchangeMenu.SELECT + ExchangeMenu.ROWS), "refusing rows that don't exist");
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE, batch = "taverntokens.exchange.tabs")
    public static void goingBackHasItsOwnTab(GameTestHelper helper) {
        TestCleanup.after(helper, () -> {
            TavernTokens.CONFIG.coinConversions.set("");
            TavernTokens.CONFIG.conversionReduction.set(0f);
        });
        TavernTokens.CONFIG.coinConversions.set("9 copper_coin <-> 1 iron_coin, 9 iron_coin -> 1 gold_coin, 2 copper_coin <-> 1 gold_coin, "
            + "3 copper_coin -> 1 gold_coin, 4 copper_coin -> 1 gold_coin, 5 copper_coin -> 1 gold_coin, 6 copper_coin -> 1 gold_coin");
        TavernTokens.CONFIG.conversionReduction.set(10f);
        TestPlayer player = new TestPlayer(helper);
        ExchangeMenu menu = new ExchangeMenu(1, player);
        check(helper, menu.canShowBack() && !menu.isShowingBack() && menu.price() == 9, "starting on the first tab");
        menu.clickMenuButton(player, ExchangeMenu.SCROLL_DOWN);
        menu.clickMenuButton(player, ExchangeMenu.SELECT + 1);
        check(helper, menu.clickMenuButton(player, ExchangeMenu.SHOW_BACK) && menu.isShowingBack(), "showing the other tab");
        check(helper, menu.price() == 1 && menu.reward() == 9 && menu.reduction() == 1000 && menu.isSelected(0), "showing the way back");
        check(helper, menu.reward(1) == 2 && menu.price(2) == 0 && !menu.canScrollUp() && !menu.canScrollDown(), "only listing ways back");
        menu.clickMenuButton(player, ExchangeMenu.SELECT + 1);
        menu.clickMenuButton(player, ExchangeMenu.SHOW_EXCHANGES);
        check(helper, !menu.isShowingBack() && menu.price() == 2 && menu.isSelected(1) && menu.canScrollUp(), "keeping the first tab as it was");
        menu.clickMenuButton(player, ExchangeMenu.SHOW_BACK);
        check(helper, menu.reward() == 2 && menu.isSelected(1), "keeping the other tab as it was");

        TavernTokens.CONFIG.conversionReduction.set(100f);
        menu.broadcastChanges();
        check(helper, !menu.canShowBack() && !menu.isShowingBack() && menu.price() == 2, "leaving the tab when there is no way back");
        check(helper, !menu.clickMenuButton(player, ExchangeMenu.SHOW_BACK) && !menu.isShowingBack(), "refusing an empty tab");

        TavernTokens.CONFIG.coinConversions.set("1 gold_coin <-> 2 iron_coin");
        check(helper, new ExchangeMenu(2, player).isShowingBack(), "starting on the only tab with exchanges");
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE, batch = "taverntokens.exchange.full")
    public static void nothingIsLostWithoutRoom(GameTestHelper helper) {
        long limit = TavernTokens.CONFIG.maxHeldAmount.get();
        TestCleanup.after(helper, () -> TavernTokens.CONFIG.maxHeldAmount.set(limit));
        TavernTokens.CONFIG.maxHeldAmount.set(10L);
        Item copper = ModItems.COPPER_COIN.get();
        Item iron = ModItems.IRON_COIN.get();
        TestPlayer player = new TestPlayer(helper);
        Wallet wallet = Wallet.of(player);
        wallet.deposit(copper, 15);
        wallet.deposit(iron, 3);

        CoinExchange exchange = new CoinExchange(copper, 1, iron, 100);
        check(helper, !exchange.exchange(wallet, 15), "refusing what does not fit");
        checkWallet(helper, wallet, 15, 3, 0);
        check(helper, exchange.exchange(wallet, 1), "exchanging what fits");
        checkWallet(helper, wallet, 14, 103, 0);
        check(helper, CoinExchange.times(Long.MAX_VALUE, 1, 100) == Long.MAX_VALUE / 100, "staying below the largest number");
        helper.succeed();
    }

    private static void type(ExchangeMenu menu, TestPlayer player, String amount) {
        menu.clickMenuButton(player, CoinMenu.CLEAR_AMOUNT);
        amount.chars().forEach(digit -> menu.clickMenuButton(player, digit - '0'));
        menu.clickMenuButton(player, ExchangeMenu.EXCHANGE);
    }

    private static void checkWallet(GameTestHelper helper, Wallet wallet, long copper, long iron, long gold) {
        String found = wallet.count(ModItems.COPPER_COIN.get()) + ", " + wallet.count(ModItems.IRON_COIN.get()) + ", " + wallet.count(ModItems.GOLD_COIN.get());
        String expected = copper + ", " + iron + ", " + gold;
        helper.assertTrue(found.equals(expected), "Expected " + expected + " coins but found " + found);
    }

    private static void check(GameTestHelper helper, boolean condition, String name) {
        helper.assertTrue(condition, "Failed at " + name);
    }
}
