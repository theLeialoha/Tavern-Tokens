package dev.leialoha.mods.taverntokens.gametest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.kiosk.KioskBlock;
import dev.leialoha.mods.taverntokens.kiosk.KioskBlockEntity;
import dev.leialoha.mods.taverntokens.kiosk.KioskMenu;
import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.utils.PlatformHook;
import dev.leialoha.mods.taverntokens.wallet.CoinMenu;

import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.GameTests;
import dev.silentsean.mod.testkit.TestPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

@GameTests(TavernTokens.MOD_ID)
public final class KioskGameTests {

    private static final String TEMPLATE = "testkit/floor_3x3x3";
    private static final BlockPos KIOSK = new BlockPos(1, 3, 1);
    private static final int COMPUTER_ID = 4242;

    private KioskGameTests() {}

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200)
    public static void everyPurchasePulsesTheBottom(GameTestHelper helper) {
        TestPlayer owner = new TestPlayer(helper);
        TestPlayer buyer = new TestPlayer(helper);
        KioskBlockEntity kiosk = place(helper, owner);
        helper.setBlock(KIOSK.below(), Blocks.REDSTONE_LAMP);
        helper.setBlock(KIOSK.east(), Blocks.REDSTONE_LAMP);
        helper.setBlock(KIOSK.above(), Blocks.REDSTONE_LAMP);
        kiosk.setPrice(ModItems.GOLD_COIN.get(), 25);
        Wallet wallet = Wallet.of(buyer);
        wallet.deposit(ModItems.GOLD_COIN.get(), 60);

        helper.startSequence()
            .thenIdle(KioskBlockEntity.PRICE_CHANGE_TICKS + 1)
            .thenExecute(() -> {
                for (int repeat = 0; repeat < 3; repeat++) click(helper, buyer);
                assertAmount(helper, wallet.count(ModItems.GOLD_COIN.get()), 35);
                assertAmount(helper, kiosk.coins().get(ModItems.GOLD_COIN.get()), 25);
                helper.assertTrue(buyer.containerMenu == buyer.inventoryMenu, "Buying should not open a screen");
            })
            .thenWaitUntil(() -> assertPowered(helper, true))
            .thenExecute(() -> {
                assertLit(helper, KIOSK.below(), true);
                assertLit(helper, KIOSK.east(), false);
                assertLit(helper, KIOSK.above(), false);
            })
            .thenWaitUntil(() -> assertPowered(helper, false))
            .thenExecute(() -> {
                click(helper, buyer);
                assertAmount(helper, wallet.count(ModItems.GOLD_COIN.get()), 10);
            })
            .thenWaitUntil(() -> assertPowered(helper, true))
            .thenWaitUntil(() -> assertPowered(helper, false))
            .thenExecute(() -> {
                click(helper, buyer);
                assertAmount(helper, wallet.count(ModItems.GOLD_COIN.get()), 10);
            })
            .thenIdle(20)
            .thenExecute(() -> {
                assertPowered(helper, false);
                assertLit(helper, KIOSK.below(), false);
            })
            .thenSucceed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void newPricesCannotSurpriseBuyers(GameTestHelper helper) {
        TestPlayer owner = new TestPlayer(helper);
        TestPlayer buyer = new TestPlayer(helper);
        KioskBlockEntity kiosk = place(helper, owner);
        Wallet.of(buyer).deposit(ModItems.IRON_COIN.get(), 100);
        click(helper, buyer);
        kiosk.setPrice(ModItems.IRON_COIN.get(), 100);
        TestPlayer other = new TestPlayer(helper);
        Wallet.of(other).deposit(ModItems.IRON_COIN.get(), 100);
        click(helper, other);
        assertAmount(helper, Wallet.of(other).count(ModItems.IRON_COIN.get()), 100);
        assertAmount(helper, Wallet.of(buyer).count(ModItems.IRON_COIN.get()), 100);
        helper.assertTrue(kiosk.coins().isEmpty(), "Nothing was sold");
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200)
    public static void onlyTheOwnerManagesTheKiosk(GameTestHelper helper) {
        TestPlayer owner = new TestPlayer(helper);
        TestPlayer buyer = new TestPlayer(helper);
        KioskBlockEntity kiosk = place(helper, owner);
        KioskMenu ownerMenu = new KioskMenu(1, owner.getInventory(), kiosk);
        KioskMenu buyerMenu = new KioskMenu(1, buyer.getInventory(), kiosk);
        click(helper, owner);
        helper.assertTrue(owner.containerMenu == owner.inventoryMenu, "The owner should have to sneak");
        owner.setShiftKeyDown(true);
        buyer.setShiftKeyDown(true);
        click(helper, owner);
        click(helper, buyer);
        helper.assertTrue(owner.containerMenu instanceof KioskMenu, "The owner cannot open the settings");
        helper.assertTrue(buyer.containerMenu == buyer.inventoryMenu, "Only the owner should open the settings");

        Item first = ownerMenu.getSlot(KioskMenu.COIN_SLOT).getItem().getItem();
        type(ownerMenu, owner, "1250", CoinMenu.NEXT_COIN);
        type(ownerMenu, owner, "1250", KioskMenu.SET_PRICE);
        helper.assertTrue(kiosk.price() == 1250 && kiosk.priceCoin() != first, "The price was not set: " + kiosk.price() + " of " + kiosk.priceCoin());
        type(buyerMenu, buyer, "1", KioskMenu.SET_PRICE);
        buyerMenu.clickMenuButton(buyer, KioskMenu.TOGGLE_COMPUTERS);
        helper.assertTrue(kiosk.price() == 1250 && !kiosk.areComputersAllowed(), "A buyer changed the kiosk");
        ownerMenu.clickMenuButton(owner, KioskMenu.TOGGLE_COMPUTERS);
        helper.assertTrue(kiosk.areComputersAllowed(), "The owner could not allow computers");

        BlockPos pos = helper.absolutePos(KIOSK);
        helper.assertTrue(helper.getBlockState(KIOSK).getDestroyProgress(buyer, helper.getLevel(), pos) == 0, "A buyer can break the kiosk");
        helper.assertTrue(helper.getBlockState(KIOSK).getDestroyProgress(owner, helper.getLevel(), pos) > 0, "The owner cannot break the kiosk");

        Item coin = kiosk.priceCoin();
        Wallet.of(buyer).deposit(coin, 1250);
        helper.startSequence()
            .thenIdle(KioskBlockEntity.PRICE_CHANGE_TICKS + 1)
            .thenExecute(() -> {
                click(helper, buyer);
                buyerMenu.clickMenuButton(buyer, KioskMenu.COLLECT);
                assertAmount(helper, Wallet.of(buyer).count(coin), 0);
                ownerMenu.broadcastChanges();
                assertAmount(helper, ownerMenu.stored(0), 1250);
                for (ClickType click : ClickType.values()) {
                    if (click == ClickType.CLONE) continue;
                    for (int slot = 0; slot < ownerMenu.slots.size(); slot++) ownerMenu.clicked(slot, 0, click, owner);
                    helper.assertTrue(owner.getInventory().countItem(coin) == 0 && ownerMenu.getCarried().isEmpty(), "The shown coins can be taken with " + click);
                }
                ownerMenu.clickMenuButton(owner, KioskMenu.COLLECT);
                assertAmount(helper, Wallet.of(owner).count(coin), 1250);
                helper.assertTrue(kiosk.coins().isEmpty(), "The kiosk should be empty");
            })
            .thenSucceed();
    }

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200)
    public static void brokenKiosksDropTheirCoins(GameTestHelper helper) {
        TestPlayer owner = new TestPlayer(helper);
        KioskBlockEntity kiosk = place(helper, owner);
        kiosk.setPrice(ModItems.COPPER_COIN.get(), 5000);
        Wallet.of(owner).deposit(ModItems.COPPER_COIN.get(), 5000);
        helper.startSequence()
            .thenIdle(KioskBlockEntity.PRICE_CHANGE_TICKS + 1)
            .thenExecute(() -> {
                helper.assertTrue(kiosk.sell(owner), "The purchase failed");
                helper.setBlock(KIOSK, Blocks.AIR);
                List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(KIOSK)).inflate(1.5));
                helper.assertTrue(drops.size() == 1, "Expected one bag but found " + drops);
                ItemStack bag = drops.get(0).getItem();
                owner.setItemInHand(InteractionHand.MAIN_HAND, bag.copy());
                drops.get(0).discard();
                use(owner);
                assertAmount(helper, Wallet.of(owner).count(ModItems.COPPER_COIN.get()), 5000);
                helper.assertTrue(owner.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(), "The dropped bag should disappear");
            })
            .thenSucceed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void kiosksSurviveSaving(GameTestHelper helper) {
        TestPlayer owner = new TestPlayer(helper);
        KioskBlockEntity kiosk = place(helper, owner);
        kiosk.setPrice(ModItems.NETHERITE_COIN.get(), 7_000_000_000L);
        kiosk.setComputersAllowed(true);
        BlockPos pos = helper.absolutePos(KIOSK);
        var registries = helper.getLevel().registryAccess();
        //? if >=1.21 {
        /*KioskBlockEntity loaded = (KioskBlockEntity) KioskBlockEntity.loadStatic(pos, kiosk.getBlockState(), kiosk.saveWithFullMetadata(registries), registries);
        *///?} else {
        KioskBlockEntity loaded = (KioskBlockEntity) KioskBlockEntity.loadStatic(pos, kiosk.getBlockState(), kiosk.saveWithFullMetadata());
        //?}
        helper.assertTrue(loaded.price() == 7_000_000_000L && loaded.priceCoin() == ModItems.NETHERITE_COIN.get(), "The price was lost");
        helper.assertTrue(loaded.isOwner(owner) && loaded.areComputersAllowed(), "The owner or the setting was lost");
        helper.succeed();
    }


    @GameTestCase(template = TEMPLATE, timeoutTicks = 1200)
    public static void computersControlTheKiosk(GameTestHelper helper) throws IOException {
        if (!PlatformHook.get().isModLoaded("computercraft")) {
            helper.succeed();
            return;
        }
        TestPlayer owner = new TestPlayer(helper);
        KioskBlockEntity kiosk = place(helper, owner);
        kiosk.setPrice(ModItems.IRON_COIN.get(), 3);
        Wallet.of(owner).deposit(ModItems.IRON_COIN.get(), 3);

        MinecraftServer server = helper.getLevel().getServer();
        Path program = server.getWorldPath(LevelResource.ROOT).resolve("computercraft/computer/" + COMPUTER_ID + "/startup.lua");
        Path ready = program.resolveSibling("ready");
        Files.createDirectories(program.getParent());
        Files.deleteIfExists(ready);
        Files.writeString(program, """
            local kiosk = peripheral.find("wallet_kiosk")
            local price = kiosk.getPrice()
            assert(price.name == "taverntokens:iron_coin" and price.count == 3)
            assert(not kiosk.isControlAllowed() and not pcall(kiosk.pulse))
            assert(not pcall(kiosk.setPrice, "taverntokens:iron_coin", 1))
            fs.open("ready", "w").close()
            while not kiosk.isControlAllowed() do sleep(0.05) end
            assert(not pcall(kiosk.setPrice, "minecraft:stick", 1))
            kiosk.setPrice("taverntokens:gold_coin", 77)
            local _, side, buyer, coin, count = os.pullEvent("wallet_kiosk_sale")
            assert(peripheral.getType(side) == "wallet_kiosk" and #buyer > 0 and #kiosk.getOwner() > 0)
            kiosk.pulse()
            kiosk.setPrice(coin, count * 10 + kiosk.getCoins()[coin])
            """);
        BlockPos computer = helper.absolutePos(KIOSK.west());
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
            "setblock %d %d %d computercraft:computer_advanced{ComputerId:%d,On:1b}".formatted(computer.getX(), computer.getY(), computer.getZ(), COMPUTER_ID));

        int[] pulses = new int[1];
        helper.startSequence()
            .thenWaitUntil(() -> waitForComputer(helper, Files.exists(ready), "The computer has not started"))
            .thenExecute(() -> {
                assertAmount(helper, kiosk.price(), 3);
                helper.assertFalse(kiosk.hasPulses(), "Computers may not pulse the kiosk yet");
                kiosk.setComputersAllowed(true);
            })
            .thenWaitUntil(() -> waitForComputer(helper, kiosk.price() == 77 && kiosk.priceCoin() == ModItems.GOLD_COIN.get(), "The computer has not set the price"))
            .thenIdle(KioskBlockEntity.PRICE_CHANGE_TICKS + 1)
            .thenExecute(() -> {
                Wallet.of(owner).deposit(ModItems.GOLD_COIN.get(), 77);
                kiosk.addListener((buyer, coin, amount) -> pulses[0]++);
                helper.assertTrue(kiosk.sell(owner), "The purchase failed");
            })
            .thenWaitUntil(() -> waitForComputer(helper, kiosk.price() == 847, "The computer did not notice the sale, the price is " + kiosk.price()))
            .thenWaitUntil(() -> helper.assertTrue(pulses[0] == 1 && !kiosk.hasPulses(), "The pulses are not done"))
            .thenSucceed();
    }

    private static void waitForComputer(GameTestHelper helper, boolean done, String message) {
        if (!done) LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(20));
        helper.assertTrue(done, message);
    }

    private static KioskBlockEntity place(GameTestHelper helper, TestPlayer owner) {
        helper.setBlock(KIOSK, ModBlocks.WALLET_KIOSK.get());
        KioskBlockEntity kiosk = (KioskBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(KIOSK));
        kiosk.setOwner(owner);
        return kiosk;
    }

    private static void type(CoinMenu menu, TestPlayer player, String amount, int action) {
        menu.clickMenuButton(player, CoinMenu.CLEAR_AMOUNT);
        amount.chars().forEach(digit -> menu.clickMenuButton(player, digit - '0'));
        menu.clickMenuButton(player, action);
    }

    private static void click(GameTestHelper helper, TestPlayer player) {
        BlockPos pos = helper.absolutePos(KIOSK);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
        //? if >=1.21 {
        /*helper.getLevel().getBlockState(pos).useWithoutItem(helper.getLevel(), player, hit);
        *///?} else {
        helper.getLevel().getBlockState(pos).use(helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        //?}
    }

    private static void use(TestPlayer player) {
        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        stack.use(player.level(), player, InteractionHand.MAIN_HAND);
    }

    private static void assertPowered(GameTestHelper helper, boolean powered) {
        helper.assertTrue(helper.getBlockState(KIOSK).getValue(KioskBlock.POWERED) == powered, "The kiosk should " + (powered ? "" : "not ") + "be powered");
    }

    private static void assertLit(GameTestHelper helper, BlockPos pos, boolean lit) {
        helper.assertTrue(helper.getBlockState(pos).getValue(RedstoneLampBlock.LIT) == lit, "The lamp at " + pos + " should " + (lit ? "" : "not ") + "be lit");
    }

    private static void assertAmount(GameTestHelper helper, long actual, long expected) {
        helper.assertTrue(actual == expected, "Expected " + expected + " coins but found " + actual);
    }
}
