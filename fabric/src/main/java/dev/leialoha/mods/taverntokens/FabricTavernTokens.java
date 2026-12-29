package dev.leialoha.mods.taverntokens;

import java.nio.file.Path;

import dev.leialoha.mods.taverntokens.commands.TavernTokenCommands;
//? if >=1.21 {
/*import dev.leialoha.mods.taverntokens.item.BagItemTooltip;
import dev.leialoha.mods.taverntokens.item.ClientBagItemTooltip;
import dev.leialoha.mods.taverntokens.networking.OpenWalletPayload;
import dev.leialoha.mods.taverntokens.networking.PacketHandler;
import dev.leialoha.mods.taverntokens.networking.UpdateWalletPayload;
*///?}
import dev.leialoha.mods.taverntokens.integration.computercraft.ComputerCraftIntegration;
import dev.leialoha.mods.taverntokens.registry.FabricModKeybinds;
import dev.leialoha.mods.taverntokens.registry.ModBlockEntities;
import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModCreativeTabs;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.registry.ModMenus;
import dev.leialoha.mods.taverntokens.registry.ModRecipes;
import dev.leialoha.mods.taverntokens.renderer.CoinJarRenderer;
import dev.leialoha.mods.taverntokens.renderer.CoinPressRenderer;
import dev.leialoha.mods.taverntokens.renderer.KioskRenderer;
import dev.leialoha.mods.taverntokens.utils.PlatformHook;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistrationProvider;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistryEntry;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
//? if <26.1
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
//? if >=1.21 {
/*import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
*///?}
//? if >=26.1 {
/*import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
*///?} elif >=1.21 {
/*import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
*///?}
import net.fabricmc.loader.api.FabricLoader;
//? if >=26.4 {
/*import dev.leialoha.mods.taverntokens.item.BagMenu;
import dev.leialoha.mods.taverntokens.jar.CoinJarBlockEntity;
import dev.leialoha.mods.taverntokens.kiosk.KioskBlockEntity;
import dev.leialoha.mods.taverntokens.kiosk.KioskMenu;
import dev.leialoha.mods.taverntokens.press.CoinPressBlockEntity;
import dev.leialoha.mods.taverntokens.screens.BagScreen;
import dev.leialoha.mods.taverntokens.screens.ExchangeScreen;
import dev.leialoha.mods.taverntokens.screens.KioskScreen;
import dev.leialoha.mods.taverntokens.screens.WalletScreen;
import dev.leialoha.mods.taverntokens.wallet.ExchangeMenu;
import dev.leialoha.mods.taverntokens.wallet.WalletContainerMenu;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
*///?} else {
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
//?}
//? if <26.1
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Registry;

public class FabricTavernTokens extends TavernTokens implements ModInitializer, ClientModInitializer {

    @Override
    public void onInitialize() {
        init();

        register(ModBlocks.bootStrap());
        register(ModBlockEntities.bootStrap());
        register(ModItems.bootStrap());
        register(ModRecipes.TYPES);
        register(ModRecipes.SERIALIZERS);
        register(ModMenus.bootStrap());
        register(ModCreativeTabs.bootStrap());
        if (PlatformHook.get().isModLoaded("computercraft")) ComputerCraftIntegration.register();

        //? if >=1.21 {
        /*registerPackets();
        ServerPlayNetworking.registerGlobalReceiver(OpenWalletPayload.TYPE, (payload, context) -> PacketHandler.openWallet(context.player()));
        *///?}
    }

    //? if >=26.1 {
    /*private static void registerPackets() {
        PayloadTypeRegistry.serverboundPlay().register(OpenWalletPayload.TYPE, OpenWalletPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(UpdateWalletPayload.TYPE, UpdateWalletPayload.CODEC);
    }
    *///?} elif >=1.21 {
    /*private static void registerPackets() {
        PayloadTypeRegistry.playC2S().register(OpenWalletPayload.TYPE, OpenWalletPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(UpdateWalletPayload.TYPE, UpdateWalletPayload.CODEC);
    }
    *///?}

    @Override
    public void onInitializeClient() {
        initClient();

        Client.register();
    }

    @Override
    public Path getConfigFolder() {
        return FabricLoader.getInstance().getConfigDir();
    }

    private static <V> void register(ModRegistrationProvider<V> bootStrap) {
        Registry<V> registery = bootStrap.getRegistery();
        for (ModRegistryEntry<V> entry : bootStrap.getEntries()) {
            Registry.register(registery, entry.location, entry.value);
        }
    }

    private static final class Client {

        private static void register() {
            FabricModKeybinds.register();

            //? if >=26.4 {
            /*Registry.register(BuiltInClientRegistries.MENU_SCREEN, id("wallet_screen_handler"), (MenuScreens.ScreenConstructor<WalletContainerMenu, WalletScreen>) WalletScreen::new);
            Registry.register(BuiltInClientRegistries.MENU_SCREEN, id("wallet_kiosk"), (MenuScreens.ScreenConstructor<KioskMenu, KioskScreen>) KioskScreen::new);
            Registry.register(BuiltInClientRegistries.MENU_SCREEN, id("money_bag"), (MenuScreens.ScreenConstructor<BagMenu, BagScreen>) BagScreen::new);
            Registry.register(BuiltInClientRegistries.MENU_SCREEN, id("coin_exchange"), (MenuScreens.ScreenConstructor<ExchangeMenu, ExchangeScreen>) ExchangeScreen::new);
            Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, id("coin_press"), (BlockEntityRendererProvider<CoinPressBlockEntity, CoinPressRenderer.State>) CoinPressRenderer::new);
            Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, id("wallet_kiosk"), (BlockEntityRendererProvider<KioskBlockEntity, KioskRenderer.State>) KioskRenderer::new);
            Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, id("coin_jar"), (BlockEntityRendererProvider<CoinJarBlockEntity, CoinJarRenderer.State>) CoinJarRenderer::new);
            *///?} else {
            BlockEntityRenderers.register(ModBlockEntities.COIN_PRESS.get(), CoinPressRenderer::new);
            BlockEntityRenderers.register(ModBlockEntities.WALLET_KIOSK.get(), KioskRenderer::new);
            BlockEntityRenderers.register(ModBlockEntities.COIN_JAR.get(), CoinJarRenderer::new);
            //?}
            //? if <26.1
            BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.TIP_JAR.get(), RenderType.cutout());

            //? if >=26.1 {
            /*ClientTooltipComponentCallback.EVENT.register(data -> data instanceof BagItemTooltip tooltip ? new ClientBagItemTooltip(tooltip) : null);
            *///?} elif >=1.21 {
            /*TooltipComponentCallback.EVENT.register(data -> data instanceof BagItemTooltip tooltip ? new ClientBagItemTooltip(tooltip) : null);
            *///?}
            //? if >=1.21 {
            /*ClientPlayNetworking.registerGlobalReceiver(UpdateWalletPayload.TYPE, (payload, context) -> PacketHandler.receiveWalletSlot(context.player(), payload));
            *///?}

            ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> {
                TavernTokenCommands.register(dispatcher, buildContext);
            });
        }
    }
}
