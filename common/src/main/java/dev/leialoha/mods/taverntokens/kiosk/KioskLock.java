package dev.leialoha.mods.taverntokens.kiosk;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class KioskLock {

    public static final float BLAST_RESISTANCE = 3_600_000;

    private KioskLock() {}

    public static KioskBlockEntity find(BlockGetter level, BlockPos pos, BlockState state) {
        return state.getBlock() instanceof DispenserBlock && level.getBlockEntity(pos.above()) instanceof KioskBlockEntity kiosk ? kiosk : null;
    }

    public static boolean isLocked(BlockGetter level, BlockPos pos, BlockState state) {
        return find(level, pos, state) != null;
    }

    public static boolean isLockedFor(Player player, BlockGetter level, BlockPos pos, BlockState state) {
        KioskBlockEntity kiosk = find(level, pos, state);
        return kiosk != null && !kiosk.isManagedBy(player);
    }
}
