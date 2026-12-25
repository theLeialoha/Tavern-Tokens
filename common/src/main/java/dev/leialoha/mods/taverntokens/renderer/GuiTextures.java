package dev.leialoha.mods.taverntokens.renderer;

import net.minecraft.client.gui.GuiGraphics;
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
*///?} elif >=26.1 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}
import net.minecraft.resources.ResourceLocation;

public final class GuiTextures {

    private GuiTextures() {}

    public static void draw(GuiGraphics graphics, ResourceLocation texture, int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight) {
        //? if >=26.4 {
        /*graphics.blit(GuiPipeline.TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight);
        *///?} elif >=26.1 {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight);
        *///?} else {
        graphics.blit(texture, x, y, u, v, width, height, textureWidth, textureHeight);
        //?}
    }
}
