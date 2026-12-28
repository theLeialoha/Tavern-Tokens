package dev.leialoha.mods.taverntokens.mixin.common;

import dev.leialoha.mods.taverntokens.kiosk.KioskLock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {

    @Inject(method = "getDestroyProgress", at = @At("HEAD"), cancellable = true)
    private void tavernTokens$keepLockedDispensers(Player player, BlockGetter level, BlockPos pos, CallbackInfoReturnable<Float> info) {
        if (KioskLock.isLockedFor(player, level, pos, (BlockState) (Object) this)) info.setReturnValue(0F);
    }
}
