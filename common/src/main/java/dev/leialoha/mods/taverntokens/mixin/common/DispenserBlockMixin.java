package dev.leialoha.mods.taverntokens.mixin.common;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.leialoha.mods.taverntokens.kiosk.KioskBlock;
import dev.leialoha.mods.taverntokens.kiosk.KioskBlockEntity;
import dev.leialoha.mods.taverntokens.kiosk.KioskLock;
import dev.leialoha.mods.taverntokens.utils.Players;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
//? if <1.21
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

@Mixin(DispenserBlock.class)
public abstract class DispenserBlockMixin {

    //? if >=1.21 {
    /*@Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void tavernTokens$keepClosed(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> info) {
    *///?} else {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void tavernTokens$keepClosed(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> info) {
    //?}
        if (level.isClientSide() || !KioskLock.isLockedFor(player, level, pos, state)) return;
        Players.notify(player, Component.translatable("block.taverntokens.wallet_kiosk.locked"));
        info.setReturnValue(InteractionResult.CONSUME);
    }

    @WrapOperation(method = "neighborChanged", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;hasNeighborSignal(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean tavernTokens$onlyFollowTheKiosk(Level level, BlockPos checked, Operation<Boolean> original,
            @Local(argsOnly = true, ordinal = 0) BlockPos pos, @Local(argsOnly = true, ordinal = 0) BlockState state) {
        KioskBlockEntity kiosk = KioskLock.find(level, pos, state);
        return kiosk == null ? original.call(level, checked) : kiosk.getBlockState().getValue(KioskBlock.POWERED);
    }
}
