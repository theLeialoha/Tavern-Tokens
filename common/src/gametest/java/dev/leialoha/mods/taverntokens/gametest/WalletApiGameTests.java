package dev.leialoha.mods.taverntokens.gametest;

import java.util.Map;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.wallet.WalletInventory;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;

import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.GameTests;
import dev.silentsean.mod.testkit.TestPlayer;
//? if >=1.21 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
*///?}
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

@GameTests(TavernTokens.MOD_ID)
public final class WalletApiGameTests {

    private static final String TEMPLATE = "testkit/floor_3x3x3";

    private WalletApiGameTests() {}

    @GameTestCase(template = TEMPLATE)
    public static void apiMovesLargeAmounts(GameTestHelper helper) {
        Item gold = ModItems.GOLD_COIN.get();
        Item iron = ModItems.IRON_COIN.get();
        Wallet wallet = Wallet.of(new TestPlayer(helper));

        assertEquals(helper, 50_000_000L, wallet.deposit(gold, 50_000_000));
        assertEquals(helper, 10L, wallet.deposit(iron, 10));
        assertEquals(helper, true, wallet.withdraw(gold, 49_999_000));
        assertEquals(helper, Map.of(gold, 1000L, iron, 10L), wallet.contents());
        assertEquals(helper, true, wallet.withdraw(gold, 1000));
        assertEquals(helper, Map.of(iron, 10L), wallet.contents());
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void apiTakesAllOrNothing(GameTestHelper helper) {
        Item gold = ModItems.GOLD_COIN.get();
        Wallet wallet = Wallet.of(new TestPlayer(helper));
        wallet.deposit(gold, 99);

        assertEquals(helper, false, wallet.withdraw(gold, 100));
        assertEquals(helper, 99L, wallet.count(gold));
        assertEquals(helper, false, wallet.withdraw(ModItems.IRON_COIN.get(), 1));
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void apiRefusesOtherItemsAndBadAmounts(GameTestHelper helper) {
        Item gold = ModItems.GOLD_COIN.get();
        Wallet wallet = Wallet.of(new TestPlayer(helper));

        assertEquals(helper, true, wallet.accepts(gold));
        assertEquals(helper, false, wallet.accepts(Items.DIRT));
        assertEquals(helper, 0L, wallet.deposit(Items.DIRT, 5));
        assertRefused(helper, () -> wallet.deposit(gold, -5));
        assertRefused(helper, () -> wallet.withdraw(gold, 0));
        assertEquals(helper, Map.of(), wallet.contents());
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void apiKeepsWhatDoesNotFit(GameTestHelper helper) {
        Item gold = ModItems.GOLD_COIN.get();
        TestPlayer player = new TestPlayer(helper);
        Wallet wallet = Wallet.of(player);
        WalletInventory inventory = ((PlayerWithBagInventory) player).getWalletInventory();
        long max = new WalletItemStack(gold).getMaxLongStackSize();
        for (int slot = 0; slot < inventory.stacks.size(); slot++) inventory.stacks.set(slot, new WalletItemStack(gold, max));
        inventory.stacks.get(0).setCount(max - 5);

        assertEquals(helper, 5L, wallet.deposit(gold, 20));
        assertEquals(helper, 0L, wallet.deposit(ModItems.IRON_COIN.get(), 1));
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void apiLeavesCustomItemsAlone(GameTestHelper helper) {
        Item gold = ModItems.GOLD_COIN.get();
        TestPlayer player = new TestPlayer(helper);
        Wallet wallet = Wallet.of(player);
        WalletItemStack custom = new WalletItemStack(gold, 7);
        CompoundTag tag = new CompoundTag();
        tag.putString("owner", "someone");
        //? if >=1.21 {
        /*CustomData.set(DataComponents.CUSTOM_DATA, custom, tag);
        *///?} else {
        custom.setTag(tag);
        //?}
        WalletInventory inventory = ((PlayerWithBagInventory) player).getWalletInventory();
        inventory.stacks.set(0, custom);

        assertEquals(helper, false, wallet.withdraw(gold, 1));
        assertEquals(helper, 3L, wallet.deposit(gold, 3));
        assertEquals(helper, 3L, wallet.count(gold));
        assertEquals(helper, 7L, inventory.stacks.get(0).getLongCount());
        helper.succeed();
    }

    private static void assertRefused(GameTestHelper helper, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            return;
        }
        helper.fail("A bad amount was accepted");
    }

    private static void assertEquals(GameTestHelper helper, Object expected, Object actual) {
        helper.assertTrue(expected.equals(actual), "Expected " + expected + " but found " + actual);
    }
}
