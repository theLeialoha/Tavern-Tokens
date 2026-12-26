package dev.leialoha.mods.taverntokens.gametest;

import java.util.List;
import java.util.Map;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.press.CoinPressBlock;
import dev.leialoha.mods.taverntokens.press.CoinPressBlockEntity;
import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModItems;

import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.GameTests;
import dev.silentsean.mod.testkit.TestCleanup;
import dev.silentsean.mod.testkit.TestPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
//? if >=26.1
//import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
//? if >=26.1
//import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

@GameTests(TavernTokens.MOD_ID)
public final class CoinPressGameTests {

    private static final String TEMPLATE = "testkit/floor_3x3x3";
    private static final BlockPos PRESS = new BlockPos(1, 2, 1);

    private CoinPressGameTests() {}

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200)
    public static void everyIngotBecomesItsCoins(GameTestHelper helper) {
        Map<Item, Item> recipes = Map.of(Items.COPPER_INGOT, ModItems.COPPER_COIN.get(), Items.IRON_INGOT, ModItems.IRON_COIN.get(),
            Items.GOLD_INGOT, ModItems.GOLD_COIN.get(), Items.NETHERITE_INGOT, ModItems.NETHERITE_COIN.get());
        GameTestSequence sequence = helper.startSequence();
        recipes.forEach((ingot, coin) -> {
            Hand hand = new Hand(helper, Direction.NORTH);
            sequence.thenExecute(hand::placePress);
            sequence.thenExecute(() -> hand.usePlateWith(new ItemStack(ingot, 2)));
            hand.pull(sequence, CoinPressBlock.ARM_DOWN);
            sequence.thenExecute(() -> hand.assertPlate(1, coin, 4));
        });
        sequence.thenSucceed();
    }

    @GameTestCase(template = TEMPLATE, timeoutTicks = 300)
    public static void worksInEveryRotation(GameTestHelper helper) {
        GameTestSequence sequence = helper.startSequence();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Hand hand = new Hand(helper, facing);
            sequence.thenExecute(hand::placePress);
            sequence.thenExecute(() -> hand.usePlateWith(new ItemStack(Items.GOLD_INGOT)));
            sequence.thenExecute(() -> {
                Vec3 otherSide = Vec3.atCenterOf(hand.pos).add(Vec3.atCenterOf(hand.pos)).subtract(hand.handle(0));
                hand.lookAt(hand.handle(0));
                hand.use(new Vec3(otherSide.x, hand.handle(0).y, otherSide.z));
            });
            sequence.thenIdle(CoinPressBlockEntity.CLICK_TICKS + 1);
            sequence.thenExecute(() -> hand.assertArm(0));
            hand.pull(sequence, 2);
            sequence.thenExecute(() -> hand.assertArm(2));
            hand.pull(sequence, CoinPressBlock.ARM_DOWN);
            sequence.thenExecute(() -> hand.assertPlate(0, ModItems.GOLD_COIN.get(), 4));
        }
        sequence.thenSucceed();
    }

    @GameTestCase(template = TEMPLATE, timeoutTicks = 200)
    public static void armHasToComeBackUp(GameTestHelper helper) {
        Hand hand = new Hand(helper, Direction.EAST);
        GameTestSequence sequence = helper.startSequence();
        sequence.thenExecute(hand::placePress);
        sequence.thenExecute(() -> hand.usePlateWith(new ItemStack(Items.IRON_INGOT, 3)));
        hand.pull(sequence, CoinPressBlock.ARM_DOWN - 1);
        sequence.thenExecute(() -> hand.assertPlate(3, null, 0));
        hand.pull(sequence, CoinPressBlock.ARM_DOWN);
        hand.pull(sequence, 1);
        hand.pull(sequence, CoinPressBlock.ARM_DOWN);
        sequence.thenExecute(() -> hand.assertPlate(2, ModItems.IRON_COIN.get(), 4));
        hand.pull(sequence, 0);
        hand.pull(sequence, CoinPressBlock.ARM_DOWN);
        sequence.thenExecute(() -> hand.assertPlate(1, ModItems.IRON_COIN.get(), 8));
        sequence.thenExecute(() -> hand.assertArm(CoinPressBlock.ARM_DOWN));
        sequence.thenIdle(CoinPressBlockEntity.HOLD_TICKS + CoinPressBlock.ARM_DOWN + 2);
        sequence.thenExecute(() -> hand.assertArm(0));
        sequence.thenSucceed();
    }

    @GameTestCase(template = TEMPLATE, timeoutTicks = 400)
    public static void plateTakesOnlyWhatItCan(GameTestHelper helper) {
        Hand hand = new Hand(helper, Direction.SOUTH);
        GameTestSequence sequence = helper.startSequence();
        sequence.thenExecute(hand::placePress);
        sequence.thenExecute(() -> hand.usePlateWith(new ItemStack(Items.STICK)));
        sequence.thenExecute(() -> {
            hand.assertPlate(0, null, 0);
            helper.assertTrue(hand.player.getMainHandItem().is(Items.STICK), "The stick should stay in the hand");
        });
        sequence.thenIdle(CoinPressBlockEntity.CLICK_TICKS + 1);
        sequence.thenExecute(() -> hand.usePlateWith(new ItemStack(Items.GOLD_INGOT, 40)));
        sequence.thenExecute(() -> hand.usePlateWith(ItemStack.EMPTY));
        sequence.thenExecute(() -> hand.assertPlate(40, null, 0));
        sequence.thenIdle(CoinPressBlockEntity.CLICK_TICKS + 1);
        sequence.thenExecute(() -> hand.usePlateWith(new ItemStack(Items.GOLD_INGOT, 40)));
        sequence.thenExecute(() -> {
            hand.assertPlate(64, null, 0);
            helper.assertTrue(hand.player.getMainHandItem().getCount() == 16, "What does not fit should stay in the hand");
        });
        for (int pull = 0; pull < 17; pull++) {
            hand.pull(sequence, CoinPressBlock.ARM_DOWN);
            hand.pull(sequence, 0);
        }
        sequence.thenExecute(() -> hand.assertPlate(48, ModItems.GOLD_COIN.get(), 64));
        sequence.thenIdle(CoinPressBlockEntity.HOLD_TICKS + 1);
        sequence.thenExecute(() -> hand.usePlateWith(ItemStack.EMPTY));
        sequence.thenExecute(() -> hand.assertPlate(48, null, 0));
        sequence.thenIdle(CoinPressBlockEntity.CLICK_TICKS + 1);
        sequence.thenExecute(() -> hand.use(Vec3.atCenterOf(hand.pos)));
        sequence.thenExecute(() -> {
            hand.assertPlate(0, null, 0);
            helper.assertTrue(hand.player.getInventory().countItem(ModItems.GOLD_COIN.get()) == 64, "The coins should be in the inventory");
            helper.assertTrue(hand.player.getInventory().countItem(Items.GOLD_INGOT) == 48, "The ingots should be in the inventory");
        });
        sequence.thenSucceed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void dropsAndSavesWhatIsOnThePlate(GameTestHelper helper) {
        Hand hand = new Hand(helper, Direction.WEST);
        hand.placePress();
        hand.usePlateWith(new ItemStack(Items.IRON_INGOT, 5));
        CoinPressBlockEntity copy = new CoinPressBlockEntity(hand.pos, helper.getBlockState(PRESS));
        copy.setLevel(helper.getLevel());
        //? if >=26.1 {
        /*var registries = helper.getLevel().registryAccess();
        copy.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, hand.press().saveWithoutMetadata(registries)));
        *///?} elif >=1.21 {
        /*var registries = helper.getLevel().registryAccess();
        copy.loadWithComponents(hand.press().saveWithoutMetadata(registries), registries);
        *///?} else {
        copy.load(hand.press().saveWithoutMetadata());
        //?}
        helper.assertTrue(copy.ingots().is(Items.IRON_INGOT) && copy.ingots().getCount() == 5 && copy.coins().isEmpty(), "Saved as " + copy.ingots() + " and " + copy.coins());
        helper.setBlock(PRESS, Blocks.AIR);
        helper.assertItemEntityCountIs(Items.IRON_INGOT, PRESS, 2, 5);
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE)
    public static void canBeCraftedAndMined(GameTestHelper helper) {
        helper.setBlock(PRESS, ModBlocks.COIN_PRESS.get());
        List<ItemStack> drops = Block.getDrops(helper.getBlockState(PRESS), helper.getLevel(), helper.absolutePos(PRESS), null, null, new ItemStack(Items.IRON_PICKAXE));
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(ModItems.COIN_PRESS.get()), "Unexpected drops " + drops);
        helper.assertTrue(new ItemStack(Items.WOODEN_PICKAXE).isCorrectToolForDrops(helper.getBlockState(PRESS)), "A pickaxe should mine it");
        for (String name : List.of("coin_press", "wallet_kiosk", "money_bag")) {
            helper.assertTrue(helper.getLevel().getServer().getRecipeManager().getRecipes().stream()
                //? if >=26.1 {
                /*.anyMatch(recipe -> recipe.id().identifier().equals(TavernTokens.id(name))), "There is no crafting recipe for " + name);
                *///?} elif >=1.21 {
                /*.anyMatch(recipe -> recipe.id().equals(TavernTokens.id(name))), "There is no crafting recipe for " + name);
                *///?} else {
                .anyMatch(recipe -> recipe.getId().equals(TavernTokens.id(name))), "There is no crafting recipe for " + name);
                //?}
        }
        helper.succeed();
    }

    @GameTestCase(template = TEMPLATE, batch = "taverntokens.admins_only")
    public static void canBeLimitedToAdmins(GameTestHelper helper) {
        TestCleanup.after(helper, () -> TavernTokens.CONFIG.coinPressAdminsOnly.set(false));
        Hand hand = new Hand(helper, Direction.NORTH);
        hand.placePress();
        helper.assertTrue(CoinPressBlock.isAllowed(hand.player), "Everyone can use the press by default");
        TavernTokens.CONFIG.coinPressAdminsOnly.set(true);
        hand.usePlateWith(new ItemStack(Items.IRON_INGOT));
        hand.assertPlate(0, null, 0);
        TavernTokens.CONFIG.coinPressAdminsOnly.set(false);
        hand.usePlateWith(new ItemStack(Items.IRON_INGOT));
        hand.assertPlate(1, null, 0);
        helper.succeed();
    }

    private static final class Hand {
        private final GameTestHelper helper;
        private final Direction facing;
        private final BlockPos pos;
        private final TestPlayer player;

        private Hand(GameTestHelper helper, Direction facing) {
            this.helper = helper;
            this.facing = facing;
            pos = helper.absolutePos(PRESS);
            player = new TestPlayer(helper);
        }

        private void placePress() {
            helper.setBlock(PRESS, Blocks.AIR);
            helper.setBlock(PRESS, ModBlocks.COIN_PRESS.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing));
            Vec3 front = Vec3.atBottomCenterOf(pos).relative(facing, 2);
            player.setPos(front.x, front.y, front.z);
        }

        private CoinPressBlockEntity press() {
            return (CoinPressBlockEntity) helper.getLevel().getBlockEntity(pos);
        }

        private Vec3 handle(int arm) {
            return CoinPressBlock.handle(pos, facing, arm);
        }

        private void lookAt(Vec3 point) {
            Vec3 look = point.subtract(player.getEyePosition());
            player.setYRot((float) Math.toDegrees(Math.atan2(-look.x, look.z)));
            player.setXRot((float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance())));
        }

        private void use(Vec3 point) {
            BlockHitResult hit = new BlockHitResult(point, facing, pos, false);
            //? if >=1.21 {
            /*helper.getLevel().getBlockState(pos).useWithoutItem(helper.getLevel(), player, hit);
            *///?} else {
            helper.getLevel().getBlockState(pos).use(helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            //?}
        }

        private void usePlateWith(ItemStack stack) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            Vec3 plate = Vec3.atCenterOf(pos);
            lookAt(plate);
            use(plate);
        }

        private void pull(GameTestSequence sequence, int arm) {
            sequence.thenExecute(() -> {
                int now = helper.getBlockState(PRESS).getValue(CoinPressBlock.ARM);
                lookAt(handle(now));
                use(handle(now));
                lookAt(handle(arm));
            });
            sequence.thenIdle(CoinPressBlock.ARM_DOWN + 1);
        }

        private void assertArm(int expected) {
            int arm = helper.getBlockState(PRESS).getValue(CoinPressBlock.ARM);
            helper.assertTrue(arm == expected, "Facing " + facing + ", the arm should be at " + expected + " and not at " + arm);
        }

        private void assertPlate(int ingots, Item coin, int coins) {
            ItemStack input = press().ingots();
            ItemStack output = press().coins();
            helper.assertTrue(input.getCount() == ingots && output.getCount() == coins && (coin == null || output.is(coin)),
                "Facing " + facing + ", expected " + ingots + " ingots and " + coins + " of " + coin + " but found " + input + " and " + output);
        }
    }
}
