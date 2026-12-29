package dev.leialoha.mods.taverntokens.screens;

//? if >=26.4
//import java.util.Optional;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.renderer.GuiTextures;
import dev.leialoha.mods.taverntokens.wallet.CoinMenu;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
//? if >=26.4
//import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//? if >=26.4
//import net.minecraft.client.gui.components.inventory.SlotGroup;
//? if >=26.1
//import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public abstract class CoinScreen<T extends CoinMenu> extends AbstractContainerScreen<T> {

    protected static final int WHITE = 0xFFFFFFFF;
    protected static final int GOLD = 0xFFF6CD5C;
    private static final ResourceLocation TEXTURE = TavernTokens.id("textures/gui/coin_panel.png");
    protected static final int WIDTH = 176;
    private static final int TEXTURE_HEIGHT = 166;
    private static final int BOTTOM_EDGE = 8;

    private final int sideWidth;
    protected EditBox amount;

    protected CoinScreen(T menu, Inventory inventory, Component title, int height) {
        this(menu, inventory, title, height, 0);
    }

    protected CoinScreen(T menu, Inventory inventory, Component title, int height, int sideWidth) {
        //? if >=26.1 {
        /*super(menu, inventory, title, sideWidth + WIDTH, height);
        *///?} else {
        super(menu, inventory, title);
        imageWidth = sideWidth + WIDTH;
        imageHeight = height;
        //?}
        this.sideWidth = sideWidth;
    }

    protected abstract void updateWidgets();

    protected abstract void drawContents(GuiGraphics graphics);

    protected final EditBox addAmountBox(int x, int y, int width) {
        String typed = amount == null ? "" : amount.getValue();
        EditBox box = new EditBox(font, leftPos + x, topPos + y, width, 18, Component.translatable(TavernTokens.getTranslationKey("screen", "amount")));
        box.setMaxLength(19);
        box.setValue(typed);
        box.setResponder(value -> {
            String digits = value.replaceAll("[^0-9]", "");
            if (!digits.equals(value)) box.setValue(digits);
            updateWidgets();
        });
        return addRenderableWidget(box);
    }

    protected final Button addButton(Component label, int x, int y, int width, int height, Runnable action) {
        return addRenderableWidget(Button.builder(label, button -> {
            action.run();
            updateWidgets();
        }).bounds(leftPos + x, topPos + y, width, height).build());
    }

    protected final Button addCoinButton(int x, int y, int button) {
        return addButton(Component.empty(), x - 3, y - 3, 22, 22, () -> press(button));
    }

    protected final Button[] addChoices(int top, int firstButton, Runnable afterChoosing) {
        Button[] choices = new Button[CoinMenu.CHOICES];
        for (int index = 0; index < choices.length; index++) {
            int button = firstButton + index;
            choices[index] = addButton(Component.empty(), CoinMenu.gridX(index) - 1, CoinMenu.gridY(top, index) - 1, CoinMenu.SLOT_SIZE, CoinMenu.SLOT_SIZE, () -> {
                press(button);
                afterChoosing.run();
            });
        }
        return choices;
    }

    protected static void show(AbstractWidget widget, boolean visible) {
        //? if >=26.4 {
        /*widget.setVisible(visible);
        *///?} else {
        widget.visible = visible;
        //?}
    }

    protected final void press(int button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
    }

    protected final void pressWithAmount(int button) {
        press(CoinMenu.CLEAR_AMOUNT);
        String.valueOf(typedAmount()).chars().forEach(digit -> press(digit - '0'));
        press(button);
    }

    protected final long typedAmount() {
        if (amount.getValue().isEmpty()) return 0;
        try {
            return Long.parseLong(amount.getValue());
        } catch (NumberFormatException e) {
            return Long.MAX_VALUE;
        }
    }

    protected final void drawSlot(GuiGraphics graphics, int x, int y) {
        GuiTextures.draw(graphics, TEXTURE, leftPos + x - 1, topPos + y - 1, 176, 0, 18, 18, 256, 256);
    }

    protected final void drawCentered(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawCenteredString(font, text, leftPos + x, topPos + y, color);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateWidgets();
    }

    //? if >=26.4 {
    /*@Override
    public Optional<GuiEventListener> getChildAt(double x, double y) {
        for (GuiEventListener child : children()) {
            if (!(child instanceof SlotGroup) && child.isMouseOver(x, y)) return Optional.of(child);
        }
        return super.getChildAt(x, y);
    }
    *///?}

    private boolean isTyping() {
        return amount.isActive() && amount.isFocused();
    }

    @Override
    //? if >=26.1 {
    /*public boolean keyPressed(KeyEvent event) {
        if (!isTyping() || event.key() == InputConstants.KEY_ESCAPE) return super.keyPressed(event);
        amount.keyPressed(event);
        return true;
    }
    *///?} else {
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (!isTyping() || key == InputConstants.KEY_ESCAPE) return super.keyPressed(key, scanCode, modifiers);
        amount.keyPressed(key, scanCode, modifiers);
        return true;
    }
    //?}

    private void drawPanel(GuiGraphics graphics) {
        if (sideWidth > 0) {
            drawPart(graphics, leftPos, 0, sideWidth / 2);
            drawPart(graphics, leftPos + sideWidth / 2, WIDTH - (sideWidth - sideWidth / 2), sideWidth - sideWidth / 2);
        }
        drawPart(graphics, leftPos + sideWidth, 0, WIDTH);
        drawCentered(graphics, title, sideWidth + WIDTH / 2, 8, WHITE);
        drawContents(graphics);
    }

    private void drawPart(GuiGraphics graphics, int x, int textureX, int partWidth) {
        GuiTextures.draw(graphics, TEXTURE, x, topPos, textureX, 0, partWidth, imageHeight - BOTTOM_EDGE, 256, 256);
        GuiTextures.draw(graphics, TEXTURE, x, topPos + imageHeight - BOTTOM_EDGE, textureX, TEXTURE_HEIGHT - BOTTOM_EDGE, partWidth, BOTTOM_EDGE, 256, 256);
    }

    //? if >=26.4 {
    /*@Override
    public void extractBackground(GuiGraphics graphics) {
        super.extractBackground(graphics);
        drawPanel(graphics);
    }

    @Override
    protected void extractLabels(GuiGraphics graphics) {}
    *///?} elif >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawPanel(graphics);
    }

    @Override
    protected void extractLabels(GuiGraphics graphics, int mouseX, int mouseY) {}
    *///?} else {
    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {}

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics);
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
