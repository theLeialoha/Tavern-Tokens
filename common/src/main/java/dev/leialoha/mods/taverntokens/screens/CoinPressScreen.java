package dev.leialoha.mods.taverntokens.screens;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.press.CoinPressBlock;
import dev.leialoha.mods.taverntokens.press.CoinPressMenu;
import dev.leialoha.mods.taverntokens.renderer.GuiTextures;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//? if >=26.1
//import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class CoinPressScreen extends AbstractContainerScreen<CoinPressMenu> {

    private static final ResourceLocation TEXTURE = TavernTokens.id("textures/gui/coin_press.png");
    private static final ResourceLocation ARM_TEXTURE = TavernTokens.id("textures/gui/coin_press_arm.png");

    private static final int PIVOT_X = 110;
    private static final int PIVOT_Y = 35;
    private static final int ARM_LENGTH = 27;
    private static final double ARM_SWING = Math.toRadians(50);
    private static final double ARM_THICKNESS = 6;
    private static final int ARM_FRAMES = 14;
    private static final int ARM_FRAMES_PER_ROW = 7;
    private static final int ARM_FRAME_WIDTH = 36;
    private static final int ARM_FRAME_HEIGHT = 64;

    private static final int RAM_X = 77;
    private static final int RAM_Y = 18;
    private static final int RAM_TRAVEL = 14;

    private static final double PULL_DISTANCE = 2 * ARM_LENGTH * Math.sin(ARM_SWING);
    private static final double STUCK_AT = 0.2;
    private static final double RETURN_NANOS = 250_000_000;

    private double pulled;
    private double grabbedAt;
    private boolean grabbed;
    private boolean pressed;
    private long lastFrame = System.nanoTime();
    private int sentArm;

    public CoinPressScreen(CoinPressMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    public double armX() {
        return leftPos + PIVOT_X + ARM_LENGTH * Math.cos(armAngle());
    }

    public double armY() {
        return topPos + PIVOT_Y + ARM_LENGTH * Math.sin(armAngle());
    }

    private double armAngle() {
        return (2 * pulled - 1) * ARM_SWING;
    }

    private boolean isOverArm(double mouseX, double mouseY) {
        double x = mouseX - leftPos - PIVOT_X;
        double y = mouseY - topPos - PIVOT_Y;
        double along = Math.max(0, Math.min(ARM_LENGTH, x * Math.cos(armAngle()) + y * Math.sin(armAngle())));
        return Math.hypot(x - along * Math.cos(armAngle()), y - along * Math.sin(armAngle())) <= ARM_THICKNESS;
    }

    private boolean grab(double mouseX, double mouseY, int button) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT || !menu.getCarried().isEmpty() || !isOverArm(mouseX, mouseY)) return false;
        grabbed = true;
        grabbedAt = mouseY - pulled * PULL_DISTANCE;
        return true;
    }

    private void pull(double mouseY) {
        double limit = menu.isReady() || pressed ? 1 : STUCK_AT;
        moveArm(Math.max(0, Math.min(Math.max(limit, pulled), (mouseY - grabbedAt) / PULL_DISTANCE)));
    }

    private void moveArm(double position) {
        pulled = position;
        if (pulled >= 1) pressed = true;
        int arm = (int) (pulled * CoinPressBlock.ARM_DOWN);
        if (arm == 0) pressed = false;
        if (arm == sentArm) return;
        sentArm = arm;
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, arm);
    }

    private void drawBackground(GuiGraphics graphics, int mouseX, int mouseY) {
        long now = System.nanoTime();
        if (!grabbed && pulled > 0) moveArm(Math.max(0, pulled - (now - lastFrame) / RETURN_NANOS));
        lastFrame = now;

        GuiTextures.draw(graphics, TEXTURE, leftPos, topPos, 0, 0, 175, 173, 256, 256);
        int ram = (int) Math.round(pulled * RAM_TRAVEL);
        GuiTextures.draw(graphics, TEXTURE, leftPos + RAM_X, topPos + RAM_Y, 176, RAM_TRAVEL - ram, 22, 24 + ram, 256, 256);

        int frame = (int) Math.round(pulled * (ARM_FRAMES - 1)) + (grabbed || isOverArm(mouseX, mouseY) ? ARM_FRAMES : 0);
        GuiTextures.draw(graphics, ARM_TEXTURE, leftPos + PIVOT_X - 4, topPos + PIVOT_Y - ARM_FRAME_HEIGHT / 2,
            frame % ARM_FRAMES_PER_ROW * ARM_FRAME_WIDTH, frame / ARM_FRAMES_PER_ROW * ARM_FRAME_HEIGHT, ARM_FRAME_WIDTH, ARM_FRAME_HEIGHT, 256, 256);
    }

    //? if >=26.1 {
    /*@Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return grab(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double movedX, double movedY) {
        if (!grabbed) return super.mouseDragged(event, movedX, movedY);
        pull(event.y());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (!grabbed) return super.mouseReleased(event);
        grabbed = false;
        return true;
    }
    *///?} else {
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return grab(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double movedX, double movedY) {
        if (!grabbed) return super.mouseDragged(mouseX, mouseY, button, movedX, movedY);
        pull(mouseY);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!grabbed) return super.mouseReleased(mouseX, mouseY, button);
        grabbed = false;
        return true;
    }
    //?}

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
