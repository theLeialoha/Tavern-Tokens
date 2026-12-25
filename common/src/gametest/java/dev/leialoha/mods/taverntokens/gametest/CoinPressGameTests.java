package dev.leialoha.mods.taverntokens.gametest;

import java.util.List;
import java.util.Map;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.press.CoinPressBlock;
import dev.leialoha.mods.taverntokens.press.CoinPressMenu;
import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModItems;

import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.GameTests;
import dev.silentsean.mod.testkit.TestCleanup;
import dev.silentsean.mod.testkit.TestPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

@GameTests(TavernTokens.MOD_ID)
public final class CoinPressGameTests {

    private static final String TEMPLATE = "testkit/floor_3x3x3";
    private static final BlockPos PRESS = new BlockPos(1, 2, 1);

    private CoinPressGameTests() {}

    @GameTestCase(template = TEMPLATE)
    public static void everyIngotBecomesItsCoins(GameTestHelper helper) {
        Map<Item, Item> recipes = Map.of(Items.COPPER_INGOT, ModItems.COPPER_COIN.get(), Items.IRON_INGOT, ModItems.IRON_COIN.get(),
            Items.GOLD_INGOT, ModItems.GOLD_COIN.get(), Items.NETHERITE_INGOT, ModItems.NETHERITE_COIN.get());
        recipes.forEach((ingot, coin) -> {
            TestPlayer player = new TestPlayer(helper);
            CoinPressMenu menu = open(helper, player);
            insert(menu, new ItemStack(ingot, 2));
            menu.clickMenuButton(player, CoinPressBlock.ARM_DOWN);
            assertPressed(helper, menu, 1, coin, 4);
        });
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void armHasToComeBackUp(GameTestHelper helper) {
        TestPlayer player = new TestPlayer(helper);
        CoinPressMenu menu = open(helper, player);
        insert(menu, new ItemStack(Items.IRON_INGOT, 3));
        menu.clickMenuButton(player, CoinPressBlock.ARM_DOWN - 1);
        helper.assertTrue(menu.getSlot(CoinPressMenu.INPUT_SLOT).getItem().getCount() == 3, "Half a pull must not press");
        menu.clickMenuButton(player, CoinPressBlock.ARM_DOWN);
        menu.clickMenuButton(player, 1);
        menu.clickMenuButton(player, CoinPressBlock.ARM_DOWN);
        assertPressed(helper, menu, 2, ModItems.IRON_COIN.get(), 4);
        int arm = helper.getBlockState(PRESS).getValue(CoinPressBlock.ARM);
        helper.assertTrue(arm == CoinPressBlock.ARM_DOWN, "The arm of the block should be down, not at " + arm);
        menu.clickMenuButton(player, 0);
        menu.clickMenuButton(player, CoinPressBlock.ARM_DOWN);
        assertPressed(helper, menu, 1, ModItems.IRON_COIN.get(), 8);
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void onlyPressesWhatItCan(GameTestHelper helper) {
        TestPlayer player = new TestPlayer(helper);
        CoinPressMenu menu = open(helper, player);
        helper.assertFalse(menu.isReady(), "An empty press is not ready");
        insert(menu, new ItemStack(Items.STICK));
        helper.assertFalse(menu.isReady(), "There are no coins of sticks");
        menu.clickMenuButton(player, CoinPressBlock.ARM_DOWN);
        helper.assertTrue(menu.getSlot(CoinPressMenu.INPUT_SLOT).getItem().is(Items.STICK), "The stick should stay");

        menu.getSlot(CoinPressMenu.OUTPUT_SLOT).set(new ItemStack(ModItems.GOLD_COIN.get(), 61));
        insert(menu, new ItemStack(Items.GOLD_INGOT));
        helper.assertFalse(menu.isReady(), "The coins would not fit");
        menu.getSlot(CoinPressMenu.OUTPUT_SLOT).set(new ItemStack(ModItems.GOLD_COIN.get(), 60));
        helper.assertTrue(menu.isReady(), "The coins would fit");
        insert(menu, new ItemStack(Items.IRON_INGOT));
        helper.assertFalse(menu.isReady(), "The other coins are in the way");
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void shiftClickMovesCoinsAndIngots(GameTestHelper helper) {
        TestPlayer player = new TestPlayer(helper);
        CoinPressMenu menu = open(helper, player);
        insert(menu, new ItemStack(Items.COPPER_INGOT, 5));
        menu.clickMenuButton(player, CoinPressBlock.ARM_DOWN);
        menu.quickMoveStack(player, CoinPressMenu.OUTPUT_SLOT);
        assertHas(helper, player, ModItems.COPPER_COIN.get(), 4);
        menu.quickMoveStack(player, CoinPressMenu.INPUT_SLOT);
        assertHas(helper, player, Items.COPPER_INGOT, 4);
        for (int slot = CoinPressMenu.OUTPUT_SLOT + 1; slot < menu.slots.size(); slot++) {
            if (menu.getSlot(slot).getItem().is(Items.COPPER_INGOT)) menu.quickMoveStack(player, slot);
        }
        helper.assertTrue(menu.getSlot(CoinPressMenu.INPUT_SLOT).getItem().getCount() == 4, "The ingots should go into the press");
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void canBeCraftedAndMined(GameTestHelper helper) {
        helper.setBlock(PRESS, ModBlocks.COIN_PRESS.get());
        List<ItemStack> drops = Block.getDrops(helper.getBlockState(PRESS), helper.getLevel(), helper.absolutePos(PRESS), null, null, new ItemStack(Items.IRON_PICKAXE));
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(ModItems.COIN_PRESS.get()), "Unexpected drops " + drops);
        helper.assertTrue(new ItemStack(Items.WOODEN_PICKAXE).isCorrectToolForDrops(helper.getBlockState(PRESS)), "A pickaxe should mine it");
        for (String name : List.of("coin_press", "wallet_kiosk", "money_bag")) {
            helper.assertTrue(helper.getLevel().getServer().getRecipeManager().getRecipes().stream()
                //? if >=26.1 {
                /*.anyMatch(recipe -> recipe.id().identifier().equals(TavernTokens.id(name))), "There is no crafting recipe for " + name);
                *///?} elif >=1.21 {
                /*.anyMatch(recipe -> recipe.id().equals(TavernTokens.id(name))), "There is no crafting recipe for " + name);
                *///?} else {
                .anyMatch(recipe -> recipe.getId().equals(TavernTokens.id(name))), "There is no crafting recipe for " + name);
                //?}
        }
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE, batch = "taverntokens.admins_only")
    public static void canBeLimitedToAdmins(GameTestHelper helper) {
        TestCleanup.after(helper, () -> TavernTokens.CONFIG.coinPressAdminsOnly.set(false));
        TestPlayer player = new TestPlayer(helper);
        CoinPressMenu menu = open(helper, player);
        BlockPos pos = helper.absolutePos(PRESS);
        player.setPos(pos.getX(), pos.getY(), pos.getZ());
        helper.assertTrue(CoinPressBlock.isAllowed(player) && menu.stillValid(player), "Everyone can use the press by default");
        TavernTokens.CONFIG.coinPressAdminsOnly.set(true);
        helper.assertFalse(CoinPressBlock.isAllowed(player) || menu.stillValid(player), "The press should be for admins only");
        helper.succeed();
    }

    private static CoinPressMenu open(GameTestHelper helper, TestPlayer player) {
        helper.setBlock(PRESS, ModBlocks.COIN_PRESS.get());
        return new CoinPressMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(PRESS)));
    }

    private static void insert(CoinPressMenu menu, ItemStack stack) {
        menu.getSlot(CoinPressMenu.INPUT_SLOT).set(stack);
    }

    private static void assertPressed(GameTestHelper helper, CoinPressMenu menu, int ingots, Item coin, int coins) {
        ItemStack input = menu.getSlot(CoinPressMenu.INPUT_SLOT).getItem();
        ItemStack output = menu.getSlot(CoinPressMenu.OUTPUT_SLOT).getItem();
        helper.assertTrue(input.getCount() == ingots && output.is(coin) && output.getCount() == coins,
            "Expected " + ingots + " ingots and " + coins + " of " + coin + " but found " + input + " and " + output);
    }

    private static void assertHas(GameTestHelper helper, TestPlayer player, Item item, int expected) {
        int actual = player.getInventory().countItem(item);
        helper.assertTrue(actual == expected, "Expected " + expected + " of " + item + " but found " + actual);
    }
}
