package dev.leialoha.mods.taverntokens.registry;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.item.BagMenu;
import dev.leialoha.mods.taverntokens.kiosk.KioskMenu;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistrationProvider;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistryObject;
import dev.leialoha.mods.taverntokens.wallet.ExchangeMenu;
import dev.leialoha.mods.taverntokens.wallet.WalletContainerMenu;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    public static final ModRegistrationProvider<MenuType<?>> MENUS = ModRegistrationProvider.of(BuiltInRegistries.MENU, TavernTokens.MOD_ID);

    public static final ModRegistryObject<MenuType<WalletContainerMenu>> WALLET_SCREEN_HANDLER = MENUS.register("wallet_screen_handler", create(WalletContainerMenu::new));
    public static final ModRegistryObject<MenuType<KioskMenu>> WALLET_KIOSK = MENUS.register("wallet_kiosk", create(KioskMenu::new));
    public static final ModRegistryObject<MenuType<BagMenu>> MONEY_BAG = MENUS.register("money_bag", create(BagMenu::new));
    public static final ModRegistryObject<MenuType<ExchangeMenu>> COIN_EXCHANGE = MENUS.register("coin_exchange", create(ExchangeMenu::new));

    private static <T extends AbstractContainerMenu> MenuType<T> create(MenuType.MenuSupplier<T> supplier) {
        return new MenuType<T>(supplier, FeatureFlags.DEFAULT_FLAGS);
    }

    public static ModRegistrationProvider<MenuType<?>> bootStrap() {
        return MENUS;
    }

}