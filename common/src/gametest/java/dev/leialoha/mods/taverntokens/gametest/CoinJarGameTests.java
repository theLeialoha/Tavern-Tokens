package dev.leialoha.mods.taverntokens.gametest;

import java.util.List;
import java.util.Map;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.item.BagItem;
import dev.leialoha.mods.taverntokens.jar.CoinJarBlockEntity;
import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModItems;

import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.GameTests;
import dev.silentsean.mod.testkit.TestCleanup;
import dev.silentsean.mod.testkit.TestPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
//? if >=26.1
//import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
//? if >=26.1
//import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

@GameTests(TavernTokens.MOD_ID)
public final class CoinJarGameTests {

    private static final String TEMPLATE = "testkit/floor_3x3x3";
    private static final BlockPos JAR = new BlockPos(1, 2, 1);
    private static final int PAUSE = CoinJarBlockEntity.CLICK_TICKS + 1;

    private CoinJarGameTests() {}

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200)
    public static void anyoneCanTipAndTake(GameTestHelper helper) {
        CoinJarBlockEntity jar = place(helper, ModBlocks.TIP_JAR.get());
        TestPlayer guest = new TestPlayer(helper);
        TestPlayer other = new TestPlayer(helper);
        Item gold = ModItems.GOLD_COIN.get();
        Item iron = ModItems.IRON_COIN.get();
        helper.startSequence()
            .thenExecute(() -> {
                hold(guest, new ItemStack(gold, 3));
                for (int click = 0; click < 5; click++) click(helper, guest);
                assertCoins(helper, jar, Map.of(gold, 3L));
                helper.assertTrue(guest.getInventory().countItem(gold) == 0, "Holding the button should not take the coins back");
                hold(other, new ItemStack(iron, 2));
                click(helper, other);
                assertCoins(helper, jar, Map.of(gold, 3L, iron, 1L));
                helper.assertTrue(jar.pile().size() == 4, "Every coin should be shown but got " + jar.pile());
            })
            .thenIdle(PAUSE)
            .thenExecute(() -> {
                hold(guest, new ItemStack(Items.STICK));
                click(helper, guest);
                assertCoins(helper, jar, Map.of(gold, 3L, iron, 1L));
            })
            .thenIdle(PAUSE)
            .thenExecute(() -> {
                hold(guest, ItemStack.EMPTY);
                click(helper, guest);
                click(helper, guest);
                assertCoins(helper, jar, Map.of(gold, 3L));
                helper.assertTrue(guest.getInventory().countItem(iron) == 1, "The newest coins should be taken first");
                hold(guest, ItemStack.EMPTY);
            })
            .thenIdle(PAUSE)
            .thenExecute(() -> {
                hold(guest, ItemStack.EMPTY);
                click(helper, guest);
                assertCoins(helper, jar, Map.of());
                helper.assertTrue(guest.getInventory().countItem(gold) == 3, "The coins should be in the inventory");
            })
            .thenSucceed();
    }

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200)
    public static void breakingTheTipJarGivesEverythingBack(GameTestHelper helper) {
        CoinJarBlockEntity jar = place(helper, ModBlocks.TIP_JAR.get());
        fill(helper, jar, 10);
        helper.startSequence()
            .thenExecute(() -> helper.getLevel().destroyBlock(helper.absolutePos(JAR), true))
            .thenIdle(2)
            .thenExecute(() -> {
                assertDropped(helper, ModItems.GOLD_COIN.get(), 10);
                assertDropped(helper, ModBlocks.TIP_JAR.get().asItem(), 1);
            })
            .thenSucceed();
    }

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200)
    public static void thePiggyBankHasToBeBroken(GameTestHelper helper) {
        CoinJarBlockEntity bank = place(helper, ModBlocks.PIGGY_BANK.get());
        TestPlayer player = new TestPlayer(helper);
        fill(helper, bank, 100);
        helper.startSequence()
            .thenExecute(() -> click(helper, player))
            .thenExecute(() -> {
                assertCoins(helper, bank, Map.of(ModItems.GOLD_COIN.get(), 100L));
                helper.assertTrue(bank.getUpdatePacket() == null, "Clients should not be told what is inside");
                helper.getLevel().destroyBlock(helper.absolutePos(JAR), true);
            })
            .thenIdle(2)
            .thenExecute(() -> {
                assertDropped(helper, ModItems.GOLD_COIN.get(), 100);
                assertDropped(helper, ModBlocks.PIGGY_BANK.get().asItem(), 0);
            })
            .thenSucceed();
    }

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200)
    public static void manyCoinsAreSavedAndDropAsABag(GameTestHelper helper) {
        CoinJarBlockEntity bank = place(helper, ModBlocks.PIGGY_BANK.get());
        fill(helper, bank, 1000);
        CoinJarBlockEntity copy = new CoinJarBlockEntity(helper.absolutePos(JAR), helper.getBlockState(JAR));
        copy.setLevel(helper.getLevel());
        //? if >=26.1 {
        /*var registries = helper.getLevel().registryAccess();
        copy.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, bank.saveWithoutMetadata(registries)));
        *///?} elif >=1.21 {
        /*var registries = helper.getLevel().registryAccess();
        copy.loadWithComponents(bank.saveWithoutMetadata(registries), registries);
        *///?} else {
        copy.load(bank.saveWithoutMetadata());
        //?}
        assertCoins(helper, copy, Map.of(ModItems.GOLD_COIN.get(), 1000L));
        helper.assertTrue(copy.pile().size() == CoinJarBlockEntity.MAX_SHOWN, "Only some coins should be shown");
        helper.startSequence()
            .thenExecute(() -> helper.getLevel().destroyBlock(helper.absolutePos(JAR), true))
            .thenIdle(2)
            .thenExecute(() -> {
                List<ItemEntity> drops = drops(helper);
                helper.assertTrue(drops.size() == 1, "Expected one bag but found " + drops);
                long saved = BagItem.count(drops.get(0).getItem(), ModItems.GOLD_COIN.get(), helper.getLevel().registryAccess());
                helper.assertTrue(saved == 1000, "Expected 1000 coins but found " + saved);
            })
            .thenSucceed();
    }

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200, batch = "taverntokens.coin_jar_limits")
    public static void onlySoManyCoinsFitIn(GameTestHelper helper) {
        long tipJarLimit = TavernTokens.CONFIG.tipJarLimit.get();
        long piggyBankLimit = TavernTokens.CONFIG.piggyBankLimit.get();
        TestCleanup.after(helper, () -> {
            TavernTokens.CONFIG.tipJarLimit.set(tipJarLimit);
            TavernTokens.CONFIG.piggyBankLimit.set(piggyBankLimit);
        });
        TavernTokens.CONFIG.tipJarLimit.set(5L);
        TavernTokens.CONFIG.piggyBankLimit.set(7L);
        Item gold = ModItems.GOLD_COIN.get();
        Item iron = ModItems.IRON_COIN.get();
        TestPlayer player = new TestPlayer(helper);

        CoinJarBlockEntity bank = place(helper, ModBlocks.PIGGY_BANK.get());
        hold(player, new ItemStack(gold, 10));
        for (int click = 0; click < 10; click++) click(helper, player);
        assertCoins(helper, bank, Map.of(gold, 7L));
        helper.assertTrue(player.getMainHandItem().getCount() == 3, "The coins that don't fit should stay in the hand");
        helper.setBlock(JAR, Blocks.AIR);

        CoinJarBlockEntity jar = place(helper, ModBlocks.TIP_JAR.get());
        hold(player, new ItemStack(gold, 3));
        for (int click = 0; click < 3; click++) click(helper, player);
        hold(player, new ItemStack(iron, 4));
        for (int click = 0; click < 4; click++) click(helper, player);
        assertCoins(helper, jar, Map.of(gold, 3L, iron, 2L));
        helper.startSequence()
            .thenIdle(PAUSE)
            .thenExecute(() -> {
                hold(player, ItemStack.EMPTY);
                click(helper, player);
                assertCoins(helper, jar, Map.of(gold, 3L));
            })
            .thenIdle(PAUSE)
            .thenExecute(() -> {
                hold(player, new ItemStack(iron, 4));
                click(helper, player);
                assertCoins(helper, jar, Map.of(gold, 3L, iron, 1L));
            })
            .thenSucceed();
    }

    private static CoinJarBlockEntity place(GameTestHelper helper, Block block) {
        helper.setBlock(JAR, block);
        return (CoinJarBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(JAR));
    }

    private static void fill(GameTestHelper helper, CoinJarBlockEntity jar, int amount) {
        TestPlayer player = new TestPlayer(helper);
        for (int coin = 0; coin < amount; coin++) {
            if (player.getMainHandItem().isEmpty()) hold(player, new ItemStack(ModItems.GOLD_COIN.get(), 64));
            click(helper, player);
        }
        assertCoins(helper, jar, Map.of(ModItems.GOLD_COIN.get(), (long) amount));
    }

    private static void hold(TestPlayer player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    }

    private static void click(GameTestHelper helper, TestPlayer player) {
        BlockPos pos = helper.absolutePos(JAR);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
        //? if >=1.21 {
        /*helper.getLevel().getBlockState(pos).useWithoutItem(helper.getLevel(), player, hit);
        *///?} else {
        helper.getLevel().getBlockState(pos).use(helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        //?}
    }

    private static void assertCoins(GameTestHelper helper, CoinJarBlockEntity jar, Map<Item, Long> expected) {
        helper.assertTrue(jar.coins().equals(expected), "Expected " + expected + " but found " + jar.coins());
    }

    private static List<ItemEntity> drops(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(JAR)).inflate(1.5));
    }

    private static void assertDropped(GameTestHelper helper, Item item, int expected) {
        int found = drops(helper).stream().map(ItemEntity::getItem).filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
        helper.assertTrue(found == expected, "Expected " + expected + " x " + item + " but found " + found);
    }
}
