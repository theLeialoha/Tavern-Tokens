package dev.leialoha.mods.taverntokens;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.leialoha.mods.taverntokens.config.TavernTokensConfig;
import dev.leialoha.mods.taverntokens.item.BagMenu;
import dev.leialoha.mods.taverntokens.kiosk.KioskMenu;
import dev.leialoha.mods.taverntokens.press.CoinPressMenu;
import dev.leialoha.mods.taverntokens.registry.ModMenus;
import dev.leialoha.mods.taverntokens.registry.ModTags;
import dev.leialoha.mods.taverntokens.screens.BagScreen;
import dev.leialoha.mods.taverntokens.screens.CoinPressScreen;
import dev.leialoha.mods.taverntokens.screens.KioskScreen;
import dev.leialoha.mods.taverntokens.screens.WalletScreen;
import dev.leialoha.mods.taverntokens.utils.ModLoader;
import dev.leialoha.mods.taverntokens.utils.PlatformHook;
import dev.leialoha.mods.taverntokens.utils.Version;
import dev.leialoha.mods.taverntokens.wallet.WalletContainerMenu;

import de.maxhenkel.configbuilder.ConfigBuilder;
import dev.leialoha.backend.LeialohaBackend;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.ResourceLocation;

public abstract class TavernTokens {

    public static TavernTokensConfig CONFIG;
    public static final String MOD_ID = "taverntokens";
    public static final String MOD_NAME = "TavernTokens";
    public static final ModLoader MOD_LOADER = PlatformHook.get().getLoader();
    public static final Version VERSION = Version.of(PlatformHook.get()::getVersion);
    public static final Version MC_VERSION = Version.of(PlatformHook.get()::getMinecraftVersion);
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public void init() {
        initConfig();
        ModTags.register();

        TavernTokens.LOGGER.info("Loading {} on {}", MOD_NAME, MOD_LOADER);
        TavernTokens.LOGGER.info("Version {} on Minecraft {}", VERSION, MC_VERSION);
    }

    public void initClient() {
        initConfig();
        LeialohaBackend.get().register(MOD_ID, VERSION.toString());

        //? if <26.4 {
        MenuScreens.<WalletContainerMenu, WalletScreen>register(ModMenus.WALLET_SCREEN_HANDLER.get(), (gui, inventory, title) -> new WalletScreen(gui, inventory, title));
        MenuScreens.<CoinPressMenu, CoinPressScreen>register(ModMenus.COIN_PRESS.get(), CoinPressScreen::new);
        MenuScreens.<KioskMenu, KioskScreen>register(ModMenus.WALLET_KIOSK.get(), KioskScreen::new);
        MenuScreens.<BagMenu, BagScreen>register(ModMenus.MONEY_BAG.get(), BagScreen::new);
        //?}
    }

    public static ResourceLocation id(String path) {
        return id(MOD_ID, path);
    }

    public static ResourceLocation id(String namespace, String path) {
        //? if >=1.21 {
        /*return ResourceLocation.fromNamespaceAndPath(namespace, path);
        *///?} else {
        return new ResourceLocation(namespace, path);
        //?}
    }

    private void initConfig() {
        if (CONFIG == null) {
            CONFIG = ConfigBuilder.builder(TavernTokensConfig::new)
                    .path(getConfigFolder().resolve(MOD_ID).resolve("taverntokens.properties")).build();
        }
    }

    public static String getTranslationKey(String category, String... path) {
        if (path.length == 0)
            return category + "." + MOD_ID;
        else
            return category + "." + MOD_ID + "." + String.join(".", path);
    }

    public abstract Path getConfigFolder();
}