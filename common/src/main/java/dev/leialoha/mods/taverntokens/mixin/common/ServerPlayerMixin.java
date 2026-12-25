package dev.leialoha.mods.taverntokens.mixin.common;

import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerSynchronizer;

//? if >=1.21 {
/*import dev.leialoha.mods.taverntokens.networking.WalletSynchronizer;

import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?} else {
import dev.leialoha.mods.taverntokens.networking.PacketHandler;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;
import dev.leialoha.mods.taverntokens.wallet.WalletSlot;
import dev.leialoha.mods.taverntokens.wallet.WalletContainerMenu;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.core.NonNullList;
//?}

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends PlayerMixin {

    @Inject(method = "restoreFrom", at = @At("RETURN"))
    public void onRespawn(ServerPlayer oldPlayer, boolean alive, CallbackInfo ci) {
        this.walletInventory.copy(((PlayerWithBagInventory) oldPlayer).getWalletInventory());
    }

    //? if >=1.21 {
    /*@ModifyArg(method = "initMenu", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;setSynchronizer(Lnet/minecraft/world/inventory/ContainerSynchronizer;)V"))
    private ContainerSynchronizer initMenu$sendWalletSlots(ContainerSynchronizer original) {
        return new WalletSynchronizer((ServerPlayer) (Object) this, original);
    }
    *///?} else {
    @Inject(method = "initMenu", at = @At("INVOKE"), cancellable = true)
    public void initMenu(AbstractContainerMenu menu, CallbackInfo ci) {
        if (menu instanceof WalletContainerMenu) {
            ServerPlayer that = (ServerPlayer) (Object) this;

            menu.setSynchronizer(new ContainerSynchronizer() {
                @Override
                public void sendInitialData(AbstractContainerMenu menu, NonNullList<ItemStack> stacks,
                        ItemStack cursorStack,
                        int[] properties) {
                    that.connection.send(
                            new ClientboundContainerSetContentPacket(menu.containerId, menu.incrementStateId(), stacks,
                                    cursorStack));
                    for (int i = 0; i < properties.length; ++i) {
                        this.sendPropertyUpdate(menu, i, properties[i]);
                    }
                }

                @Override
                public void sendSlotChange(AbstractContainerMenu menu, int slot, ItemStack stack) {
                    if (menu.getSlot(slot) instanceof WalletSlot walletSlot) {
                        WalletItemStack walletItem = (WalletItemStack) walletSlot.getItem();
                        CompoundTag walletItemAsNBT = walletItem.write(that.level().registryAccess());
                        PacketHandler.updateWalletSlot(that, slot, walletItemAsNBT);
                    } else if (stack instanceof WalletItemStack walletItem) {
                        CompoundTag walletItemAsNBT = walletItem.write(that.level().registryAccess());
                        PacketHandler.updateWalletSlot(that, slot, walletItemAsNBT);
                    } else {
                        that.connection.send(new ClientboundContainerSetSlotPacket(menu.containerId,
                                menu.incrementStateId(), slot, stack));
                    }
                }

                @Override
                public void sendCarriedChange(AbstractContainerMenu menu, ItemStack stack) {
                    that.connection.send(new ClientboundContainerSetSlotPacket(-1, menu.incrementStateId(), -1, stack));
                }

                @Override
                public void sendDataChange(AbstractContainerMenu menu, int property, int value) {
                    this.sendPropertyUpdate(menu, property, value);
                }

                private void sendPropertyUpdate(AbstractContainerMenu menu, int property, int value) {
                    that.connection.send(new ClientboundContainerSetDataPacket(menu.containerId, property, value));
                }
            });

            ci.cancel();
        }
    }
    //?}

}
