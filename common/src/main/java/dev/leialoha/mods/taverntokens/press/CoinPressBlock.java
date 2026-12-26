package dev.leialoha.mods.taverntokens.press;

import java.util.EnumMap;
import java.util.Map;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.blocks.FacingBlock;
import dev.leialoha.mods.taverntokens.utils.Players;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
//? if <1.21
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CoinPressBlock extends FacingBlock implements EntityBlock {

    public static final int ARM_DOWN = 4;
    public static final IntegerProperty ARM = IntegerProperty.create("arm", 0, ARM_DOWN);
    private static final Component ADMINS_ONLY = Component.translatable("block." + TavernTokens.MOD_ID + ".coin_press.admins_only");

    private static final double ARM_X = 2.5 / 16;
    private static final double ARM_SIDE = 4.1 / 16;
    private static final double PIVOT_Y = 8.5 / 16;
    private static final double PIVOT_Z = 9.5 / 16;
    private static final double REACH = 7.5 / 16;
    private static final double ARM_RAISED = 45;
    private static final double ARM_STEP = 22.5;

    private static final Map<Direction, VoxelShape> BODIES = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> OUTLINES = new EnumMap<>(Direction.class);

    static {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape body = box(facing, 3, 0, 2, 13, 14, 15);
            BODIES.put(facing, body);
            OUTLINES.put(facing, Shapes.or(body, box(facing, 1, 2, 1, 4, 16, 11)));
        }
    }

    public CoinPressBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ARM, 0));
    }

    public static boolean isAllowed(Player player) {
        return !TavernTokens.CONFIG.coinPressAdminsOnly.get() || Players.isAdmin(player);
    }

    public static Vec3 handle(BlockPos pos, Direction facing, int arm) {
        double angle = Math.toRadians(ARM_RAISED - ARM_STEP * arm);
        Vec3 local = new Vec3(ARM_X, PIVOT_Y + REACH * Math.sin(angle), PIVOT_Z - REACH * Math.cos(angle));
        return toWorld(facing, local).add(pos.getX(), pos.getY(), pos.getZ());
    }

    public static int armLookedAt(BlockPos pos, Direction facing, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        int closest = 0;
        double best = -1;
        for (int arm = 0; arm <= ARM_DOWN; arm++) {
            double match = handle(pos, facing, arm).subtract(eye).normalize().dot(look);
            if (match <= best) continue;
            best = match;
            closest = arm;
        }
        return closest;
    }

    private static boolean isOnArm(BlockState state, BlockPos pos, Player player, BlockHitResult hit) {
        Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
        Vec3 local = toLocal(facing, hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ()));
        return local.x <= ARM_SIDE && Math.abs(armLookedAt(pos, facing, player) - state.getValue(ARM)) <= 1;
    }

    private static int turns(Direction facing) {
        return (facing.get2DDataValue() + 2) % 4;
    }

    private static Vec3 toWorld(Direction facing, Vec3 point) {
        for (int turn = turns(facing); turn > 0; turn--) point = new Vec3(1 - point.z, point.y, point.x);
        return point;
    }

    private static Vec3 toLocal(Direction facing, Vec3 point) {
        for (int turn = turns(facing); turn > 0; turn--) point = new Vec3(point.z, point.y, 1 - point.x);
        return point;
    }

    private static VoxelShape box(Direction facing, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        Vec3 from = toWorld(facing, new Vec3(minX / 16, minY / 16, minZ / 16));
        Vec3 to = toWorld(facing, new Vec3(maxX / 16, maxY / 16, maxZ / 16));
        return Shapes.box(Math.min(from.x, to.x), from.y, Math.min(from.z, to.z), Math.max(from.x, to.x), to.y, Math.max(from.z, to.z));
    }

    @Override
    //? if >=1.21 {
    /*protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    *///?} else {
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    //?}
        boolean onArm = isOnArm(state, pos, player, hit);
        if (level.isClientSide()) return onArm || state.getValue(ARM) > 0 ? InteractionResult.CONSUME : InteractionResult.SUCCESS;
        if (!isAllowed(player)) Players.notify(player, ADMINS_ONLY);
        else if (level.getBlockEntity(pos) instanceof CoinPressBlockEntity press && !press.holdArm(player, onArm)) press.usePlate(player);
        return InteractionResult.CONSUME;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof CoinPressBlockEntity press) press.moveArm(state, level);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CoinPressBlockEntity(pos, state);
    }

    //? if <26.1 {
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CoinPressBlockEntity press) press.dropItems();
        super.onRemove(state, level, pos, newState, moved);
    }
    //?}

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return OUTLINES.get(state.getValue(HorizontalDirectionalBlock.FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BODIES.get(state.getValue(HorizontalDirectionalBlock.FACING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ARM);
    }
}
