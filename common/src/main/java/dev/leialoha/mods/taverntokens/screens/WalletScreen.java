package dev.leialoha.mods.taverntokens.screens;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.renderer.GuiTextures;
import dev.leialoha.mods.taverntokens.wallet.WalletContainerMenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
//? if >=26.4
//import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class WalletScreen extends AbstractContainerScreen<WalletContainerMenu> {

    private static final ResourceLocation WALLET_GUI = TavernTokens.id("textures/gui/wallet_inventory.png");

    private WalletButton exchange;

    public WalletScreen(WalletContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(new WalletButton(this.leftPos + 10, this.height / 2 - 16, WalletButton.BACK, WalletScreen::openInventory));
        this.exchange = this.addRenderableWidget(new WalletButton(this.leftPos + 42, this.height / 2 - 16, WalletButton.EXCHANGE, this::openExchange));
        this.exchange.setTooltip(Tooltip.create(Component.translatable("screen.taverntokens.exchange")));
        CoinScreen.show(this.exchange, this.menu.canExchange());
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        CoinScreen.show(this.exchange, this.menu.canExchange());
    }

    private void openExchange() {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, WalletContainerMenu.OPEN_EXCHANGE);
    }

    private static void openInventory() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameMode.isServerControlledInventory()) {
            minecraft.player.sendOpenInventory();
        } else {
            minecraft.setScreen(new InventoryScreen(minecraft.player));
        }
    }

    private void drawBackground(GuiGraphics graphics, int mouseX, int mouseY) {
        int slots = this.menu.walletInventory.getContainerSize();
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        GuiTextures.draw(graphics, WALLET_GUI, x, y, 0, 0, 175, 173, 256, 256);
        for (int slot = 0; slot < slots; slot++) {
            int slotX = 61 + 18 * (slot % 6);
            int slotY = 7 + 18 * (slot / 6);
            GuiTextures.draw(graphics, WALLET_GUI, x + slotX, y + slotY, 176, 0, 18, 18, 256, 256);
        }

        //? if >=26.4 {
        /*EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics, x + 6, y + 3, x + 55, y + 73, 30.0F, 0.0625F, this.minecraft.player);
        *///?} elif >=26.1 {
        /*InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, x + 6, y + 3, x + 55, y + 73, 30, 0.0625F, mouseX, mouseY, this.minecraft.player);
        *///?} elif >=1.21 {
        /*InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x + 6, y + 3, x + 55, y + 73, 30, 0.0625F, mouseX, mouseY, this.minecraft.player);
        *///?} else {
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x + 31, y + 70, 30, x + 31 - mouseX, y + 70 - 50 - mouseY, this.minecraft.player);
        //?}
    }

    //? if >=26.4 {
    /*@Override
    public void extractBackground(GuiGraphics graphics) {
        super.extractBackground(graphics);
        drawBackground(graphics, graphics.mouseX(), graphics.mouseY());
    }

    @Override
    protected void extractLabels(GuiGraphics graphics) {}
    *///?} elif >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawBackground(graphics, mouseX, mouseY);
    }

    @Override
    protected void extractLabels(GuiGraphics graphics, int mouseX, int mouseY) {}
    *///?} else {
    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {}

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawBackground(graphics, mouseX, mouseY);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if <1.21
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
    //?}
}
