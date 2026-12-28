package dev.leialoha.mods.taverntokens.registry;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.item.BagItem;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistrationProvider;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistryObject;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=26.1 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.network.chat.Component;

public final class ModItems {
    public static final ModRegistrationProvider<Item> ITEMS = ModRegistrationProvider.of(BuiltInRegistries.ITEM, TavernTokens.MOD_ID);

    public static final ModRegistryObject<Item> MONEY_BAG = ITEMS.register("money_bag", new BagItem(properties("money_bag").stacksTo(1)));
    public static final ModRegistryObject<Item> COPPER_COIN = ITEMS.register("copper_coin", new Item(properties("copper_coin")));
    public static final ModRegistryObject<Item> IRON_COIN = ITEMS.register("iron_coin", new Item(properties("iron_coin")));
    public static final ModRegistryObject<Item> GOLD_COIN = ITEMS.register("gold_coin", new Item(properties("gold_coin")));
    public static final ModRegistryObject<Item> NETHERITE_COIN = ITEMS.register("netherite_coin", new Item(properties("netherite_coin")));
    //? if >=26.1 {
    /*public static final ModRegistryObject<Item> COIN_PRESS = ITEMS.register("coin_press", new BlockItem(ModBlocks.COIN_PRESS.get(), properties("coin_press").useBlockDescriptionPrefix()));
    public static final ModRegistryObject<Item> WALLET_KIOSK = ITEMS.register("wallet_kiosk", new BlockItem(ModBlocks.WALLET_KIOSK.get(), properties("wallet_kiosk").useBlockDescriptionPrefix()));
    public static final ModRegistryObject<Item> TIP_JAR = ITEMS.register("tip_jar", new BlockItem(ModBlocks.TIP_JAR.get(), properties("tip_jar").useBlockDescriptionPrefix()));
    public static final ModRegistryObject<Item> PIGGY_BANK = ITEMS.register("piggy_bank", new BlockItem(ModBlocks.PIGGY_BANK.get(), properties("piggy_bank").useBlockDescriptionPrefix()));
    *///?} else {
    public static final ModRegistryObject<Item> COIN_PRESS = ITEMS.register("coin_press", new BlockItem(ModBlocks.COIN_PRESS.get(), properties("coin_press")));
    public static final ModRegistryObject<Item> WALLET_KIOSK = ITEMS.register("wallet_kiosk", new BlockItem(ModBlocks.WALLET_KIOSK.get(), properties("wallet_kiosk")));
    public static final ModRegistryObject<Item> TIP_JAR = ITEMS.register("tip_jar", new BlockItem(ModBlocks.TIP_JAR.get(), properties("tip_jar")));
    public static final ModRegistryObject<Item> PIGGY_BANK = ITEMS.register("piggy_bank", new BlockItem(ModBlocks.PIGGY_BANK.get(), properties("piggy_bank")));
    //?}

    private static Item.Properties properties(String name) {
        //? if >=26.1 {
        /*return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, TavernTokens.id(name)));
        *///?} else {
        return new Item.Properties();
        //?}
    }

    public static ModRegistrationProvider<Item> bootStrap() {
        return ITEMS;
    }

    public static CreativeModeTab CREATIVE_TAB = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 1)
            .title(Component.translatable("itemGroup." + TavernTokens.MOD_ID))
            .icon(() -> new ItemStack(MONEY_BAG.get()))
            .displayItems((itemDisplayParameters, output) -> {
                output.accept(MONEY_BAG.get());
                output.accept(COPPER_COIN.get());
                output.accept(IRON_COIN.get());
                output.accept(GOLD_COIN.get());
                output.accept(NETHERITE_COIN.get());
            })
            .build();
}