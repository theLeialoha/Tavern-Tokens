package dev.leialoha.mods.taverntokens;

import java.nio.file.Path;
import java.util.function.Supplier;

import com.mojang.brigadier.CommandDispatcher;
import dev.leialoha.mods.taverntokens.commands.TavernTokenCommands;
import dev.leialoha.mods.taverntokens.registry.ForgeModKeybinds;
import dev.leialoha.mods.taverntokens.registry.ModBlockEntities;
import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModCreativeTabs;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.registry.ModMenus;
import dev.leialoha.mods.taverntokens.registry.ModRecipes;
import dev.leialoha.mods.taverntokens.renderer.CoinJarRenderer;
import dev.leialoha.mods.taverntokens.renderer.CoinPressRenderer;
import dev.leialoha.mods.taverntokens.renderer.KioskRenderer;
import dev.leialoha.mods.taverntokens.integration.ClothConfigIntegration;
import dev.leialoha.mods.taverntokens.integration.computercraft.ComputerCraftIntegration;
import dev.leialoha.mods.taverntokens.screens.ConfigScreen;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistrationProvider;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistryEntry;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.registries.RegisterEvent;

@Mod(TavernTokens.MOD_ID)
@EventBusSubscriber(modid = TavernTokens.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ForgeTavernTokens extends TavernTokens {

    protected IEventBus eventBus;

    public ForgeTavernTokens() {
        this(FMLJavaModLoadingContext.get());
    }

    public ForgeTavernTokens(FMLJavaModLoadingContext context) {
        this.eventBus = context.getModEventBus();

        // ForgeModTags.register();
        // ForgeModItems.ITEMS.register(eventBus);
        // ForgeModItems.TAB.register(eventBus);
        // ForgeModItems.register();
        // ForgeModMenus.register();

        eventBus.addListener(this::commonSetup);

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            eventBus.addListener(this::clientSetup);
            eventBus.addListener(ForgeModKeybinds::registerKeybinds);
            eventBus.addListener(Client::registerRenderers);
            MinecraftForge.EVENT_BUS.addListener(ForgeTavernTokens::registerClientCommands);
            Client.registerConfigScreen();
        });
    }

    public void commonSetup(FMLCommonSetupEvent event) {
        init();
        if (ModList.get().isLoaded("computercraft")) event.enqueueWork(ComputerCraftIntegration::register);
    }

    public void clientSetup(FMLClientSetupEvent event) {
        initClient();
    }

    @Override
    public Path getConfigFolder() {
        return FMLLoader.getGamePath().resolve("config");
    }

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        // ForgeExampleMod.LOGGER.info("HELLO FROM MOD REGISTRATION");

        register(event, () -> ModBlocks.bootStrap());
        register(event, () -> ModBlockEntities.bootStrap());
        register(event, () -> ModItems.bootStrap());
        register(event, () -> ModRecipes.TYPES);
        register(event, () -> ModRecipes.SERIALIZERS);
        register(event, () -> ModMenus.bootStrap());
        register(event, () -> ModCreativeTabs.bootStrap());
    }

    private static void registerClientCommands(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        CommandBuildContext buildContext = event.getBuildContext();

        TavernTokenCommands.register(dispatcher, buildContext);
    }

    private static <T> void register(RegisterEvent event, Supplier<ModRegistrationProvider<T>> object) {
        ModRegistrationProvider<T> provider = object.get();

        event.register(provider.getRegisteryKey(), helper -> {
            for (ModRegistryEntry<T> entry : provider.getEntries())
                helper.register(entry.location, entry.value);
        });

    }

    private static final class Client {

        private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ModBlockEntities.COIN_PRESS.get(), CoinPressRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.WALLET_KIOSK.get(), KioskRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.COIN_JAR.get(), CoinJarRenderer::new);
        }

        private static void registerConfigScreen() {
            ModLoadingContext.get().registerExtensionPoint(ConfigScreenFactory.class, () -> new ConfigScreenFactory((minecraft, parent) ->
                ModList.get().isLoaded("cloth_config") ? ClothConfigIntegration.createConfigScreen(parent) : new ConfigScreen(parent)));
        }
    }
}
