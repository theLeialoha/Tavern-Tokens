package dev.leialoha.mods.taverntokens.gametest;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.item.BagItem;
import dev.leialoha.mods.taverntokens.item.BagMenu;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.wallet.CoinMenu;

import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.GameTests;
import dev.silentsean.mod.testkit.TestPlayer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@GameTests(TavernTokens.MOD_ID)
public final class MoneyBagGameTests {

    private static final String TEMPLATE = "testkit/floor_3x3x3";

    private MoneyBagGameTests() {}

    @GameTestCase(template = TEMPLATE)
    public static void emptyBagsAreFilledFromTheWallet(GameTestHelper helper) {
        TestPlayer player = new TestPlayer(helper);
        Wallet wallet = Wallet.of(player);
        Item coin = ModItems.GOLD_COIN.get();
        wallet.deposit(coin, 1000);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MONEY_BAG.get()));

        BagMenu menu = new BagMenu(1, player, InteractionHand.MAIN_HAND);
        type(menu, player, "1001", BagMenu.FILL);
        type(menu, player, "0", BagMenu.FILL);
        assertAmount(helper, wallet.count(coin), 1000);
        type(menu, player, "300", BagMenu.FILL);
        type(menu, player, "50", BagMenu.FILL);
        assertAmount(helper, wallet.count(coin), 650);
        ItemStack bag = player.getItemInHand(InteractionHand.MAIN_HAND);
        assertAmount(helper, BagItem.getContents(bag, player.level().registryAccess()).get(0).getLongCount(), 350);

        use(player);
        assertAmount(helper, wallet.count(coin), 1000);
        bag = player.getItemInHand(InteractionHand.MAIN_HAND);
        helper.assertTrue(bag.is(ModItems.MONEY_BAG.get()) && !BagItem.hasContents(bag), "A crafted bag should stay and be empty");

        BagItem.makeShadowed(bag, true);
        helper.assertFalse(menu.stillValid(player), "Bags from deaths cannot be filled");
        type(menu, player, "10", BagMenu.FILL);
        assertAmount(helper, wallet.count(coin), 1000);
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void clickingTheCoinChoosesAnother(GameTestHelper helper) {
        TestPlayer player = new TestPlayer(helper);
        Wallet wallet = Wallet.of(player);
        wallet.deposit(ModItems.GOLD_COIN.get(), 1000);
        wallet.deposit(ModItems.IRON_COIN.get(), 90_000);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MONEY_BAG.get()));

        BagMenu menu = new BagMenu(1, player, InteractionHand.MAIN_HAND);
        assertAmount(helper, menu.amount(0), 0);
        helper.assertFalse(menu.clickMenuButton(player, BagMenu.SELECT + 1), "Coins cannot be chosen from the bag's own list");
        menu.clickMenuButton(player, BagMenu.CHOOSE);
        helper.assertTrue(menu.isChoosing(), "Clicking the coin should list the wallet");
        assertEntry(helper, menu, 0, ModItems.GOLD_COIN.get(), 1000);
        assertEntry(helper, menu, 1, ModItems.IRON_COIN.get(), 90_000);
        helper.assertFalse(menu.clickMenuButton(player, BagMenu.SELECT + 2), "There is no third coin");
        menu.clickMenuButton(player, BagMenu.SELECT + 1);
        helper.assertFalse(menu.isChoosing(), "The list should close after choosing");
        assertAmount(helper, menu.available(), 90_000);

        type(menu, player, "80000", BagMenu.FILL);
        assertEntry(helper, menu, 0, ModItems.IRON_COIN.get(), 80_000);
        menu.clickMenuButton(player, BagMenu.CHOOSE);
        menu.clickMenuButton(player, BagMenu.SELECT);
        type(menu, player, "5", BagMenu.FILL);
        assertEntry(helper, menu, 0, ModItems.IRON_COIN.get(), 80_000);
        assertEntry(helper, menu, 1, ModItems.GOLD_COIN.get(), 5);
        assertAmount(helper, wallet.count(ModItems.IRON_COIN.get()), 10_000);
        assertAmount(helper, wallet.count(ModItems.GOLD_COIN.get()), 995);
        helper.succeed();
    }

    private static void assertEntry(GameTestHelper helper, BagMenu menu, int index, Item coin, long amount) {
        helper.assertTrue(menu.getSlot(BagMenu.LIST_SLOT + index).getItem().is(coin), "Expected " + coin + " at " + index);
        assertAmount(helper, menu.amount(index), amount);
    }

    private static void type(CoinMenu menu, TestPlayer player, String amount, int action) {
        menu.clickMenuButton(player, CoinMenu.CLEAR_AMOUNT);
        amount.chars().forEach(digit -> menu.clickMenuButton(player, digit - '0'));
        menu.clickMenuButton(player, action);
    }

    private static void use(TestPlayer player) {
        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        stack.use(player.level(), player, InteractionHand.MAIN_HAND);
    }

    private static void assertAmount(GameTestHelper helper, long actual, long expected) {
        helper.assertTrue(actual == expected, "Expected " + expected + " coins but found " + actual);
    }
}
