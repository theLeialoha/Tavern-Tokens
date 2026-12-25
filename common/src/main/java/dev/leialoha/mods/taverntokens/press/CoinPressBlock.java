package dev.leialoha.mods.taverntokens.press;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.blocks.MenuBlock;
import dev.leialoha.mods.taverntokens.utils.Players;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CoinPressBlock extends MenuBlock {

    public static final int ARM_DOWN = 4;
    public static final IntegerProperty ARM = IntegerProperty.create("arm", 0, ARM_DOWN);
    private static final Component TITLE = Component.translatable("block." + TavernTokens.MOD_ID + ".coin_press");
    private static final Component ADMINS_ONLY = Component.translatable("block." + TavernTokens.MOD_ID + ".coin_press.admins_only");
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);

    public CoinPressBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ARM, 0));
    }

    public static boolean isAllowed(Player player) {
        return !TavernTokens.CONFIG.coinPressAdminsOnly.get() || Players.isAdmin(player);
    }

    @Override
    protected boolean mayOpen(Player player) {
        if (isAllowed(player)) return true;
        Players.notify(player, ADMINS_ONLY);
        return false;
    }

    @Override
    public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider((windowId, inventory, player) -> new CoinPressMenu(windowId, inventory, ContainerLevelAccess.create(level, pos)), TITLE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ARM);
    }
}
