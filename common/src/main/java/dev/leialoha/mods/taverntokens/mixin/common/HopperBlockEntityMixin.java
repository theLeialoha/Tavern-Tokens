package dev.leialoha.mods.taverntokens.mixin.common;

import dev.leialoha.mods.taverntokens.kiosk.KioskLock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityMixin {

    @Inject(method = "suckInItems", at = @At("HEAD"), cancellable = true)
    private static void tavernTokens$keepLockedItems(Level level, Hopper hopper, CallbackInfoReturnable<Boolean> info) {
        BlockPos above = BlockPos.containing(hopper.getLevelX(), hopper.getLevelY() + 1, hopper.getLevelZ());
        if (KioskLock.isLocked(level, above, level.getBlockState(above))) info.setReturnValue(false);
    }
}
