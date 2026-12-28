package dev.leialoha.mods.taverntokens.screens;

import dev.leialoha.mods.taverntokens.kiosk.KioskMenu;
import dev.leialoha.mods.taverntokens.utils.PlatformHook;
import dev.leialoha.mods.taverntokens.wallet.Currencies;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
//? if >=26.1
//import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class KioskScreen extends CoinScreen<KioskMenu> {

    private static final boolean HAS_COMPUTERS = PlatformHook.get().isModLoaded("computercraft");

    private Button coin;
    private Button[] choices;
    private Button previousPage;
    private Button nextPage;
    private Button collect;
    private SignalSlider signal;
    private Button computers;
    private long shownPrice = -1;

    public KioskScreen(KioskMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, HAS_COMPUTERS ? 162 : 140);
    }

    @Override
    protected void init() {
        super.init();
        coin = addCoinButton(KioskMenu.COIN_X, KioskMenu.COIN_Y, KioskMenu.CHOOSE);
        choices = addChoices(KioskMenu.CHOICES_Y, KioskMenu.SELECT, () -> {});
        previousPage = addButton(Component.literal("<"), 134, 56, 16, 16, () -> press(KioskMenu.PREVIOUS_PAGE));
        nextPage = addButton(Component.literal(">"), 152, 56, 16, 16, () -> press(KioskMenu.NEXT_PAGE));
        amount = addAmountBox(36, 32, 86);
        addButton(Component.translatable("screen.taverntokens.wallet_kiosk.set"), 128, 31, 40, 20, () -> pressWithAmount(KioskMenu.SET_PRICE));
        collect = addButton(Component.translatable("screen.taverntokens.wallet_kiosk.collect"), 108, 56, 60, 18, () -> press(KioskMenu.COLLECT));
        signal = addRenderableWidget(new SignalSlider(leftPos + 8, topPos + 111, 160, 20, menu.signalTicks(), step -> press(KioskMenu.SET_SIGNAL + step)));
        computers = addButton(computerState(), 8, 134, 160, 20, () -> press(KioskMenu.TOGGLE_COMPUTERS));
        updateWidgets();
    }

    @Override
    protected void updateWidgets() {
        if (computers == null) return;
        if (menu.price() != shownPrice) {
            shownPrice = menu.price();
            amount.setValue(String.valueOf(shownPrice));
        }
        collect.active = menu.stored(0) > 0;
        signal.follow(menu.signalTicks());
        boolean choosing = menu.isChoosing();
        coin.active = menu.getSlot(KioskMenu.COIN_SLOT).hasItem();
        for (int index = 0; index < choices.length; index++) show(choices[index], menu.getSlot(KioskMenu.CHOICE_SLOT + index).hasItem());
        show(previousPage, choosing && menu.hasPages());
        show(nextPage, choosing && menu.hasPages());
        previousPage.active = menu.canPageBack();
        nextPage.active = menu.canPageForward();
        show(collect, !choosing);
        show(signal, !choosing);
        show(computers, HAS_COMPUTERS && !choosing);
        computers.setMessage(computerState());
    }

    private boolean isSliding() {
        return isDragging() && getFocused() == signal;
    }

    @Override
    //? if >=26.1 {
    /*public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        return isSliding() ? signal.mouseDragged(event, dragX, dragY) : super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        boolean handled = super.mouseReleased(event);
    *///?} else {
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return isSliding() ? signal.mouseDragged(mouseX, mouseY, button, dragX, dragY) : super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean handled = super.mouseReleased(mouseX, mouseY, button);
    //?}
        setDragging(false);
        return handled;
    }

    private Component computerState() {
        return Component.translatable("screen.taverntokens.wallet_kiosk.computers",
            menu.areComputersAllowed() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    @Override
    protected void drawContents(GuiGraphics graphics) {
        graphics.drawString(font, Component.translatable("screen.taverntokens.wallet_kiosk.price"), leftPos + 9, topPos + 21, WHITE);
        if (menu.isChoosing()) {
            drawCentered(graphics, Component.translatable("screen.taverntokens.choose_coin"), 88, 61, WHITE);
            return;
        }
        graphics.drawString(font, Component.translatable("screen.taverntokens.wallet_kiosk.stored"), leftPos + 9, topPos + 61, WHITE);
        for (int index = 0; index < KioskMenu.STORED_SHOWN; index++) {
            int x = KioskMenu.STORED_X + index * KioskMenu.STORED_SPACING;
            drawSlot(graphics, x, KioskMenu.STORED_Y);
            if (menu.stored(index) > 0)
                drawCentered(graphics, Component.literal(Currencies.shorten(menu.stored(index))), x + 8, KioskMenu.STORED_Y + 20, GOLD);
        }
    }
}
