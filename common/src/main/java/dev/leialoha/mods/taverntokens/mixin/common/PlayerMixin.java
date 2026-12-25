package dev.leialoha.mods.taverntokens.mixin.common;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.item.BagItem;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.wallet.WalletInventory;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.HolderLookup;
//? if >=26.1 {
/*import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?} else {
import net.minecraft.nbt.CompoundTag;
//?}

@Mixin(Player.class)
public abstract class PlayerMixin implements PlayerWithBagInventory {

    @Unique
    public WalletInventory walletInventory = new WalletInventory();

    @Override
    public WalletInventory getWalletInventory() {
        return this.walletInventory;
    }

    @Unique
    private HolderLookup.Provider tavernTokens$registries() {
        return ((Player) (Object) this).level().registryAccess();
    }

    //? if >=26.1 {
    /*@Inject(at = @At("TAIL"), method = "addAdditionalSaveData")
    public void addAdditionalSaveData(ValueOutput output, CallbackInfo ci) {
        output.store("WalletItems", ExtraCodecs.NBT, this.walletInventory.toNbtList(tavernTokens$registries()));
    }

    @Inject(at = @At("TAIL"), method = "readAdditionalSaveData")
    public void readAdditionalSaveData(ValueInput input, CallbackInfo ci) {
        input.read("WalletItems", ExtraCodecs.NBT).ifPresent(tag -> {
            if (tag instanceof ListTag list) this.walletInventory.readNbtList(list, tavernTokens$registries());
        });
    }
    *///?} else {
    @Inject(at = @At("TAIL"), method = "addAdditionalSaveData")
    public void addAdditionalSaveData(CompoundTag nbt, CallbackInfo ci) {
        nbt.put("WalletItems", this.walletInventory.toNbtList(tavernTokens$registries()));
    }

    @Inject(at = @At("TAIL"), method = "readAdditionalSaveData")
    public void readAdditionalSaveData(CompoundTag nbt, CallbackInfo ci) {
        if (nbt.contains("WalletItems", 9)) {
            this.walletInventory.readNbtList(nbt.getList("WalletItems", 10), tavernTokens$registries());
        }
    }
    //?}

    // Drop Method for Coins on Death
    @Inject(at = @At("RETURN"), method = "dropEquipment")
    //? if >=26.1 {
    /*public void dropEquipment(ServerLevel level, CallbackInfo ci) {
    *///?} else {
    public void dropEquipment(CallbackInfo ci) {
    //?}
        TavernTokens.LOGGER.info("Coins lost send HALP");

        WalletItemStack[] drops = walletInventory.takePercent(TavernTokens.CONFIG.lossPercentage.get() / 100f);
        if (drops.length > 0 && TavernTokens.CONFIG.allowDrops.get()) {
            ItemStack bag = new ItemStack(ModItems.MONEY_BAG.get());
            BagItem.makeShadowed(bag, true);

            for (WalletItemStack drop : drops) {
                BagItem.addWalletItemStack(bag, drop, tavernTokens$registries());
            }

            //? if >=26.3 {
            /*Player player = (Player) (Object) this;
            level.addFreshEntity(player.createItemStackToDrop(bag, true, false));
            *///?} else {
            ((Player) (Object) this).drop(bag, true, false);
            //?}
        }

        if (!TavernTokens.CONFIG.allowRollover.get())
            this.walletInventory.clearContent();
    }
}
