package dev.leialoha.mods.taverntokens.gametest;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.config.TavernTokensConfig;
import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.item.BagItem;
import dev.leialoha.mods.taverntokens.item.BagMenu;
import dev.leialoha.mods.taverntokens.jar.CoinJarBlockEntity;
import dev.leialoha.mods.taverntokens.kiosk.KioskBlockEntity;
import dev.leialoha.mods.taverntokens.kiosk.KioskMenu;
import dev.leialoha.mods.taverntokens.networking.PacketHandler;
import dev.leialoha.mods.taverntokens.press.CoinPressBlock;
import dev.leialoha.mods.taverntokens.press.CoinPressBlockEntity;
import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.screens.ConfigScreen;
import dev.leialoha.mods.taverntokens.screens.SignalSlider;
import dev.leialoha.mods.taverntokens.screens.WalletButton;
import dev.leialoha.mods.taverntokens.wallet.Currencies;
import dev.leialoha.mods.taverntokens.wallet.ExchangeMenu;
import dev.leialoha.mods.taverntokens.wallet.WalletContainerMenu;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;

import dev.silentsean.mod.testkit.ClientGameTests;
import dev.silentsean.mod.testkit.ClientSteps;
import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.TestCleanup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
//? if >=26.1 {
/*import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
*///?}
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
//? if >=26.1
//import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.CommonComponents;
//? if >=26.2
//import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@ClientGameTests(TavernTokens.MOD_ID)
public final class WalletClientGameTests {

    //? if >=26.3 {
    /*private static final int LEFT_BUTTON = 1;
    *///?} elif >=26.1 {
    /*private static final int LEFT_BUTTON = 0;
    *///?}

