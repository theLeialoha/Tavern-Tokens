package dev.leialoha.mods.taverntokens;

import java.nio.file.Path;

import dev.leialoha.mods.taverntokens.commands.TavernTokenCommands;
import dev.leialoha.mods.taverntokens.integration.ClothConfigIntegration;
import dev.leialoha.mods.taverntokens.integration.computercraft.ComputerCraftIntegration;
import dev.leialoha.mods.taverntokens.item.BagItemTooltip;
import dev.leialoha.mods.taverntokens.item.ClientBagItemTooltip;
import dev.leialoha.mods.taverntokens.networking.OpenWalletPayload;
import dev.leialoha.mods.taverntokens.networking.PacketHandler;
import dev.leialoha.mods.taverntokens.networking.UpdateWalletPayload;
import dev.leialoha.mods.taverntokens.registry.ModBlockEntities;
import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModCreativeTabs;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.registry.ModMenus;
import dev.leialoha.mods.taverntokens.registry.ModRecipes;
import dev.leialoha.mods.taverntokens.registry.NeoForgeModKeybinds;
import dev.leialoha.mods.taverntokens.renderer.CoinJarRenderer;
import dev.leialoha.mods.taverntokens.renderer.CoinPressRenderer;
import dev.leialoha.mods.taverntokens.renderer.KioskRenderer;
import dev.leialoha.mods.taverntokens.screens.ConfigScreen;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistrationProvider;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistryEntry;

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
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
*///?}
import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
//? if <26.4
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(TavernTokens.MOD_ID)
public class NeoForgeTavernTokens extends TavernTokens {

    public NeoForgeTavernTokens(IEventBus eventBus, ModContainer container, Dist dist) {
        eventBus.addListener(FMLCommonSetupEvent.class, event -> init());
        eventBus.addListener(NeoForgeTavernTokens::registerContent);
        eventBus.addListener(NeoForgeTavernTokens::registerPackets);
        if (ModList.get().isLoaded("computercraft")) eventBus.addListener(ComputerCraftIntegration::register);
        if (dist.isClient()) Client.register(this, eventBus, container);
    }

    @Override
    public Path getConfigFolder() {
        return FMLPaths.CONFIGDIR.get();
    }

    private static void registerContent(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.BLOCK)) register(event, ModBlocks.bootStrap());
        else if (event.getRegistryKey().equals(Registries.BLOCK_ENTITY_TYPE)) register(event, ModBlockEntities.bootStrap());
        else if (event.getRegistryKey().equals(Registries.ITEM)) register(event, ModItems.bootStrap());
        else if (event.getRegistryKey().equals(Registries.RECIPE_TYPE)) register(event, ModRecipes.TYPES);
        else if (event.getRegistryKey().equals(Registries.RECIPE_SERIALIZER)) register(event, ModRecipes.SERIALIZERS);
        else if (event.getRegistryKey().equals(Registries.MENU)) register(event, ModMenus.bootStrap());
        else if (event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) register(event, ModCreativeTabs.bootStrap());
    }

    private static <T> void register(RegisterEvent event, ModRegistrationProvider<T> provider) {
        event.register(provider.getRegisteryKey(), helper -> {
            for (ModRegistryEntry<T> entry : provider.getEntries()) helper.register(entry.location, entry.value);
        });
    }

    private static void registerPackets(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional()
            .playToServer(OpenWalletPayload.TYPE, OpenWalletPayload.CODEC, (payload, context) -> PacketHandler.openWallet(context.player()))
            .playToClient(UpdateWalletPayload.TYPE, UpdateWalletPayload.CODEC, (payload, context) -> PacketHandler.receiveWalletSlot(context.player(), payload));
    }

    private static final class Client {

        private static void register(NeoForgeTavernTokens mod, IEventBus eventBus, ModContainer container) {
            eventBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(mod::initClient));
            eventBus.addListener(NeoForgeModKeybinds::registerKeybinds);
            //? if >=26.4 {
            /*eventBus.addListener(RegisterEvent.class, event -> event.register(ClientRegistries.MENU_SCREEN, id("wallet_screen_handler"),
                () -> (MenuScreens.ScreenConstructor<WalletContainerMenu, WalletScreen>) WalletScreen::new));
            eventBus.addListener(RegisterEvent.class, event -> event.register(ClientRegistries.MENU_SCREEN, id("wallet_kiosk"),
                () -> (MenuScreens.ScreenConstructor<KioskMenu, KioskScreen>) KioskScreen::new));
            eventBus.addListener(RegisterEvent.class, event -> event.register(ClientRegistries.MENU_SCREEN, id("money_bag"),
                () -> (MenuScreens.ScreenConstructor<BagMenu, BagScreen>) BagScreen::new));
            eventBus.addListener(RegisterEvent.class, event -> event.register(ClientRegistries.MENU_SCREEN, id("coin_exchange"),
                () -> (MenuScreens.ScreenConstructor<ExchangeMenu, ExchangeScreen>) ExchangeScreen::new));
            eventBus.addListener(RegisterEvent.class, event -> event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, id("coin_press"),
                () -> (BlockEntityRendererProvider<CoinPressBlockEntity, CoinPressRenderer.State>) CoinPressRenderer::new));
            eventBus.addListener(RegisterEvent.class, event -> event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, id("wallet_kiosk"),
                () -> (BlockEntityRendererProvider<KioskBlockEntity, KioskRenderer.State>) KioskRenderer::new));
            eventBus.addListener(RegisterEvent.class, event -> event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, id("coin_jar"),
                () -> (BlockEntityRendererProvider<CoinJarBlockEntity, CoinJarRenderer.State>) CoinJarRenderer::new));
            *///?} else {
            eventBus.addListener(EntityRenderersEvent.RegisterRenderers.class,
                event -> event.registerBlockEntityRenderer(ModBlockEntities.COIN_PRESS.get(), CoinPressRenderer::new));
            eventBus.addListener(EntityRenderersEvent.RegisterRenderers.class,
                event -> event.registerBlockEntityRenderer(ModBlockEntities.WALLET_KIOSK.get(), KioskRenderer::new));
            eventBus.addListener(EntityRenderersEvent.RegisterRenderers.class,
                event -> event.registerBlockEntityRenderer(ModBlockEntities.COIN_JAR.get(), CoinJarRenderer::new));
            //?}
            eventBus.addListener(RegisterClientTooltipComponentFactoriesEvent.class,
                event -> event.register(BagItemTooltip.class, ClientBagItemTooltip::new));
            NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class,
                event -> TavernTokenCommands.register(event.getDispatcher(), event.getBuildContext()));
            container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory) (modContainer, parent) ->
                ModList.get().isLoaded("cloth_config") ? ClothConfigIntegration.createConfigScreen(parent) : new ConfigScreen(parent));
        }
    }
}
