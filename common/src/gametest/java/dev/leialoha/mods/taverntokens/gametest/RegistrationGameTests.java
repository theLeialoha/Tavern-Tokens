package dev.leialoha.mods.taverntokens.gametest;

import java.lang.reflect.Field;
import java.util.List;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.ItemData;
import dev.leialoha.mods.taverntokens.api.TavernTokensApi;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.item.BagItem;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.wallet.Currencies;
import dev.leialoha.mods.taverntokens.wallet.RegisteredItems;
import dev.leialoha.mods.taverntokens.wallet.WalletInventory;

import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.GameTests;
import dev.silentsean.mod.testkit.TestCleanup;
import dev.silentsean.mod.testkit.TestPlayer;
//? if >=1.21 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
*///?}
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@GameTests(TavernTokens.MOD_ID)
public final class RegistrationGameTests {

    private static final String TEMPLATE = "testkit/floor_3x3x3";

    private RegistrationGameTests() {}

    @GameTestCase(template = TEMPLATE, batch = "taverntokens.registration.items")
    public static void modsRegisterCoinsAndItems(GameTestHelper helper) {
        TestCleanup.after(helper, RegistrationGameTests::clearRegistered);
        TestPlayer player = new TestPlayer(helper);
        check(helper, !Wallet.of(player).accepts(Items.EMERALD) && !Wallet.of(player).accepts(Items.NAME_TAG), "refusing unknown items");

        TavernTokensApi.registerCoin(() -> Items.EMERALD);
        TavernTokensApi.registerItem(() -> Items.NAME_TAG);
        TavernTokensApi.registerItem(() -> null);
        TavernTokensApi.registerItem(() -> {
            throw new IllegalStateException("This item is missing on purpose");
        });
        check(helper, Currencies.isCoin(Items.EMERALD) && Currencies.coins().contains(Items.EMERALD), "listing the coin");
        check(helper, Currencies.isCurrency(Items.NAME_TAG) && !Currencies.isCoin(Items.NAME_TAG), "keeping items out of the coins");
        check(helper, Currencies.isCoin(ModItems.GOLD_COIN.get()) && !Currencies.isCurrency(Items.DIRT), "leaving other items alone");
        check(helper, Wallet.of(player).deposit(Items.EMERALD, 500) == 500 && Wallet.of(player).deposit(Items.NAME_TAG, 3) == 3, "filling the wallet");

        ItemStack bag = new ItemStack(ModItems.MONEY_BAG.get());
        BagItem.fill(bag, Items.NAME_TAG, 2, helper.getLevel().registryAccess());
        check(helper, BagItem.count(bag, Items.NAME_TAG, helper.getLevel().registryAccess()) == 2, "filling a money bag");

        TavernTokensApi.registerCoin(() -> Items.NAME_TAG);
        check(helper, Currencies.isCoin(Items.NAME_TAG), "registering an item again");
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE, batch = "taverntokens.registration.data")
    public static void modsChooseWhatHappensToItemData(GameTestHelper helper) {
        var config = TavernTokens.CONFIG;
        boolean allowed = config.allowItemsWithNBT.get();
        boolean stripped = config.allowStripItemsWithNBT.get();
        TestCleanup.after(helper, () -> {
            clearRegistered();
            config.allowItemsWithNBT.set(allowed);
            config.allowStripItemsWithNBT.set(stripped);
        });
        TavernTokensApi.registerItem(() -> Items.EMERALD, ItemData.STORE);
        TavernTokensApi.registerItem(() -> Items.NAME_TAG, ItemData.STRIP);
        TavernTokensApi.registerItem(() -> Items.LEATHER);
        config.allowItemsWithNBT.set(true);

        config.allowStripItemsWithNBT.set(true);
        check(helper, stored(Items.EMERALD).equals(List.of(true)), "storing the data although the server strips it");
        check(helper, stored(Items.NAME_TAG).equals(List.of(false)), "stripping the data");
        check(helper, stored(Items.LEATHER).equals(List.of(false)), "stripping the data like the server");

        config.allowStripItemsWithNBT.set(false);
        check(helper, stored(Items.EMERALD).equals(List.of(true)), "storing the data");
        check(helper, stored(Items.NAME_TAG).equals(List.of(false)), "stripping the data although the server stores it");
        check(helper, stored(Items.LEATHER).equals(List.of(true)), "storing the data like the server");

        config.allowItemsWithNBT.set(false);
        check(helper, stored(Items.EMERALD).isEmpty(), "refusing the data when the server does");
        WalletInventory wallet = new WalletInventory();
        check(helper, !wallet.isValidItem(custom(Items.EMERALD)) && !wallet.isValidItem(custom(Items.NAME_TAG)), "refusing items with data by hand");
        check(helper, wallet.isValidItem(new ItemStack(Items.EMERALD)), "still allowing plain items");
        helper.succeed();
    }

    private static List<Boolean> stored(Item item) {
        WalletInventory wallet = new WalletInventory();
        wallet.addItemStack(custom(item));
        return wallet.stacks.stream().filter(stack -> !stack.isEmpty()).map(stack -> stack.hasData()).toList();
    }

    private static ItemStack custom(Item item) {
        ItemStack stack = new ItemStack(item, 3);
        CompoundTag tag = new CompoundTag();
        tag.putString("owner", "someone");
        //? if >=1.21 {
        /*CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
        *///?} else {
        stack.setTag(tag);
        //?}
        return stack;
    }

    private static void clearRegistered() {
        try {
            Field entries = RegisteredItems.class.getDeclaredField("ENTRIES");
            entries.setAccessible(true);
            ((List<?>) entries.get(null)).clear();
            Field resolved = RegisteredItems.class.getDeclaredField("resolved");
            resolved.setAccessible(true);
            resolved.set(null, null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot clear the registered items", e);
        }
    }

    private static void check(GameTestHelper helper, boolean condition, String name) {
        helper.assertTrue(condition, "Failed at " + name);
    }
}
