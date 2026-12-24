package dev.leialoha.mods.taverntokens.gametest;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.networking.PacketHandler;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.registry.ModMenus;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;

import dev.silentsean.mod.testkit.ClientGameTests;
import dev.silentsean.mod.testkit.ClientSteps;
import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.TestCleanup;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.server.level.ServerPlayer;

@ClientGameTests(TavernTokens.MOD_ID)
public final class WalletClientGameTests {

    private WalletClientGameTests() {}

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.wallet", timeoutTicks = 1200)
    public static void walletScreenOpens(GameTestHelper helper) {
        var sequence = helper.startSequence();
        ClientSteps.onClient(sequence, minecraft -> PacketHandler.requestWallet());
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> ClientSteps.openMenu(minecraft, ModMenus.WALLET_SCREEN_HANDLER.get())));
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
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> ClientSteps.openMenu(minecraft, ModMenus.WALLET_SCREEN_HANDLER.get())));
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

    private static void waitForGold(GameTestSequence sequence, long expected) {
        sequence.thenWaitUntil(() -> ClientSteps.checkOnClient(minecraft -> {
            long shown = ((PlayerWithBagInventory) minecraft.player).getWalletInventory().stacks.stream()
                .filter(stack -> stack.is(ModItems.GOLD_COIN.get())).mapToLong(WalletItemStack::getLongCount).sum();
            if (shown != expected) throw new GameTestAssertException("Expected " + expected + " gold coins on the client but found " + shown);
        }));
    }
}
