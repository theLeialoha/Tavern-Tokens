package dev.leialoha.mods.taverntokens.gametest;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.item.BagItem;
import dev.leialoha.mods.taverntokens.kiosk.KioskBlock;
import dev.leialoha.mods.taverntokens.kiosk.KioskBlockEntity;
import dev.leialoha.mods.taverntokens.kiosk.KioskMenu;
import dev.leialoha.mods.taverntokens.kiosk.SignalLength;
import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.registry.ModTags;
import dev.leialoha.mods.taverntokens.utils.PlatformHook;
import dev.leialoha.mods.taverntokens.wallet.CoinMenu;

import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.GameTests;
import dev.silentsean.mod.testkit.TestPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.material.Fluids;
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

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200)
    public static void paymentsUseTheInventoryThenBagsThenTheWallet(GameTestHelper helper) {
        TestPlayer owner = new TestPlayer(helper);
        TestPlayer buyer = new TestPlayer(helper);
        KioskBlockEntity kiosk = place(helper, owner);
        Item coin = ModItems.GOLD_COIN.get();
        kiosk.setPrice(coin, 100);
        ItemStack bag = bag(helper, coin, 30);
        ItemStack deathBag = bag(helper, coin, 20);
        BagItem.fill(deathBag, ModItems.IRON_COIN.get(), 7, helper.getLevel().registryAccess());
        BagItem.makeShadowed(deathBag, true);
        buyer.getInventory().setItem(3, bag);
        buyer.getInventory().setItem(4, deathBag);
        buyer.getInventory().setItem(20, new ItemStack(coin, 64));
        Wallet wallet = Wallet.of(buyer);
        wallet.deposit(coin, 50);

        helper.startSequence()
            .thenIdle(KioskBlockEntity.PRICE_CHANGE_TICKS + 1)
            .thenExecute(() -> {
                helper.assertTrue(kiosk.sell(buyer), "The coins of all three places should be enough");
                assertAmount(helper, buyer.getInventory().countItem(coin), 0);
                helper.assertFalse(BagItem.hasContents(buyer.getInventory().getItem(3)), "The first bag should be empty");
                assertBag(helper, buyer.getInventory().getItem(4), coin, 14);
                assertAmount(helper, wallet.count(coin), 50);
                helper.assertFalse(kiosk.sell(buyer), "64 coins are not enough");
                assertBag(helper, buyer.getInventory().getItem(4), coin, 14);
                assertAmount(helper, wallet.count(coin), 50);
                kiosk.setPrice(coin, 40);
            })
            .thenIdle(KioskBlockEntity.PRICE_CHANGE_TICKS + 1)
            .thenExecute(() -> {
                helper.assertTrue(kiosk.sell(buyer), "The second purchase failed");
                assertBag(helper, buyer.getInventory().getItem(4), coin, 0);
                assertBag(helper, buyer.getInventory().getItem(4), ModItems.IRON_COIN.get(), 7);
                assertAmount(helper, wallet.count(coin), 24);
                assertAmount(helper, kiosk.coins().get(coin), 140);
                helper.assertTrue(buyer.getInventory().getItem(3).is(ModItems.MONEY_BAG.get()), "The crafted bag should stay");
                kiosk.setPrice(ModItems.IRON_COIN.get(), 7);
            })
            .thenIdle(KioskBlockEntity.PRICE_CHANGE_TICKS + 1)
            .thenExecute(() -> {
                helper.assertTrue(kiosk.sell(buyer), "The third purchase failed");
                helper.assertTrue(buyer.getInventory().getItem(4).isEmpty(), "The empty bag from a death should disappear");
            })
            .thenSucceed();
    }

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200)
    public static void dispensersBelowAreLocked(GameTestHelper helper) {
        TestPlayer owner = new TestPlayer(helper);
        TestPlayer buyer = new TestPlayer(helper);
        BlockPos below = KIOSK.below();
        helper.setBlock(below.below(), Blocks.HOPPER);
        KioskBlockEntity kiosk = place(helper, owner);
        helper.setBlock(below, Blocks.DISPENSER);
        BlockPos pos = helper.absolutePos(below);
        DispenserBlockEntity dispenser = (DispenserBlockEntity) helper.getLevel().getBlockEntity(pos);
        dispenser.setItem(0, new ItemStack(Items.STICK, 10));
        helper.setBlock(below.east(), Blocks.REDSTONE_BLOCK);
        helper.setBlock(KIOSK.west(), Blocks.REDSTONE_BLOCK);
        kiosk.setPrice(ModItems.GOLD_COIN.get(), 1);
        Wallet.of(buyer).deposit(ModItems.GOLD_COIN.get(), 1);

        click(helper, buyer, below);
        helper.assertTrue(buyer.containerMenu == buyer.inventoryMenu, "A buyer opened the dispenser");
        click(helper, owner, below);
        helper.assertTrue(owner.containerMenu instanceof DispenserMenu, "The owner cannot open the dispenser");
        helper.assertTrue(helper.getBlockState(below).getDestroyProgress(buyer, helper.getLevel(), pos) == 0, "A buyer can break the dispenser");
        helper.assertTrue(helper.getBlockState(below).getDestroyProgress(owner, helper.getLevel(), pos) > 0, "The owner cannot break the dispenser");
        float resistance = new ExplosionDamageCalculator().getBlockExplosionResistance(null, helper.getLevel(), pos, helper.getBlockState(below),
            Fluids.EMPTY.defaultFluidState()).orElse(0F);
        helper.assertTrue(resistance >= 1200, "Explosions break the dispenser");

        helper.startSequence()
            .thenIdle(KioskBlockEntity.PRICE_CHANGE_TICKS + 10)
            .thenExecute(() -> {
                assertAmount(helper, dispenser.getItem(0).getCount(), 10);
                helper.assertTrue(kiosk.sell(buyer), "The purchase failed");
            })
            .thenIdle(30)
            .thenExecute(() -> {
                assertAmount(helper, dispenser.getItem(0).getCount(), 9);
                helper.setBlock(KIOSK, Blocks.AIR);
                helper.assertTrue(helper.getBlockState(below).getDestroyProgress(buyer, helper.getLevel(), pos) > 0, "The lock should end with the kiosk");
            })
            .thenWaitUntil(() -> helper.assertTrue(dispenser.getItem(0).getCount() < 8, "Without a kiosk, redstone and hoppers should work again"))
            .thenSucceed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void onlyItemsInTheCoinTagAreListed(GameTestHelper helper) {
        TestPlayer owner = new TestPlayer(helper);
        KioskMenu menu = new KioskMenu(1, owner.getInventory(), place(helper, owner));
        menu.clickMenuButton(owner, KioskMenu.CHOOSE);
        menu.broadcastChanges();
        List<Item> listed = menu.slots.stream().skip(KioskMenu.CHOICE_SLOT).filter(Slot::hasItem).map(slot -> slot.getItem().getItem()).toList();
        List<Item> tagged = BuiltInRegistries.ITEM.stream().filter(item -> new ItemStack(item).is(ModTags.COINS)).toList();
        helper.assertTrue(listed.contains(ModItems.COPPER_COIN.get()) && listed.contains(ModItems.NETHERITE_COIN.get()), "Expected the mod's coins but got " + listed);
        helper.assertTrue(listed.size() == tagged.size() && tagged.containsAll(listed), "Expected " + tagged + " but got " + listed);
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void manyCoinsAreSplitIntoPages(GameTestHelper helper) throws ReflectiveOperationException {
        TestPlayer owner = new TestPlayer(helper);
        KioskMenu menu = new KioskMenu(1, owner.getInventory(), place(helper, owner));
        List<Item> coins = BuiltInRegistries.ITEM.stream().filter(item -> item != Items.AIR).limit(2 * CoinMenu.CHOICES + 1).toList();
        Field listed = KioskMenu.class.getDeclaredField("coins");
        listed.setAccessible(true);
        listed.set(menu, coins);
        menu.clickMenuButton(owner, KioskMenu.CHOOSE);
        helper.assertTrue(menu.hasPages() && !menu.canPageBack() && menu.canPageForward(), "The first page should only go forward");
        for (int press = 0; press < 5; press++) menu.clickMenuButton(owner, KioskMenu.NEXT_PAGE);
        menu.broadcastChanges();
        helper.assertTrue(menu.canPageBack() && !menu.canPageForward(), "The last page should only go back");
        helper.assertTrue(menu.getSlot(KioskMenu.CHOICE_SLOT).getItem().is(coins.get(48)) && !menu.getSlot(KioskMenu.CHOICE_SLOT + 1).hasItem(), "The last page should have one coin");
        helper.assertFalse(menu.clickMenuButton(owner, KioskMenu.SELECT + 1), "An empty place cannot be chosen");
        menu.clickMenuButton(owner, KioskMenu.PREVIOUS_PAGE);
        menu.clickMenuButton(owner, KioskMenu.SELECT + 3);
        menu.clickMenuButton(owner, KioskMenu.CHOOSE);
        menu.broadcastChanges();
        helper.assertTrue(menu.getSlot(KioskMenu.COIN_SLOT).getItem().is(coins.get(27)), "The wrong coin was chosen");
        helper.assertTrue(menu.getSlot(KioskMenu.CHOICE_SLOT + 3).getItem().is(coins.get(27)), "The list should open at the chosen coin");
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200)
    public static void theSignalStaysOnAsLongAsSet(GameTestHelper helper) {
        TestPlayer owner = new TestPlayer(helper);
        KioskBlockEntity kiosk = place(helper, owner);
        KioskMenu menu = new KioskMenu(1, owner.getInventory(), kiosk);
        assertAmount(helper, kiosk.signalTicks(), KioskBlock.PULSE_TICKS);
        for (int step = 0; step < SignalLength.STEPS; step++) {
            helper.assertTrue(menu.clickMenuButton(owner, KioskMenu.SET_SIGNAL + step), "The signal cannot be set to step " + step);
            assertAmount(helper, kiosk.signalTicks(), step < 20 ? step + 1 : (step - 18) * 20);
            assertAmount(helper, SignalLength.step(kiosk.signalTicks()), step);
        }
        assertAmount(helper, kiosk.signalTicks(), 200);
        helper.assertFalse(menu.clickMenuButton(owner, KioskMenu.SET_SIGNAL + SignalLength.STEPS), "The signal cannot be longer than 10 seconds");
        menu.clickMenuButton(new TestPlayer(helper), KioskMenu.SET_SIGNAL);
        assertAmount(helper, kiosk.signalTicks(), 200);
        menu.clickMenuButton(owner, KioskMenu.SET_SIGNAL + SignalLength.step(60));
        assertAmount(helper, kiosk.signalTicks(), 60);
        helper.setBlock(KIOSK.below(), Blocks.IRON_TRAPDOOR);

        long[] start = new long[1];
        kiosk.pulse();
        helper.startSequence()
            .thenWaitUntil(() -> assertPowered(helper, true))
            .thenExecute(() -> {
                start[0] = helper.getTick();
                helper.assertTrue(helper.getBlockState(KIOSK.below()).getValue(TrapDoorBlock.OPEN), "The trapdoor should open");
            })
            .thenIdle(50)
            .thenExecute(() -> assertPowered(helper, true))
            .thenWaitUntil(() -> assertPowered(helper, false))
            .thenExecute(() -> {
                long ticks = helper.getTick() - start[0];
                helper.assertTrue(ticks >= 58 && ticks <= 62, "The signal was on for " + ticks + " ticks");
                helper.assertFalse(helper.getBlockState(KIOSK.below()).getValue(TrapDoorBlock.OPEN), "The trapdoor should close");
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
        helper.assertFalse(ownerMenu.clickMenuButton(owner, KioskMenu.SELECT + 1), "The list of coins is not open yet");
        buyerMenu.clickMenuButton(buyer, KioskMenu.CHOOSE);
        helper.assertFalse(buyerMenu.isChoosing(), "A buyer can choose the coin");
        ownerMenu.clickMenuButton(owner, KioskMenu.CHOOSE);
        ownerMenu.broadcastChanges();
        Item second = ownerMenu.getSlot(KioskMenu.CHOICE_SLOT + 1).getItem().getItem();
        ownerMenu.clickMenuButton(owner, KioskMenu.SELECT + 1);
        ownerMenu.broadcastChanges();
        helper.assertTrue(ownerMenu.getSlot(KioskMenu.COIN_SLOT).getItem().is(second), "The coin was not chosen");
        helper.assertTrue(!ownerMenu.isChoosing() && !ownerMenu.getSlot(KioskMenu.CHOICE_SLOT).hasItem(), "The list should close after choosing");
        type(ownerMenu, owner, "1250", KioskMenu.SET_PRICE);
        helper.assertTrue(kiosk.price() == 1250 && kiosk.priceCoin() == second && second != first, "The price was not set: " + kiosk.price() + " of " + kiosk.priceCoin());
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
        kiosk.setSignalTicks(160);
        BlockPos pos = helper.absolutePos(KIOSK);
        var registries = helper.getLevel().registryAccess();
        //? if >=1.21 {
        /*KioskBlockEntity loaded = (KioskBlockEntity) KioskBlockEntity.loadStatic(pos, kiosk.getBlockState(), kiosk.saveWithFullMetadata(registries), registries);
        *///?} else {
        KioskBlockEntity loaded = (KioskBlockEntity) KioskBlockEntity.loadStatic(pos, kiosk.getBlockState(), kiosk.saveWithFullMetadata());
        //?}
        helper.assertTrue(loaded.price() == 7_000_000_000L && loaded.priceCoin() == ModItems.NETHERITE_COIN.get(), "The price was lost");
        assertAmount(helper, loaded.signalTicks(), 160);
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

    private static ItemStack bag(GameTestHelper helper, Item coin, long amount) {
        ItemStack bag = new ItemStack(ModItems.MONEY_BAG.get());
        BagItem.fill(bag, coin, amount, helper.getLevel().registryAccess());
        return bag;
    }

    private static void assertBag(GameTestHelper helper, ItemStack bag, Item coin, long expected) {
        assertAmount(helper, BagItem.count(bag, coin, helper.getLevel().registryAccess()), expected);
    }

    private static void click(GameTestHelper helper, TestPlayer player) {
        click(helper, player, KIOSK);
    }

    private static void click(GameTestHelper helper, TestPlayer player, BlockPos block) {
        BlockPos pos = helper.absolutePos(block);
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
