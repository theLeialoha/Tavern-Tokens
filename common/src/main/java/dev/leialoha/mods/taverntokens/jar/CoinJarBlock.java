package dev.leialoha.mods.taverntokens.jar;

import java.util.EnumMap;
import java.util.Map;

import dev.leialoha.mods.taverntokens.blocks.FacingBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
//? if <1.21
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CoinJarBlock extends FacingBlock implements EntityBlock {

    private final boolean givesBack;
    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    public CoinJarBlock(BlockBehaviour.Properties properties, boolean givesBack, double width, double height, double length) {
        super(properties);
        this.givesBack = givesBack;
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            boolean alongX = facing.getAxis() == Direction.Axis.X;
            double x = (alongX ? length : width) / 32;
            double z = (alongX ? width : length) / 32;
            shapes.put(facing, Shapes.box(0.5 - x, 0, 0.5 - z, 0.5 + x, height / 16, 0.5 + z));
        }
    }

    public boolean givesBack() {
        return givesBack;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CoinJarBlockEntity(pos, state);
    }

    @Override
    //? if >=1.21 {
    /*protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    *///?} else {
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    //?}
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof CoinJarBlockEntity jar) jar.use(player);
        return InteractionResult.CONSUME;
    }

    @Override
    //? if >=1.21 {
    /*public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    *///?} else {
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    //?}
        if (player instanceof ServerPlayer owner && level.getBlockEntity(pos) instanceof CoinJarBlockEntity jar) jar.collect(owner);
        //? if >=1.21 {
        /*return super.playerWillDestroy(level, pos, state, player);
        *///?} else {
        super.playerWillDestroy(level, pos, state, player);
        //?}
    }

    //? if <26.1 {
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CoinJarBlockEntity jar) jar.dropCoins();
        super.onRemove(state, level, pos, newState, moved);
    }
    //?}

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state.getValue(HorizontalDirectionalBlock.FACING));
    }
}
