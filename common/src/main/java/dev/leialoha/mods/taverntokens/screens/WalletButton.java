package dev.leialoha.mods.taverntokens.screens;

import dev.leialoha.mods.taverntokens.TavernTokens;
//? if >=1.21
//import dev.leialoha.mods.taverntokens.renderer.GuiTextures;

//? if >=1.21 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
*///?} else {
import net.minecraft.client.gui.components.ImageButton;
//?}
import net.minecraft.resources.ResourceLocation;

//? if >=1.21 {
/*public class WalletButton extends Button {
*///?} else {
public class WalletButton extends ImageButton {
//?}

    private static final ResourceLocation TEXTURE = TavernTokens.id("textures/gui/wallet.png");

    public static final int BACK = 20;
    public static final int EXCHANGE = 30;

    //? if >=1.21 {
    /*private final int textureX;

    public WalletButton(int x, int y, int textureX, Runnable action) {
        super(x, y, 10, 10, CommonComponents.EMPTY, button -> action.run(), DEFAULT_NARRATION);
        this.textureX = textureX;
    }

    private void draw(GuiGraphics graphics) {
        GuiTextures.draw(graphics, TEXTURE, getX(), getY(), textureX, isHoveredOrFocused() ? 10 : 0, 10, 10, 40, 20);
    }

    @Override
    //? if >=26.4 {
    /^protected void extractContents(GuiGraphics graphics) {
    ^///?} elif >=26.1 {
    /^protected void extractContents(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    ^///?} else {
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    //?}
        draw(graphics);
    }
    *///?} else {
    public WalletButton(int x, int y, int textureX, Runnable action) {
        super(x, y, 10, 10, textureX, 0, 10, TEXTURE, 40, 20, button -> action.run());
    }
    //?}
}
