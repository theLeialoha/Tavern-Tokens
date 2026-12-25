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
