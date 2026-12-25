package dev.leialoha.mods.taverntokens.gametest;

import java.util.ArrayList;
import java.util.List;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.wallet.WalletContainerMenu;
import dev.leialoha.mods.taverntokens.wallet.WalletInventory;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;

import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.GameTests;
import dev.silentsean.mod.testkit.TestPlayer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@GameTests(TavernTokens.MOD_ID)
public final class WalletSlotGameTests {

    private static final String TEMPLATE = "testkit/floor_3x3x3";
    private static final int WALLET_START = 36;

    private WalletSlotGameTests() {}

    @GameTestCase(template = TEMPLATE)
    public static void externalSortKeepsCoins(GameTestHelper helper) {
        TestPlayer player = playerWithCoins(helper);
        OpenMenu menu = new OpenMenu(player);
        List<Slot> slots = menu.slots.subList(WALLET_START, menu.slots.size());

        List<ItemStack> sorted = new ArrayList<>();
        for (Slot slot : slots) {
            if (slot.mayPickup(player) && slot.hasItem()) sorted.add(0, slot.getItem().copy());
        }
        for (Slot slot : slots) {
            if (!slot.mayPickup(player)) continue;
            slot.set(ItemStack.EMPTY);
            if (!sorted.isEmpty() && slot.mayPlace(sorted.get(0))) slot.set(sorted.remove(0));
        }

        assertCoins(helper, player, 5, 10, 1000);
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void externalMoveIntoWalletKeepsCoins(GameTestHelper helper) {
        TestPlayer player = playerWithCoins(helper);
        OpenMenu menu = new OpenMenu(player);
        ItemStack coins = new ItemStack(ModItems.COPPER_COIN.get(), 3);

        helper.assertTrue(menu.move(coins, WALLET_START, WALLET_START + 1), "Coins should move into the wallet");
        helper.assertTrue(coins.isEmpty(), "Moved coins should leave the source stack");
        assertCoins(helper, player, 8, 10, 1000);
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void clearedSlotIsEmpty(GameTestHelper helper) {
        TestPlayer player = playerWithCoins(helper);
        OpenMenu menu = new OpenMenu(player);
        menu.getSlot(WALLET_START).set(ItemStack.EMPTY);
        assertCoins(helper, player, 0, 10, 1000);
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void clicksStillMoveCoins(GameTestHelper helper) {
        TestPlayer player = playerWithCoins(helper);
        OpenMenu menu = new OpenMenu(player);

        menu.clicked(WALLET_START + 2, 0, ClickType.PICKUP, player);
        helper.assertTrue(menu.getCarried().is(ModItems.GOLD_COIN.get()) && menu.getCarried().getCount() == 64, "Click should pick up 64 gold coins");
        assertCoins(helper, player, 5, 10, 936);

        menu.clicked(WALLET_START + 2, 0, ClickType.PICKUP, player);
        helper.assertTrue(menu.getCarried().isEmpty(), "Click should put the coins back");
        assertCoins(helper, player, 5, 10, 1000);

        menu.clicked(WALLET_START, 0, ClickType.QUICK_MOVE, player);
        helper.assertTrue(player.getInventory().countItem(ModItems.COPPER_COIN.get()) == 5, "Shift-click should move copper coins to the player");
        assertCoins(helper, player, 0, 10, 1000);
        helper.succeed();
    }

    private static TestPlayer playerWithCoins(GameTestHelper helper) {
        TestPlayer player = new TestPlayer(helper);
        WalletInventory wallet = wallet(player);
        wallet.addWalletStack(new WalletItemStack(ModItems.COPPER_COIN.get(), 5));
        wallet.addWalletStack(new WalletItemStack(ModItems.IRON_COIN.get(), 10));
        wallet.addWalletStack(new WalletItemStack(ModItems.GOLD_COIN.get(), 1000));
        return player;
    }

    private static WalletInventory wallet(TestPlayer player) {
        return ((PlayerWithBagInventory) player).getWalletInventory();
    }

    private static void assertCoins(GameTestHelper helper, TestPlayer player, long copper, long iron, long gold) {
        String expected = copper + "/" + iron + "/" + gold;
        String actual = count(player, ModItems.COPPER_COIN.get()) + "/" + count(player, ModItems.IRON_COIN.get()) + "/" + count(player, ModItems.GOLD_COIN.get());
        helper.assertTrue(expected.equals(actual), "Expected copper/iron/gold " + expected + " but found " + actual);
    }

    private static long count(TestPlayer player, Item item) {
        return wallet(player).stacks.stream().filter(stack -> stack.is(item)).mapToLong(WalletItemStack::getLongCount).sum();
    }

    private static final class OpenMenu extends WalletContainerMenu {
        private OpenMenu(TestPlayer player) {
            super(1, player.getInventory());
            player.containerMenu = this;
        }

        private boolean move(ItemStack stack, int start, int end) {
            return moveItemStackTo(stack, start, end, false);
        }
    }
}
