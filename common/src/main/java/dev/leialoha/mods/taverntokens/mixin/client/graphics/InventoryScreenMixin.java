package dev.leialoha.mods.taverntokens.mixin.client.graphics;

//? if >=26.4
//import java.util.Collections;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
//? if <26.4 {
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

import dev.leialoha.mods.taverntokens.networking.PacketHandler;
import dev.leialoha.mods.taverntokens.screens.WalletButton;

//? if >=26.4 {
/*import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
*///?} else {
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//?}
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;

@Mixin(InventoryScreen.class)
//? if >=26.4 {
/*public abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> {

    public InventoryScreenMixin(Player player, RecipeBookComponent<?> recipeBook) {
        super(player.inventoryMenu, recipeBook, player.getInventory(), Component.translatable("container.crafting"));
    }

    @Override
    protected void init() {
        super.init();
        tavernTokens$addWalletButton();
        Collections.rotate(this.children(), 1);
    }
*///?} else {
public abstract class InventoryScreenMixin extends AbstractContainerScreen<InventoryMenu> {

    public InventoryScreenMixin(Player player) {
        super(player.inventoryMenu, player.getInventory(), Component.translatable("container.crafting"));
    }

    @Inject(at = @At("TAIL"), method = "init")
    private void init(CallbackInfo ci) {
        tavernTokens$addWalletButton();
    }
//?}

    @Unique
    private void tavernTokens$addWalletButton() {
        int offsetChance = Math.floorDiv((int) Math.ceil(Math.random() * 100), 100) * 10;
        this.addRenderableWidget(new WalletButton(this.leftPos + 27, this.height / 2 - 16, offsetChance, PacketHandler::requestWallet));
    }
}
