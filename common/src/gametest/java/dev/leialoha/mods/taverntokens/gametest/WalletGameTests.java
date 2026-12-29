package dev.leialoha.mods.taverntokens.gametest;

import java.util.List;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.item.BagItem;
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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if >=26.1 {
/*import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
*///?}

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

        TestPlayer loaded = new TestPlayer(helper);
        load(loaded, save(player));

        assertEquals(helper, "iron coins after reload", 40, ((PlayerWithBagInventory) loaded).getWalletInventory().countItem(coin));
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void walletFromOlderVersionIsKept(GameTestHelper helper) {
        CompoundTag display = new CompoundTag();
        display.putString("Name", "{\"text\":\"Lucky\"}");
        CompoundTag itemTag = new CompoundTag();
        itemTag.put("display", display);
        CompoundTag coins = new CompoundTag();
        coins.putString("id", "taverntokens:gold_coin");
        coins.putLong("Count", 5000);
        coins.put("tag", itemTag);
        ListTag items = new ListTag();
        items.add(coins);

        TestPlayer player = new TestPlayer(helper);
        CompoundTag tag = save(player);
        tag.put("WalletItems", items);
        load(player, tag);

        WalletItemStack loaded = ((PlayerWithBagInventory) player).getWalletInventory().stacks.get(0);
        assertEquals(helper, "gold coins", 5000, loaded.getLongCount());
        helper.assertTrue(loaded.getHoverName().getString().equals("Lucky"), "The coin's name was lost: " + loaded.getHoverName().getString());
        CompoundTag saved = loaded.write(helper.getLevel().registryAccess());
        WalletItemStack again = WalletItemStack.of(saved, helper.getLevel().registryAccess());
        helper.assertTrue(again.getLongCount() == 5000 && again.hasSameData(loaded), "Saving again changed the coins: " + saved);
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void moneyBagKeepsItsCoins(GameTestHelper helper) {
        ItemStack bag = new ItemStack(ModItems.MONEY_BAG.get());
        BagItem.addWalletItemStack(bag, new WalletItemStack(ModItems.GOLD_COIN.get(), 5000), helper.getLevel().registryAccess());
        BagItem.addWalletItemStack(bag, new WalletItemStack(ModItems.GOLD_COIN.get(), 300), helper.getLevel().registryAccess());
        BagItem.addWalletItemStack(bag, new WalletItemStack(ModItems.IRON_COIN.get(), 7), helper.getLevel().registryAccess());

        var contents = BagItem.getContents(bag.copy(), helper.getLevel().registryAccess());
        assertEquals(helper, "kinds of coins", 2, contents.size());
        assertEquals(helper, "gold coins in the bag", 5300, contents.get(0).getLongCount());
        assertEquals(helper, "iron coins in the bag", 7, contents.get(1).getLongCount());
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void moneyBagKeepsCustomItemsApart(GameTestHelper helper) {
        ItemStack bag = new ItemStack(ModItems.MONEY_BAG.get());
        for (WalletItemStack stack : List.of(custom("alex", 1), custom("steve", 2), new WalletItemStack(ModItems.GOLD_COIN.get(), 10), custom("alex", 3)))
            BagItem.addWalletItemStack(bag, stack, helper.getLevel().registryAccess());

        var contents = BagItem.getContents(bag.copy(), helper.getLevel().registryAccess());
        assertEquals(helper, "kinds of coins", 3, contents.size());
        assertEquals(helper, "coins of alex", 4, contents.get(0).getLongCount());
        assertEquals(helper, "coins of steve", 2, contents.get(1).getLongCount());
        assertEquals(helper, "plain coins", 10, contents.get(2).getLongCount());
        helper.assertTrue(contents.get(0).hasSameData(custom("alex", 1)) && contents.get(1).hasSameData(custom("steve", 1)) && !contents.get(2).hasData(),
            "The items did not keep their own data");
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void fullWalletKeepsItsLastItem(GameTestHelper helper) {
        WalletInventory wallet = new WalletInventory();
        for (int slot = 0; slot < wallet.stacks.size(); slot++) wallet.stacks.set(slot, custom("owner " + slot, 1));
        ItemStack held = new ItemStack(ModItems.GOLD_COIN.get(), 5);
        wallet.addItemStack(held);

        WalletItemStack last = wallet.stacks.get(wallet.stacks.size() - 1);
        helper.assertTrue(last.hasSameData(custom("owner " + (wallet.stacks.size() - 1), 1)) && last.getLongCount() == 1, "The last item was replaced");
        assertEquals(helper, "coins that did not fit", 5, held.getCount());
        helper.succeed();
    }

    private static WalletItemStack custom(String owner, long count) {
        WalletItemStack stack = new WalletItemStack(ModItems.GOLD_COIN.get(), count);
        CompoundTag tag = new CompoundTag();
        tag.putString("owner", owner);
        //? if >=1.21 {
        /*CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
        *///?} else {
        stack.setTag(tag);
        //?}
        return stack;
    }

    private static CompoundTag save(TestPlayer player) {
        //? if >=26.1 {
        /*TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, player.level().registryAccess());
        player.saveWithoutId(output);
        return output.buildResult();
        *///?} else {
        return player.saveWithoutId(new CompoundTag());
        //?}
    }

    private static void load(TestPlayer player, CompoundTag tag) {
        //? if >=26.1 {
        /*player.load(TagValueInput.create(ProblemReporter.DISCARDING, player.level().registryAccess(), tag));
        *///?} else {
        player.load(tag);
        //?}
    }

    private static void assertRegistered(GameTestHelper helper, String path, Item item) {
        ResourceLocation expected = TavernTokens.id(path);
        ResourceLocation actual = BuiltInRegistries.ITEM.getKey(item);
        helper.assertTrue(expected.equals(actual), "Expected " + expected + " but found " + actual);
    }

    private static void assertEquals(GameTestHelper helper, String name, long expected, long actual) {
        helper.assertTrue(expected == actual, "Expected " + expected + " " + name + " but found " + actual);
    }
}
