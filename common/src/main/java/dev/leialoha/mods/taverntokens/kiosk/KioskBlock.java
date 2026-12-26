package dev.leialoha.mods.taverntokens.kiosk;

import dev.leialoha.mods.taverntokens.blocks.FacingBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
//? if <1.21
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class KioskBlock extends FacingBlock implements EntityBlock {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final int PULSE_TICKS = 6;
    public static final int PAUSE_TICKS = 4;

    public KioskBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KioskBlockEntity(pos, state);
    }

    @Override
    //? if >=1.21 {
    /*protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    *///?} else {
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    //?}
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        player.openMenu(state.getMenuProvider(level, pos));
        return InteractionResult.CONSUME;
    }

    @Override
    public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof KioskBlockEntity kiosk)) return null;
        return new SimpleMenuProvider((windowId, inventory, player) -> new KioskMenu(windowId, inventory, kiosk), kiosk.title());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player player && level.getBlockEntity(pos) instanceof KioskBlockEntity kiosk) kiosk.setOwner(player);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof KioskBlockEntity kiosk && !kiosk.isManagedBy(player)) return 0;
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof KioskBlockEntity kiosk)) return;
        if (state.getValue(POWERED)) {
            setPowered(state, level, pos, false);
            if (kiosk.hasPulses()) level.scheduleTick(pos, this, PAUSE_TICKS);
        } else if (kiosk.takePulse()) {
            setPowered(state, level, pos, true);
            level.scheduleTick(pos, this, PULSE_TICKS);
        }
    }

    private void setPowered(BlockState state, Level level, BlockPos pos, boolean powered) {
        level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_ALL);
        updateBelow(level, pos);
    }

    private void updateBelow(Level level, BlockPos pos) {
        //? if >=26.1 {
        /*level.updateNeighborsAt(pos.below(), this, null);
        *///?} else {
        level.updateNeighborsAt(pos.below(), this);
        //?}
    }

    @Override
    //? if >=26.1 {
    /*protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        if (state.getValue(POWERED)) updateBelow(level, pos);
    }
    *///?} else {
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (state.is(newState.getBlock())) return;
        if (level.getBlockEntity(pos) instanceof KioskBlockEntity kiosk) kiosk.dropCoins();
        super.onRemove(state, level, pos, newState, moved);
        if (state.getValue(POWERED)) updateBelow(level, pos);
    }
    //?}

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return direction == Direction.UP && state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }
}
