package com.traverse.taverntokens;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.traverse.taverntokens.config.TavernTokensConfig;
import com.traverse.taverntokens.networking.backend.ServerConnection;
import com.traverse.taverntokens.registry.ModMenus;
import com.traverse.taverntokens.registry.ModTags;
import com.traverse.taverntokens.screens.WalletScreen;
import com.traverse.taverntokens.utils.ModLoader;
import com.traverse.taverntokens.utils.PlatformHook;
import com.traverse.taverntokens.utils.Version;
import com.traverse.taverntokens.wallet.WalletContainerMenu;

import de.maxhenkel.configbuilder.ConfigBuilder;
import net.minecraft.client.gui.screens.MenuScreens;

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

        MenuScreens.<WalletContainerMenu, WalletScreen>register(ModMenus.WALLET_SCREEN_HANDLER.get(), (gui, inventory, title) -> new WalletScreen(gui, inventory, title));
    }

    private void initConfig() {
        if (CONFIG == null) {
            CONFIG = ConfigBuilder.builder(TavernTokensConfig::new)
                    .path(getConfigFolder().resolve(MOD_ID).resolve("taverntokens.properties")).build();
        }
    }

    public static void tick() {
        ServerConnection.tick();
    }

    public static String getTranslationKey(String category, String... path) {
        if (path.length == 0)
            return category + "." + MOD_ID;
        else
            return category + "." + MOD_ID + "." + String.join(".", path);
    }

    public abstract Path getConfigFolder();
}