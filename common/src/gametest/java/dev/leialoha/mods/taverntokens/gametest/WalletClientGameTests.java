package dev.leialoha.mods.taverntokens.gametest;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.networking.PacketHandler;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.screens.WalletButton;
import dev.leialoha.mods.taverntokens.wallet.WalletContainerMenu;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;

import dev.silentsean.mod.testkit.ClientGameTests;
import dev.silentsean.mod.testkit.ClientSteps;
import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.TestCleanup;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
//? if >=26.1
//import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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
