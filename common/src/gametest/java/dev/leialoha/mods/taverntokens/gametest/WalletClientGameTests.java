package dev.leialoha.mods.taverntokens.gametest;

import java.lang.reflect.Field;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.config.TavernTokensConfig;
import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.item.BagItem;
import dev.leialoha.mods.taverntokens.item.BagMenu;
import dev.leialoha.mods.taverntokens.kiosk.KioskBlockEntity;
import dev.leialoha.mods.taverntokens.kiosk.KioskMenu;
import dev.leialoha.mods.taverntokens.networking.PacketHandler;
import dev.leialoha.mods.taverntokens.press.CoinPressBlock;
import dev.leialoha.mods.taverntokens.press.CoinPressMenu;
import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.screens.CoinPressScreen;
import dev.leialoha.mods.taverntokens.screens.ConfigScreen;
import dev.leialoha.mods.taverntokens.screens.WalletButton;
import dev.leialoha.mods.taverntokens.wallet.WalletContainerMenu;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;

//? if >=26.1
//import com.mojang.blaze3d.platform.InputConstants;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

@ClientGameTests(TavernTokens.MOD_ID)
public final class WalletClientGameTests {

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

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.coin_press", timeoutTicks = 1200)
    public static void pullingTheArmPressesCoins(GameTestHelper helper) {
        ServerPlayer player = helper.getLevel().getServer().getPlayerList().getPlayers().get(0);
        TestCleanup.after(helper, () -> player.getInventory().clearContent());
        BlockPos press = new BlockPos(4, 2, 4);
        helper.setBlock(press, ModBlocks.COIN_PRESS.get());

        var sequence = helper.startSequence();
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.lookAt(helper, press, Direction.NORTH, 2));
        sequence.thenIdle(20);
        ClientSteps.screenshot(sequence, "coin-press-block", false);
        sequence.thenExecute(() -> {
            player.openMenu(helper.getBlockState(press).getMenuProvider(helper.getLevel(), helper.absolutePos(press)));
            player.containerMenu.getSlot(CoinPressMenu.INPUT_SLOT).set(new ItemStack(Items.GOLD_INGOT, 2));
        });
        waitForPress(sequence, 2, 0);
        ClientSteps.screenshot(sequence, "coin-press", true);
        ClientSteps.onClient(sequence, minecraft -> dragArm(minecraft, 20, false));
        sequence.thenIdle(10);
        ClientSteps.screenshot(sequence, "coin-press-half", true);
        sequence.thenExecute(() -> {
            int arm = helper.getBlockState(press).getValue(CoinPressBlock.ARM);
            helper.assertTrue(arm > 0 && arm < CoinPressBlock.ARM_DOWN, "The arm of the block did not follow: " + arm);
        });
        ClientSteps.onClient(sequence, minecraft -> dragArm(minecraft, 60, false));
        waitForPress(sequence, 1, 4);
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "coin-press-down", true);
        ClientSteps.onClient(sequence, minecraft -> dragArm(minecraft, 60, true));
        sequence.thenIdle(20);
        ClientSteps.onClient(sequence, minecraft -> dragArm(minecraft, 60, true));
        waitForPress(sequence, 0, 8);
        sequence.thenIdle(20);
        ClientSteps.onClient(sequence, minecraft -> dragArm(minecraft, 60, false));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "coin-press-stuck", true);
        sequence.thenExecute(() -> helper.assertTrue(helper.getBlockState(press).getValue(CoinPressBlock.ARM) == 0, "An empty press should be stuck"));
        sequence.thenExecute(() -> player.containerMenu.getSlot(CoinPressMenu.INPUT_SLOT).set(new ItemStack(Items.IRON_INGOT, 2)));
        ClientSteps.onClient(sequence, minecraft -> minecraft.player.closeContainer());
        sequence.thenIdle(5);
        sequence.thenExecute(() -> helper.assertTrue(player.getInventory().countItem(ModItems.GOLD_COIN.get()) == 8, "The coins should be in the inventory"));
        sequence.thenExecute(() -> helper.assertTrue(player.getInventory().countItem(Items.IRON_INGOT) == 2, "The ingots should be in the inventory"));
        sequence.thenSucceed();
    }

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.kiosk", timeoutTicks = 1200)
    public static void kioskIsManagedAndUsed(GameTestHelper helper) {
        ServerPlayer player = helper.getLevel().getServer().getPlayerList().getPlayers().get(0);
        TestCleanup.after(helper, () -> ((PlayerWithBagInventory) player).getWalletInventory().clearContent());
        BlockPos pos = new BlockPos(4, 2, 4);
        helper.setBlock(pos, ModBlocks.WALLET_KIOSK.get());
        KioskBlockEntity kiosk = (KioskBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        kiosk.setOwner(player);
        Wallet wallet = Wallet.of(player);
        wallet.deposit(ModItems.COPPER_COIN.get(), 5000);

        var sequence = helper.startSequence();
        ClientSteps.onClient(sequence, minecraft -> ClientSteps.lookAt(helper, pos, Direction.NORTH, 2));
        sequence.thenIdle(20);
        ClientSteps.screenshot(sequence, "kiosk-block", false);
        sequence.thenExecute(() -> player.openMenu(helper.getBlockState(pos).getMenuProvider(helper.getLevel(), helper.absolutePos(pos))));
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (!(minecraft.player.containerMenu instanceof KioskMenu menu) || !menu.isManaging()) throw failure("Still waiting for the kiosk");
        }));
        sequence.thenIdle(5);
        ClientSteps.onClient(sequence, minecraft -> {
            ClientSteps.typeInto(minecraft, box -> true, "12x50");
            click(minecraft, "Set");
        });
        sequence.thenWaitUntil(() -> {
            if (kiosk.price() != 1250) throw failure("The price is still " + kiosk.price());
        });
        sequence.thenIdle(KioskBlockEntity.PRICE_CHANGE_TICKS + 1);
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "Show as Customer"));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "kiosk-shop", true);
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "Buy"));
        sequence.thenWaitUntil(() -> {
            if (wallet.count(ModItems.COPPER_COIN.get()) != 3750) throw failure("Nothing was paid");
        });
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "Manage Kiosk"));
        sequence.thenIdle(5);
        ClientSteps.screenshot(sequence, "kiosk-manage", true);
        ClientSteps.onClient(sequence, minecraft -> click(minecraft, "Collect"));
        sequence.thenWaitUntil(() -> {
            if (wallet.count(ModItems.COPPER_COIN.get()) != 5000) throw failure("The coins were not collected");
        });
        ClientSteps.onClient(sequence, minecraft -> minecraft.player.closeContainer());
        sequence.thenSucceed();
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
            ClientSteps.clickWidget(minecraft, widget -> widget == doneButton(minecraft));
            helper.assertTrue(config.allowRollover.get() != rollover, "The toggle was not saved");
            helper.assertTrue(config.maxHeldAmount.get() == 500, "The amount was not saved");
        });
        sequence.thenSucceed();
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

    private static void dragArm(Minecraft minecraft, double distance, boolean release) {
        //? if >=26.2 {
        /*CoinPressScreen screen = (CoinPressScreen) minecraft.gui.screen();
        *///?} else {
        CoinPressScreen screen = (CoinPressScreen) minecraft.screen;
        //?}
        double x = screen.armX();
        double y = screen.armY();
        //? if >=26.1 {
        /*MouseButtonInfo button = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0);
        screen.mouseClicked(new MouseButtonEvent(x, y, button), false);
        screen.mouseDragged(new MouseButtonEvent(x, y + distance, button), 0, distance);
        if (release) screen.mouseReleased(new MouseButtonEvent(x, y + distance, button));
        *///?} else {
        screen.mouseClicked(x, y, 0);
        screen.mouseDragged(x, y + distance, 0, 0, distance);
        if (release) screen.mouseReleased(x, y + distance, 0);
        //?}
    }

    private static void waitForPress(GameTestSequence sequence, int ingots, int coins) {
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            if (!(minecraft.player.containerMenu instanceof CoinPressMenu menu)) throw failure("Still waiting for the press");
            int input = menu.getSlot(CoinPressMenu.INPUT_SLOT).getItem().getCount();
            int output = menu.getSlot(CoinPressMenu.OUTPUT_SLOT).getItem().getCount();
            if (input != ingots || output != coins) throw failure("Expected " + ingots + " ingots and " + coins + " coins but found " + input + " and " + output);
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