    private WalletClientGameTests() {}

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.wallet", timeoutTicks = 1200)
    public static void walletScreenOpens(GameTestHelper helper) {
        var sequence = helper.startSequence();
        ClientSteps.onClient(sequence, minecraft -> PacketHandler.requestWallet());
        waitForWallet(sequence);
        ClientSteps.screenshot(sequence, "wallet-screen", true);
        ClientSteps.onClient(sequence, minecraft -> minecraft.player.closeContainer());
        sequence.thenSucceed();
    }

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.wallet_api", timeoutTicks = 1200)
    public static void openWalletShowsApiChanges(GameTestHelper helper) {
        ServerPlayer player = helper.getLevel().getServer().getPlayerList().getPlayers().get(0);
        TestCleanup.after(helper, () -> ((PlayerWithBagInventory) player).getWalletInventory().clearContent());
        Wallet wallet = Wallet.of(player);

        var sequence = helper.startSequence();
        ClientSteps.onClient(sequence, minecraft -> PacketHandler.requestWallet());
        waitForWallet(sequence);
        sequence.thenExecute(() -> wallet.deposit(ModItems.GOLD_COIN.get(), 5000));
        waitForGold(sequence, 5000);
        sequence.thenExecute(() -> wallet.withdraw(ModItems.GOLD_COIN.get(), 1000));
        waitForGold(sequence, 4000);
        ClientSteps.screenshot(sequence, "wallet-api", true);
        sequence.thenExecute(() -> wallet.withdraw(ModItems.GOLD_COIN.get(), 4000));
        waitForGold(sequence, 0);
        ClientSteps.onClient(sequence, minecraft -> minecraft.player.closeContainer());
        sequence.thenSucceed();
    }

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.inventory", timeoutTicks = 1200)
    public static void inventoryHasTheWalletButton(GameTestHelper helper) {
        ServerPlayer player = helper.getLevel().getServer().getPlayerList().getPlayers().get(0);
        TestCleanup.after(helper, () -> flyIn(player, GameType.CREATIVE));
        flyIn(player, GameType.SURVIVAL);

        var sequence = helper.startSequence();
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (minecraft.player.getAbilities().instabuild) throw failure("Still waiting for survival mode");
        }));
        ClientSteps.onClient(sequence, minecraft -> {
            InventoryScreen screen = new InventoryScreen(minecraft.player);
            minecraft.setScreen(screen);
            helper.assertTrue(screen.children().stream().anyMatch(WalletButton.class::isInstance), "The inventory has no wallet button");
        });
        ClientSteps.screenshot(sequence, "inventory", true);
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.clickWidget(minecraft, WalletButton.class::isInstance));
        waitForWallet(sequence);
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.clickWidget(minecraft, WalletButton.class::isInstance));
        ClientSteps.onClient(sequence, minecraft -> {
            //? if >=26.2 {
            /*boolean inventoryOpen = minecraft.gui.screen() instanceof InventoryScreen;
            *///?} else {
            boolean inventoryOpen = minecraft.screen instanceof InventoryScreen;
            //?}
            helper.assertTrue(inventoryOpen, "The back button did not open the inventory");
            minecraft.player.closeContainer();
        });
        sequence.thenSucceed();
    }

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.coin_jars", timeoutTicks = 1200)
    public static void jarsTakeCoinsFromTheHand(GameTestHelper helper) {
        ServerPlayer player = helper.getLevel().getServer().getPlayerList().getPlayers().get(0);
        TestCleanup.after(helper, () -> player.getInventory().clearContent());
        BlockPos pos = new BlockPos(4, 2, 4);
        helper.setBlock(pos, ModBlocks.TIP_JAR.get());
        helper.setBlock(pos.west(), ModBlocks.PIGGY_BANK.get());
        helper.setBlock(pos.east(), ModBlocks.TIP_JAR.get());
        CoinJarBlockEntity jar = (CoinJarBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));

        var sequence = helper.startSequence();
        sequence.thenExecute(() -> player.getInventory().clearContent());
        sequence.thenExecute(() -> ClientSteps.lookAt(helper, pos, Direction.NORTH, 1.5));
        for (Item coin : List.of(ModItems.COPPER_COIN.get(), ModItems.IRON_COIN.get(), ModItems.GOLD_COIN.get())) {
            ClientSteps.holdItem(sequence, helper, 0, new ItemStack(coin, 8));
            sequence.thenWaitUntil(ClientSteps.waitForCrosshair(helper, pos));
            for (int click = 0; click < 8; click++) {
                int left = 7 - click;
                ClientSteps.onClient(sequence, ClientSteps::useCrosshair);
                sequence.thenWaitUntil(() -> {
                    if (player.getMainHandItem().getCount() != left) throw failure("The coin was not put in");
                });
            }
            sequence.thenIdle(CoinJarBlockEntity.CLICK_TICKS + 1);
        }
        sequence.thenExecute(() -> helper.assertTrue(jar.coins().size() == 3, "Expected three kinds of coins but found " + jar.coins()));
        sequence.thenIdle(20);
        ClientSteps.screenshot(sequence, "coin-jars", false);
        sequence.thenExecute(() -> ClientSteps.lookAt(helper, pos, Direction.SOUTH, 1));
        sequence.thenIdle(20);
        ClientSteps.screenshot(sequence, "coin-pile", false);
        sequence.thenExecute(() -> ClientSteps.lookAt(helper, pos, Direction.NORTH, 1.5));
        sequence.thenWaitUntil(ClientSteps.waitForCrosshair(helper, pos));
        sequence.thenIdle(5);
        ClientSteps.onClient(sequence, ClientSteps::useCrosshair);
        sequence.thenWaitUntil(() -> {
            if (player.getInventory().countItem(ModItems.GOLD_COIN.get()) != 8) throw failure("The coins were not taken");
        });
        sequence.thenExecute(() -> {
            player.getInventory().setItem(0, new ItemStack(ModItems.TIP_JAR.get()));
            player.getInventory().setItem(1, new ItemStack(ModItems.PIGGY_BANK.get()));
        });
        sequence.thenExecute(() -> ClientSteps.lookAt(helper, pos.west(), Direction.NORTH, 1));
        sequence.thenIdle(20);
        ClientSteps.screenshot(sequence, "piggy-bank", true);
        sequence.thenExecute(() -> helper.setBlock(pos.west(), ModBlocks.PIGGY_BANK.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)));
        sequence.thenIdle(10);
        ClientSteps.screenshot(sequence, "piggy-bank-side", false);
        sequence.thenExecute(() -> {
            helper.setBlock(pos, Blocks.GRASS_BLOCK);
            helper.setBlock(pos.west(), ModBlocks.PIGGY_BANK.get());
            ClientSteps.lookAt(helper, pos, Direction.NORTH, 1.5);
        });
        sequence.thenIdle(20);
        ClientSteps.screenshot(sequence, "piggy-bank-size", false);
        sequence.thenSucceed();
    }

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.coin_jar_breaking", timeoutTicks = 400)
    public static void breakingJarsFillsTheWallet(GameTestHelper helper) {
        ServerPlayer player = helper.getLevel().getServer().getPlayerList().getPlayers().get(0);
        long maxHeldAmount = TavernTokens.CONFIG.maxHeldAmount.get();
        GameType mode = player.gameMode.getGameModeForPlayer();
        boolean flying = player.getAbilities().flying;
        Runnable emptyWallet = () -> ((PlayerWithBagInventory) player).getWalletInventory().clearContent();
        TestCleanup.after(helper, () -> {
            TavernTokens.CONFIG.maxHeldAmount.set(maxHeldAmount);
            player.getInventory().clearContent();
            emptyWallet.run();
            player.setGameMode(mode);
            player.getAbilities().flying = flying;
            player.onUpdateAbilities();
        });
        BlockPos pos = new BlockPos(4, 2, 4);
        BlockPos target = helper.absolutePos(pos);
        Item gold = ModItems.GOLD_COIN.get();
        player.getInventory().clearContent();
        ClientSteps.lookAt(helper, pos, Direction.NORTH, 1.5);

        for (GameType used : List.of(GameType.SURVIVAL, GameType.CREATIVE)) {
            player.setGameMode(used);
            for (Block block : List.of(ModBlocks.TIP_JAR.get(), ModBlocks.PIGGY_BANK.get())) {
                emptyWallet.run();
                fillJar(helper, player, pos, block);
                helper.assertTrue(player.gameMode.destroyBlock(target), "The block should break");
                helper.assertTrue(Wallet.of(player).count(gold) == 30, "Expected 30 coins but found " + Wallet.of(player).contents());
                helper.assertTrue(droppedCoins(helper, target, gold) == 0, "No coins should be dropped");
            }
        }

        emptyWallet.run();
        TavernTokens.CONFIG.maxHeldAmount.set(1L);
        fillJar(helper, player, pos, ModBlocks.PIGGY_BANK.get());
        player.gameMode.destroyBlock(target);
        helper.assertTrue(Wallet.of(player).count(gold) == 24, "Expected a full wallet but found " + Wallet.of(player).contents());
        helper.assertTrue(droppedCoins(helper, target, gold) == 6, "The coins that don't fit should be dropped");
        helper.succeed();
    }

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.coin_jar_recipes", timeoutTicks = 200)
    public static void jarsCanBeCrafted(GameTestHelper helper) {
        assertCrafts(helper, ModItems.TIP_JAR.get(), "G GGPGGGG", Map.of('G', Items.GLASS_PANE, 'P', Items.PAPER));
        assertCrafts(helper, ModItems.PIGGY_BANK.get(), " D B BBBB", Map.of('D', Currencies.find("minecraft:pink_dye"), 'B', Items.BRICK));
        helper.succeed();
    }

    private static void assertCrafts(GameTestHelper helper, Item expected, String grid, Map<Character, Item> key) {
        ServerPlayer player = helper.getLevel().getServer().getPlayerList().getPlayers().get(0);
        CraftingMenu menu = new CraftingMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), player.blockPosition()));
        for (int slot = 0; slot < grid.length(); slot++) {
            Item ingredient = key.get(grid.charAt(slot));
            if (ingredient != null) menu.getSlot(slot + 1).set(new ItemStack(ingredient));
        }
        ItemStack result = menu.getSlot(0).getItem();
        helper.assertTrue(result.is(expected) && result.getCount() == 1, "Expected " + expected + " but crafted " + result);
    }

    private static void fillJar(GameTestHelper helper, ServerPlayer player, BlockPos pos, Block block) {
        helper.setBlock(pos, block);
        CoinJarBlockEntity jar = (CoinJarBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GOLD_COIN.get(), 30));
        for (int coin = 0; coin < 30; coin++) jar.use(player);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    private static int droppedCoins(GameTestHelper helper, BlockPos pos, Item coin) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2)).stream()
            .map(ItemEntity::getItem).filter(stack -> stack.is(coin)).mapToInt(ItemStack::getCount).sum();
    }

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.coin_press", timeoutTicks = 1200)
    public static void pullingTheArmPressesCoins(GameTestHelper helper) {
        ServerPlayer player = helper.getLevel().getServer().getPlayerList().getPlayers().get(0);
        TestCleanup.after(helper, () -> {
            player.getInventory().clearContent();
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().options.keyUse.setDown(false));
        });
        BlockPos press = new BlockPos(4, 2, 4);
        helper.setBlock(press, ModBlocks.COIN_PRESS.get());

        CoinPressBlockEntity entity = (CoinPressBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(press));

        var sequence = helper.startSequence();
        sequence.thenExecute(() -> player.getInventory().clearContent());
        sequence.thenExecute(() -> ClientSteps.lookAt(helper, press, Direction.NORTH, 1.5));
        ClientSteps.holdItem(sequence, helper, 0, new ItemStack(Items.GOLD_INGOT, 20));
        sequence.thenWaitUntil(ClientSteps.waitForCrosshair(helper, press));
        ClientSteps.screenshot(sequence, "coin-press-block", false);
        ClientSteps.onClient(sequence, ClientSteps::useCrosshair);
        waitForPlate(sequence, entity, 20, 0);
        ClientSteps.onClient(sequence, minecraft -> lookAtArm(minecraft, helper, press, 0));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "coin-press-loaded", false);
        ClientSteps.onClient(sequence, minecraft -> minecraft.options.keyUse.setDown(true));
        sequence.thenIdle(10);
        ClientSteps.onClient(sequence, minecraft -> lookAtArm(minecraft, helper, press, 2));
        sequence.thenIdle(15);
        sequence.thenExecute(() -> assertArm(helper, press, 2));
        sequence.thenExecute(() -> helper.assertTrue(entity.canPress(), "The particle should show where to pull the arm"));
        ClientSteps.screenshot(sequence, "coin-press-half", false);
        ClientSteps.onClient(sequence, minecraft -> lookAtArm(minecraft, helper, press, CoinPressBlock.ARM_DOWN));
        waitForPlate(sequence, entity, 19, 4);
        sequence.thenIdle(15);
        sequence.thenExecute(() -> assertArm(helper, press, CoinPressBlock.ARM_DOWN));
        sequence.thenExecute(() -> helper.assertFalse(entity.canPress(), "The particle should be gone once the coins are pressed"));
        ClientSteps.screenshot(sequence, "coin-press-down", false);
        ClientSteps.onClient(sequence, minecraft -> minecraft.options.keyUse.setDown(false));
        sequence.thenIdle(CoinPressBlockEntity.HOLD_TICKS + 15);
        sequence.thenExecute(() -> assertArm(helper, press, 0));
        ClientSteps.screenshot(sequence, "coin-press-coins", false);
        sequence.thenExecute(() -> ClientSteps.lookAt(helper, press, Direction.NORTH, 1.5));
        sequence.thenIdle(10);
        sequence.thenWaitUntil(ClientSteps.waitForCrosshair(helper, press));
        ClientSteps.onClient(sequence, ClientSteps::useCrosshair);
        waitForPlate(sequence, entity, 19, 0);
        sequence.thenExecute(() -> helper.assertTrue(player.getInventory().countItem(ModItems.GOLD_COIN.get()) == 4, "The coins should be in the inventory"));
        sequence.thenExecute(() -> helper.setBlock(press, helper.getBlockState(press).setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)));
        sequence.thenIdle(10);
        ClientSteps.screenshot(sequence, "coin-press-turned", false);
        sequence.thenSucceed();
    }

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.kiosk", timeoutTicks = 1200)
    public static void kioskIsManagedAndUsed(GameTestHelper helper) {
        ServerPlayer player = helper.getLevel().getServer().getPlayerList().getPlayers().get(0);
        TestCleanup.after(helper, () -> {
            ((PlayerWithBagInventory) player).getWalletInventory().clearContent();
            player.setShiftKeyDown(false);
        });
        BlockPos pos = new BlockPos(4, 2, 4);
        helper.setBlock(pos, ModBlocks.WALLET_KIOSK.get());
        KioskBlockEntity kiosk = (KioskBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        kiosk.setOwner(player);
        Wallet wallet = Wallet.of(player);
        wallet.deposit(ModItems.COPPER_COIN.get(), 5000);

        var sequence = helper.startSequence();
        sequence.thenExecute(() -> ClientSteps.lookAt(helper, pos, Direction.NORTH, 2));
        sequence.thenWaitUntil(ClientSteps.waitForCrosshair(helper, pos));
        ClientSteps.screenshot(sequence, "kiosk-closed", false);
        openKiosk(sequence, player);
        ClientSteps.onClient(sequence, minecraft -> {
            ClientSteps.typeInto(minecraft, box -> true, "12x50");
            click(minecraft, "Set");
        });
        sequence.thenWaitUntil(() -> {
            if (kiosk.price() != 1250) throw failure("The price is still " + kiosk.price());
        });
        closeKiosk(sequence, player);
        sequence.thenIdle(KioskBlockEntity.PRICE_CHANGE_TICKS + 1);
        ClientSteps.screenshot(sequence, "kiosk-price", false);
        ClientSteps.onClient(sequence, ClientSteps::useCrosshair);
        sequence.thenWaitUntil(() -> {
            if (wallet.count(ModItems.COPPER_COIN.get()) != 3750) throw failure("Nothing was paid");
        });
        sequence.thenIdle(5);
        ClientSteps.onClient(sequence, minecraft -> {
            if (minecraft.player.containerMenu != minecraft.player.inventoryMenu) throw new IllegalStateException("Buying opened a screen");
        });
        ClientSteps.screenshot(sequence, "kiosk-paid", true);
        openKiosk(sequence, player);
        ClientSteps.screenshot(sequence, "kiosk-signal-default", true);
        dragSignal(sequence, kiosk, 0.5, 15);
        ClientSteps.screenshot(sequence, "kiosk-signal-ticks", true);
        dragSignal(sequence, kiosk, 1, 200);
        dragSignal(sequence, kiosk, 0, 1);
        dragSignal(sequence, kiosk, 22 / 28.0, 80);
        ClientSteps.screenshot(sequence, "kiosk-manage", true);
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.clickWidget(minecraft, widget -> widget.getWidth() == 22));
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (!minecraft.player.containerMenu.getSlot(KioskMenu.CHOICE_SLOT + 1).hasItem()) throw failure("Still waiting for the list of coins");
        }));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "kiosk-choose", true);
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.clickWidget(minecraft,
            widget -> widget.getWidth() == KioskMenu.SLOT_SIZE && widget.getX() > minecraft.getWindow().getGuiScaledWidth() / 2 - 60));
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (!minecraft.player.containerMenu.getSlot(KioskMenu.COIN_SLOT).getItem().is(ModItems.GOLD_COIN.get())) throw failure("Still waiting for the gold coin");
        }));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "kiosk-chosen", true);
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "Collect"));
        sequence.thenWaitUntil(() -> {
            if (wallet.count(ModItems.COPPER_COIN.get()) != 5000) throw failure("The coins were not collected");
        });
        closeKiosk(sequence, player);
        sequence.thenExecute(() -> {
            helper.setBlock(pos, helper.getBlockState(pos).setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
            kiosk.setPrice(ModItems.GOLD_COIN.get(), 25);
            ClientSteps.lookAt(helper, pos, Direction.EAST, 1);
        });
        sequence.thenIdle(20);
        ClientSteps.screenshot(sequence, "kiosk-turned", false);
        sequence.thenExecute(() -> kiosk.setPrice(ModItems.NETHERITE_COIN.get(), 1_999_999_999L));
        sequence.thenIdle(20);
        ClientSteps.screenshot(sequence, "kiosk-expensive", false);
        sequence.thenSucceed();
    }

    private static void dragSignal(GameTestSequence sequence, KioskBlockEntity kiosk, double position, int ticks) {
        ClientSteps.onClient(sequence, minecraft -> {
            //? if >=26.2 {
            /*Screen screen = minecraft.gui.screen();
            *///?} else {
            Screen screen = minecraft.screen;
            //?}
            AbstractWidget slider = screen.children().stream().filter(SignalSlider.class::isInstance).map(AbstractWidget.class::cast).findFirst().orElseThrow();
            double start = slider.getX() + slider.getWidth() / 3.0;
            double end = slider.getX() + 4 + position * (slider.getWidth() - 8);
            double y = slider.getY() + 5;
            //? if >=26.1 {
            /*int button = LEFT_BUTTON;
            screen.mouseClicked(new MouseButtonEvent(start, y, new MouseButtonInfo(button, 0)), false);
            MouseButtonEvent event = new MouseButtonEvent(end, y, new MouseButtonInfo(button, 0));
            screen.mouseDragged(event, end - start, 0);
            screen.mouseReleased(event);
            screen.mouseDragged(new MouseButtonEvent(start, y, new MouseButtonInfo(button, 0)), start - end, 0);
            *///?} else {
            screen.mouseClicked(start, y, 0);
            screen.mouseDragged(end, y, 0, end - start, 0);
            screen.mouseReleased(end, y, 0);
            screen.mouseDragged(start, y, 0, start - end, 0);
            //?}
        });
        sequence.thenIdle(5);
        sequence.thenExecute(() -> {
            if (kiosk.signalTicks() != ticks) throw failure("Expected a signal of " + ticks + " ticks but found " + kiosk.signalTicks());
        });
    }

    private static void openKiosk(GameTestSequence sequence, ServerPlayer player) {
        sequence.thenExecute(() -> player.setShiftKeyDown(true));
        ClientSteps.onClient(sequence, ClientSteps::useCrosshair);
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (!(minecraft.player.containerMenu instanceof KioskMenu)) throw failure("Still waiting for the kiosk");
        }));
        sequence.thenIdle(5);
    }

    private static void closeKiosk(GameTestSequence sequence, ServerPlayer player) {
        ClientSteps.onClient(sequence, minecraft -> minecraft.player.closeContainer());
        sequence.thenExecute(() -> player.setShiftKeyDown(false));
    }

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.money_bag", timeoutTicks = 1200)
    public static void moneyBagIsFilled(GameTestHelper helper) {
        ServerPlayer player = helper.getLevel().getServer().getPlayerList().getPlayers().get(0);
        TestCleanup.after(helper, () -> {
            ((PlayerWithBagInventory) player).getWalletInventory().clearContent();
            player.getInventory().clearContent();
        });
        Wallet wallet = Wallet.of(player);
        wallet.deposit(ModItems.GOLD_COIN.get(), 640);
        wallet.deposit(ModItems.IRON_COIN.get(), 90_000);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MONEY_BAG.get()));

        var sequence = helper.startSequence();
        sequence.thenIdle(5);
        ClientSteps.onClient(sequence, minecraft -> minecraft.gameMode.useItem(minecraft.player, InteractionHand.MAIN_HAND));
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (!(minecraft.player.containerMenu instanceof BagMenu menu) || menu.available() != 640) throw failure("Still waiting for the bag");
        }));
        sequence.thenIdle(5);
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.typeInto(minecraft, box -> true, "200"));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "money-bag", true);
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "Put in Bag"));
        sequence.thenWaitUntil(() -> {
            if (wallet.count(ModItems.GOLD_COIN.get()) != 440) throw failure("The bag was not filled");
        });
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.clickWidget(minecraft, widget -> widget.isActive() && widget.getWidth() == 22));
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (!((BagMenu) minecraft.player.containerMenu).isChoosing()) throw failure("Still waiting for the list of coins");
        }));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "money-bag-choose", true);
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.clickWidget(minecraft,
            widget -> widget.isActive() && widget.getWidth() == BagMenu.SLOT_SIZE && widget.getX() > minecraft.getWindow().getGuiScaledWidth() / 2 - 60));
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (((BagMenu) minecraft.player.containerMenu).available() != 90_000) throw failure("Still waiting for the iron coins");
        }));
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.typeInto(minecraft, box -> true, "80000"));
        sequence.thenIdle(5);
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "Put in Bag"));
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (((BagMenu) minecraft.player.containerMenu).amount(1) != 80_000) throw failure("The bag does not list the iron coins");
        }));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "money-bag-contents", true);
        ClientSteps.onClient(sequence, minecraft -> minecraft.player.closeContainer());
        sequence.thenIdle(5);
        ClientSteps.onClient(sequence, minecraft -> minecraft.gameMode.useItem(minecraft.player, InteractionHand.MAIN_HAND));
        sequence.thenWaitUntil(() -> {
            if (wallet.count(ModItems.GOLD_COIN.get()) != 640) throw failure("The bag was not emptied");
        });
        sequence.thenExecute(() -> {
            ItemStack bag = player.getItemInHand(InteractionHand.MAIN_HAND);
            helper.assertTrue(bag.is(ModItems.MONEY_BAG.get()) && !BagItem.hasContents(bag), "The empty bag should stay");
        });
        sequence.thenSucceed();
    }

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.config", timeoutTicks = 1200)
    public static void configScreenSavesChanges(GameTestHelper helper) {
        TavernTokensConfig config = TavernTokens.CONFIG;
        TestCleanup.after(helper, () -> {
            config.allowRollover.set(config.allowRollover.getDefault()).save();
            config.maxHeldAmount.set(config.maxHeldAmount.getDefault()).save();
            config.conversionReduction.set(config.conversionReduction.getDefault()).save();
        });
        boolean rollover = config.allowRollover.get();
        setOpenToLan(true);
        TestCleanup.after(helper, () -> setOpenToLan(false));

        var sequence = helper.startSequence();
        ClientSteps.onClient(sequence, minecraft -> minecraft.setScreen(new ConfigScreen(null)));
        ClientSteps.screenshot(sequence, "config", true);
        ClientSteps.onClient(sequence, minecraft -> {
            ClientSteps.clickWidget(minecraft, widget -> widget instanceof Button);
            ClientSteps.typeInto(minecraft, box -> box.getValue().equals("16777216"), "lots");
            helper.assertFalse(doneButton(minecraft).active, "A word is no amount");
        });
        ClientSteps.screenshot(sequence, "config-invalid", true);
        ClientSteps.onClient(sequence, minecraft -> {
            ClientSteps.typeInto(minecraft, box -> box.getValue().equals("lots"), "500");
            ClientSteps.typeInto(minecraft, box -> box.getValue().equals("0.0"), "12.5");
            ClientSteps.clickWidget(minecraft, widget -> widget == doneButton(minecraft));
            helper.assertTrue(config.allowRollover.get() != rollover, "The toggle was not saved");
            helper.assertTrue(config.maxHeldAmount.get() == 500, "The amount was not saved");
            helper.assertTrue(config.conversionReduction.get() == 12.5f, "The reduction was not saved");
        });
        sequence.thenSucceed();
    }

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.exchange", timeoutTicks = 1200)
    public static void coinsAreExchangedInTheWallet(GameTestHelper helper) {
        ServerPlayer player = helper.getLevel().getServer().getPlayerList().getPlayers().get(0);
        TavernTokensConfig config = TavernTokens.CONFIG;
        TestCleanup.after(helper, () -> {
            ((PlayerWithBagInventory) player).getWalletInventory().clearContent();
            config.coinConversions.set("").save();
            config.conversionReduction.set(0f).save();
            setOpenToLan(false);
        });
        setOpenToLan(true);
        Wallet wallet = Wallet.of(player);
        wallet.deposit(ModItems.COPPER_COIN.get(), 1000);

        var sequence = helper.startSequence();
        ClientSteps.onClient(sequence, minecraft -> PacketHandler.requestWallet());
        waitForWallet(sequence);
        sequence.thenIdle(5);
        ClientSteps.onClient(sequence, minecraft -> {
            helper.assertFalse(((WalletContainerMenu) minecraft.player.containerMenu).canExchange(), "There is nothing to exchange yet");
            minecraft.player.closeContainer();
            minecraft.setScreen(new ConfigScreen(null));
            click(minecraft, "Edit (0)");
        });
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "Add"));
        ClientSteps.onClient(sequence, minecraft -> {
            helper.assertFalse(doneButton(minecraft).active, "An empty conversion cannot be saved");
            typeCoin(minecraft, "copper_coin");
            typeCoin(minecraft, "iron_coin");
            ClientSteps.typeInto(minecraft, box -> box.getMessage().getString().equals("Count"), "9");
            click(minecraft, "Add");
        });
        ClientSteps.screenshot(sequence, "conversions-invalid", true);
        ClientSteps.onClient(sequence, minecraft -> {
            typeCoin(minecraft, "iron_coin");
            typeCoin(minecraft, "gold_coin");
        });
        ClientSteps.screenshot(sequence, "conversions", true);
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.clickWidget(minecraft, widget -> widget == doneButton(minecraft)));
        ClientSteps.screenshot(sequence, "config-conversions", true);
        ClientSteps.onClient(sequence, minecraft -> {
            ClientSteps.clickWidget(minecraft, widget -> widget == doneButton(minecraft));
            String saved = config.coinConversions.get();
            helper.assertTrue(saved.equals("9 copper_coin <-> 1 iron_coin, 1 iron_coin <-> 1 gold_coin"), "The conversions were saved as " + saved);
            PacketHandler.requestWallet();
        });
        waitForWallet(sequence);
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (!((WalletContainerMenu) minecraft.player.containerMenu).canExchange()) throw failure("Still waiting for the exchange button");
        }));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "wallet-exchange", true);
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.clickWidget(minecraft,
            widget -> widget instanceof WalletButton && widget.getX() > minecraft.getWindow().getGuiScaledWidth() / 2 - 60));
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (!(minecraft.player.containerMenu instanceof ExchangeMenu menu) || menu.available() != 1000) throw failure("Still waiting for the exchange");
        }));
        sequence.thenIdle(5);
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.typeInto(minecraft, box -> true, "100"));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "exchange", true);
        ClientSteps.onClient(sequence, minecraft -> clickConfirm(minecraft));
        sequence.thenWaitUntil(() -> {
            if (wallet.count(ModItems.COPPER_COIN.get()) != 901 || wallet.count(ModItems.IRON_COIN.get()) != 11) throw failure("The coins were not exchanged");
        });
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "Exchange Back"));
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (((ExchangeMenu) minecraft.player.containerMenu).available() != 11) throw failure("Still waiting for the other exchange");
        }));
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.typeInto(minecraft, box -> true, "2"));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "exchange-back", true);
        ClientSteps.onClient(sequence, minecraft -> clickConfirm(minecraft));
        sequence.thenWaitUntil(() -> {
            if (wallet.count(ModItems.COPPER_COIN.get()) != 919 || wallet.count(ModItems.IRON_COIN.get()) != 9) throw failure("The coins were not exchanged back");
        });
        sequence.thenExecute(() -> config.coinConversions.set(
            "9 copper_coin <-> 1 iron_coin, 9 iron_coin -> 1 gold_coin, 2500 copper_coin <-> 640 gold_coin, 9 gold_coin -> 1 netherite_coin, 64 copper_coin <-> 7 iron_coin, "
                + "5 copper_coin -> 1 iron_coin, 6 copper_coin -> 1 iron_coin, 7 copper_coin -> 1 iron_coin"));
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "Exchange"));
        sequence.thenIdle(10);
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "v"));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "exchange-scrolled", true);
        ClientSteps.onClient(sequence, minecraft -> {
            helper.assertTrue(((ExchangeMenu) minecraft.player.containerMenu).canScrollUp(), "The button did not scroll the list");
            scrollUp(minecraft);
        });
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (((ExchangeMenu) minecraft.player.containerMenu).canScrollUp()) throw failure("The mouse wheel did not scroll the list");
        }));
        sequence.thenExecute(() -> config.conversionReduction.set(12.5f));
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "Exchange Back"));
        sequence.thenIdle(30);
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (((ExchangeMenu) minecraft.player.containerMenu).reduction() != 1250) throw failure("Still waiting for the reduction");
        }));
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.typeInto(minecraft, box -> true, "2"));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "exchange-reduced", true);
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "7 -> 64"));
        sequence.thenIdle(10);
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "1 -> 9"));
        sequence.thenIdle(10);
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.typeInto(minecraft, box -> true, "2"));
        sequence.thenIdle(5);
        ClientSteps.onClient(sequence, minecraft -> clickConfirm(minecraft));
        sequence.thenWaitUntil(() -> {
            if (wallet.count(ModItems.COPPER_COIN.get()) != 934 || wallet.count(ModItems.IRON_COIN.get()) != 7) throw failure("The reduction was not applied");
        });
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.clickWidget(minecraft, WalletButton.class::isInstance));
        waitForWallet(sequence);
        ClientSteps.onClient(sequence, minecraft -> minecraft.player.closeContainer());
        sequence.thenSucceed();
    }

    private static void clickConfirm(Minecraft minecraft) {
        ClientSteps.clickWidget(minecraft, widget -> widget.isActive() && widget.getWidth() == 160 && widget.getMessage().getString().equals("Exchange"));
    }

    private static void scrollUp(Minecraft minecraft) {
        double x = minecraft.getWindow().getGuiScaledWidth() / 2.0 - 100;
        double y = minecraft.getWindow().getGuiScaledHeight() / 2.0;
        //? if >=26.2 {
        /*minecraft.gui.screen().mouseScrolled(x, y, 0, 1);
        *///?} elif >=1.21 {
        /*minecraft.screen.mouseScrolled(x, y, 0, 1);
        *///?} else {
        minecraft.screen.mouseScrolled(x, y, 1);
        //?}
    }

    private static void typeCoin(Minecraft minecraft, String coin) {
        ClientSteps.typeInto(minecraft, box -> box.getMessage().getString().equals("Coin") && box.getValue().isEmpty(), coin);
    }

    private static void setOpenToLan(boolean open) {
        IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
        try {
            //? if >=26.2 {
            /*Field scope = IntegratedServer.class.getDeclaredField("multiplayerScope");
            scope.setAccessible(true);
            scope.set(server, open ? MinecraftServer.MultiplayerScope.LAN : MinecraftServer.MultiplayerScope.OFF);
            *///?} else {
            Field port = IntegratedServer.class.getDeclaredField("publishedPort");
            port.setAccessible(true);
            port.set(server, open ? 0 : -1);
            //?}
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot keep the world running", e);
        }
    }

    private static AbstractWidget doneButton(Minecraft minecraft) {
        //? if >=26.2 {
        /*Screen screen = minecraft.gui.screen();
        *///?} else {
        Screen screen = minecraft.screen;
        //?}
        return screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
            .filter(widget -> widget.getMessage().getString().equals(CommonComponents.GUI_DONE.getString())).findFirst().orElseThrow();
    }

    private static void click(Minecraft minecraft, String label) {
        ClientSteps.clickWidget(minecraft, widget -> widget.isActive() && widget.getMessage().getString().equals(label));
    }

    private static void lookAtArm(Minecraft minecraft, GameTestHelper helper, BlockPos press, int arm) {
        Direction facing = helper.getBlockState(press).getValue(HorizontalDirectionalBlock.FACING);
        Vec3 look = CoinPressBlock.handle(helper.absolutePos(press), facing, arm).subtract(minecraft.player.getEyePosition());
        minecraft.player.setYRot((float) Math.toDegrees(Math.atan2(-look.x, look.z)));
        minecraft.player.setXRot((float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance())));
    }

    private static void assertArm(GameTestHelper helper, BlockPos press, int expected) {
        int arm = helper.getBlockState(press).getValue(CoinPressBlock.ARM);
        helper.assertTrue(arm == expected, "The arm should be at " + expected + " and not at " + arm);
    }

    private static void waitForPlate(GameTestSequence sequence, CoinPressBlockEntity press, int ingots, int coins) {
        sequence.thenWaitUntil(() -> {
            int input = press.ingots().getCount();
            int output = press.coins().getCount();
            if (input != ingots || output != coins) throw failure("Expected " + ingots + " ingots and " + coins + " coins but found " + input + " and " + output);
        });
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (!(minecraft.level.getBlockEntity(press.getBlockPos()) instanceof CoinPressBlockEntity shown) || shown.ingots().getCount() != ingots || shown.coins().getCount() != coins)
                throw failure("The client does not show the plate yet");
        }));
    }

    private static void flyIn(ServerPlayer player, GameType gameMode) {
        player.setGameMode(gameMode);
        player.getAbilities().mayfly = true;
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
    }

    private static void waitForWallet(GameTestSequence sequence) {
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (!(minecraft.player.containerMenu instanceof WalletContainerMenu)) throw failure("Still waiting for the wallet");
        }));
    }

    private static void waitForGold(GameTestSequence sequence, long expected) {
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            long shown = ((PlayerWithBagInventory) minecraft.player).getWalletInventory().stacks.stream()
                .filter(stack -> stack.is(ModItems.GOLD_COIN.get())).mapToLong(WalletItemStack::getLongCount).sum();
            if (shown != expected) throw failure("Expected " + expected + " gold coins on the client but found " + shown);
        }));
    }

    private static GameTestAssertException failure(String message) {
        //? if >=26.1 {
        /*return new GameTestAssertException(Component.literal(message), 0);
        *///?} else {
        return new GameTestAssertException(message);
        //?}
    }
}
