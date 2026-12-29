package dev.leialoha.mods.taverntokens.gametest;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Exchange;
import dev.leialoha.mods.taverntokens.api.ItemData;
import dev.leialoha.mods.taverntokens.api.TavernTokensApi;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.item.BagItem;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.wallet.CoinConversion;
import dev.leialoha.mods.taverntokens.wallet.CoinExchange;
import dev.leialoha.mods.taverntokens.wallet.CoinMenu;
import dev.leialoha.mods.taverntokens.wallet.Currencies;
import dev.leialoha.mods.taverntokens.wallet.ExchangeMenu;
import dev.leialoha.mods.taverntokens.wallet.RegisteredExchanges;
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
import net.minecraft.resources.ResourceLocation;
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

    @GameTestCase(template = TEMPLATE, batch = "taverntokens.registration.exchanges")
    public static void modsAddAndChangeExchanges(GameTestHelper helper) {
        var config = TavernTokens.CONFIG;
        TestCleanup.after(helper, () -> {
            clearRegistered();
            config.coinConversions.set("");
            config.conversionReduction.set(0f);
            config.allowModExchanges.set(true);
        });
        Item gold = ModItems.GOLD_COIN.get();
        ResourceLocation first = TavernTokens.id("test_first");
        ResourceLocation second = TavernTokens.id("test_second");
        TavernTokensApi.registerCoin(() -> Items.EMERALD);
        TavernTokensApi.replaceExchange(second, Exchange.oneWay(3, () -> Items.EMERALD, 2, ModItems.IRON_COIN::get));
        check(helper, CoinConversion.exchanges().isEmpty(), "ignoring a change to an exchange that nobody registered");

        TavernTokensApi.registerExchange(second, Exchange.oneWay(1, () -> Items.EMERALD, 1, ModItems.IRON_COIN::get));
        TavernTokensApi.registerExchange(first, Exchange.bothWays(10, () -> Items.EMERALD, 1, () -> gold));
        TavernTokensApi.registerExchange(TavernTokens.id("test_dirt"), Exchange.oneWay(1, () -> Items.DIRT, 1, () -> gold));
        TavernTokensApi.registerExchange(TavernTokens.id("test_missing"), Exchange.oneWay(1, () -> null, 1, () -> gold));
        TavernTokensApi.registerExchange(TavernTokens.id("test_same"), Exchange.oneWay(1, () -> gold, 2, () -> gold));
        CoinExchange changed = new CoinExchange(Items.EMERALD, 3, ModItems.IRON_COIN.get(), 2);
        CoinExchange ruby = new CoinExchange(Items.EMERALD, 10, gold, 1);
        check(helper, CoinConversion.exchanges().equals(List.of(ruby, changed)), "adding exchanges, with the earlier change");
        config.conversionReduction.set(10f);
        check(helper, CoinConversion.exchangesBack().equals(List.of(new CoinExchange(gold, 1, Items.EMERALD, 10, 1000))), "reducing the way back");
        config.conversionReduction.set(0f);

        TestPlayer player = new TestPlayer(helper);
        Wallet wallet = Wallet.of(player);
        wallet.deposit(Items.EMERALD, 25);
        ExchangeMenu menu = new ExchangeMenu(1, player);
        menu.clickMenuButton(player, CoinMenu.CLEAR_AMOUNT);
        menu.clickMenuButton(player, 2);
        menu.clickMenuButton(player, 0);
        menu.clickMenuButton(player, ExchangeMenu.EXCHANGE);
        check(helper, wallet.count(Items.EMERALD) == 5 && wallet.count(gold) == 2, "using the exchange of a mod");

        config.coinConversions.set("1 gold_coin -> 7 minecraft:emerald");
        check(helper, CoinConversion.exchanges().equals(List.of(new CoinExchange(gold, 1, Items.EMERALD, 7), changed)) && CoinConversion.exchangesBack().isEmpty(),
            "preferring the config for the same coins");
        config.allowModExchanges.set(false);
        check(helper, CoinConversion.exchanges().size() == 1, "turning the exchanges of mods off");
        config.allowModExchanges.set(true);
        config.coinConversions.set("");

        TavernTokensApi.removeExchange(first);
        check(helper, CoinConversion.exchanges().equals(List.of(changed)), "removing an exchange");
        TavernTokensApi.replaceExchange(first, Exchange.oneWay(20, () -> Items.EMERALD, 1, () -> gold));
        check(helper, CoinConversion.exchanges().equals(List.of(new CoinExchange(Items.EMERALD, 20, gold, 1), changed)), "bringing it back");
        checkRefused(helper, () -> TavernTokensApi.registerExchange(first, Exchange.oneWay(1, () -> Items.EMERALD, 1, () -> gold)), "a used ID");
        checkRefused(helper, () -> Exchange.oneWay(0, () -> Items.EMERALD, 1, () -> gold), "an empty side");
        helper.succeed();
    }

    private static void checkRefused(GameTestHelper helper, Runnable action, String name) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            return;
        }
        helper.fail("Allowed " + name);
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
            ((List<?>) field(RegisteredItems.class, "ENTRIES").get(null)).clear();
            ((Map<?, ?>) field(RegisteredExchanges.class, "REGISTERED").get(null)).clear();
            ((Map<?, ?>) field(RegisteredExchanges.class, "CHANGES").get(null)).clear();
            field(RegisteredItems.class, "resolved").set(null, null);
            field(RegisteredExchanges.class, "resolved").set(null, null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot clear what was registered", e);
        }
    }

    private static Field field(Class<?> owner, String name) throws NoSuchFieldException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static void check(GameTestHelper helper, boolean condition, String name) {
        helper.assertTrue(condition, "Failed at " + name);
    }
}
