package dev.leialoha.mods.taverntokens.gametest;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.wallet.WalletInventory;

import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.GameTests;
import dev.silentsean.mod.testkit.TestPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@GameTests(TavernTokens.MOD_ID)
public final class WalletGameTests {

    private static final String TEMPLATE = "testkit/floor_3x3x3";

    private WalletGameTests() {}

    @GameTestCase(template = TEMPLATE)
    public static void itemsAreRegistered(GameTestHelper helper) {
        assertRegistered(helper, "money_bag", ModItems.MONEY_BAG.get());
        assertRegistered(helper, "copper_coin", ModItems.COPPER_COIN.get());
        assertRegistered(helper, "iron_coin", ModItems.IRON_COIN.get());
        assertRegistered(helper, "gold_coin", ModItems.GOLD_COIN.get());
        assertRegistered(helper, "netherite_coin", ModItems.NETHERITE_COIN.get());
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void walletAcceptsOnlyCurrency(GameTestHelper helper) {
        WalletInventory wallet = new WalletInventory();
        helper.assertTrue(wallet.isValidItem(new ItemStack(ModItems.GOLD_COIN.get())), "Gold coins should be valid currency");
        helper.assertFalse(wallet.isValidItem(new ItemStack(Items.DIRT)), "Dirt should not be valid currency");
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void walletMergesMatchingStacks(GameTestHelper helper) {
        Item coin = ModItems.COPPER_COIN.get();
        WalletInventory wallet = new WalletInventory();
        wallet.addItemStack(new ItemStack(coin, 64));
        wallet.addItemStack(new ItemStack(coin, 64));
        wallet.setChanged();

        long usedSlots = wallet.stacks.stream().filter(stack -> !stack.isEmpty()).count();
        assertEquals(helper, "copper coins", 128, wallet.countItem(coin));
        assertEquals(helper, "used slots", 1, usedSlots);
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void walletIsSavedWithPlayer(GameTestHelper helper) {
        Item coin = ModItems.IRON_COIN.get();
        TestPlayer player = new TestPlayer(helper);
        ((PlayerWithBagInventory) player).getWalletInventory().addItemStack(new ItemStack(coin, 40));

        CompoundTag tag = new CompoundTag();
        player.addAdditionalSaveData(tag);
        TestPlayer loaded = new TestPlayer(helper);
        loaded.readAdditionalSaveData(tag);

        assertEquals(helper, "iron coins after reload", 40, ((PlayerWithBagInventory) loaded).getWalletInventory().countItem(coin));
        helper.succeed();
    }

    private static void assertRegistered(GameTestHelper helper, String path, Item item) {
        ResourceLocation expected = new ResourceLocation(TavernTokens.MOD_ID, path);
        ResourceLocation actual = BuiltInRegistries.ITEM.getKey(item);
        helper.assertTrue(expected.equals(actual), "Expected " + expected + " but found " + actual);
    }

    private static void assertEquals(GameTestHelper helper, String name, long expected, long actual) {
        helper.assertTrue(expected == actual, "Expected " + expected + " " + name + " but found " + actual);
    }
}
