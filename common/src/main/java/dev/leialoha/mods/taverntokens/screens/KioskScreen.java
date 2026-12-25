package dev.leialoha.mods.taverntokens.screens;

import dev.leialoha.mods.taverntokens.kiosk.KioskMenu;
import dev.leialoha.mods.taverntokens.utils.PlatformHook;
import dev.leialoha.mods.taverntokens.wallet.Currencies;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class KioskScreen extends CoinScreen<KioskMenu> {

    private static final boolean HAS_COMPUTERS = PlatformHook.get().isModLoaded("computercraft");

    private Button buy;
    private Button setPrice;
    private Button collect;
    private Button computers;
    private Button view;
    private long shownPrice = -1;

    public KioskScreen(KioskMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 166);
    }

    @Override
    protected void init() {
        super.init();
        addCoinButtons(KioskMenu.COIN_X - 17, KioskMenu.COIN_Y - 1);
        amount = addAmountBox(62, 32, 62);
        setPrice = addButton(Component.translatable("screen.taverntokens.wallet_kiosk.set"), 128, 31, 40, 20, () -> pressWithAmount(KioskMenu.SET_PRICE));
        collect = addButton(Component.translatable("screen.taverntokens.wallet_kiosk.collect"), 108, 56, 60, 18, () -> press(KioskMenu.COLLECT));
        computers = addButton(computerState(), 8, 112, 160, 20, () -> press(KioskMenu.TOGGLE_COMPUTERS));
        buy = addButton(Component.translatable("screen.taverntokens.wallet_kiosk.buy"), 48, 92, 80, 20, () -> press(KioskMenu.BUY));
        view = addButton(viewName(), 8, 136, 160, 20, () -> menu.setManaging(!menu.isManaging()));
        updateWidgets();
    }

    @Override
    protected void updateWidgets() {
        if (view == null) return;
        boolean managing = menu.isManaging();
        if (menu.price() != shownPrice) {
            shownPrice = menu.price();
            amount.setValue(String.valueOf(shownPrice));
        }
        show(amount, managing);
        show(previous, managing);
        show(next, managing);
        show(setPrice, managing);
        show(collect, managing);
        collect.active = menu.stored(0) > 0;
        show(computers, managing && HAS_COMPUTERS);
        computers.setMessage(computerState());
        show(buy, !managing);
        buy.active = menu.price() > 0 && menu.balance() >= menu.price();
        show(view, menu.canManage());
        view.setMessage(viewName());
    }

    private Component computerState() {
        return Component.translatable("screen.taverntokens.wallet_kiosk.computers",
            menu.areComputersAllowed() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    private Component viewName() {
        return Component.translatable("screen.taverntokens.wallet_kiosk." + (menu.isManaging() ? "shop" : "manage"));
    }

    @Override
    protected void drawContents(GuiGraphics graphics) {
        if (menu.isManaging()) drawManagement(graphics);
        else drawShop(graphics);
    }

    private void drawManagement(GuiGraphics graphics) {
        drawSlot(graphics, KioskMenu.COIN_X, KioskMenu.COIN_Y);
        graphics.drawString(font, Component.translatable("screen.taverntokens.wallet_kiosk.price"), leftPos + 9, topPos + 21, WHITE);
        graphics.drawString(font, Component.translatable("screen.taverntokens.wallet_kiosk.stored"), leftPos + 9, topPos + 61, WHITE);
        for (int index = 0; index < KioskMenu.STORED_SHOWN; index++) {
            int x = KioskMenu.STORED_X + index * KioskMenu.STORED_SPACING;
            drawSlot(graphics, x, KioskMenu.STORED_Y);
            if (menu.stored(index) > 0)
                drawCentered(graphics, Component.literal(Currencies.shorten(menu.stored(index))), x + 8, KioskMenu.STORED_Y + 20, GOLD);
        }
    }

    private void drawShop(GuiGraphics graphics) {
        drawSlot(graphics, KioskMenu.PRICE_X, KioskMenu.PRICE_Y);
        ItemStack coin = menu.getSlot(KioskMenu.PRICE_SLOT).getItem();
        if (menu.price() <= 0 || coin.isEmpty()) {
            drawCentered(graphics, Component.translatable("screen.taverntokens.wallet_kiosk.closed"), 88, 60, WHITE);
            return;
        }
        drawCentered(graphics, Component.translatable("screen.taverntokens.wallet_kiosk.costs", Currencies.format(menu.price()), coin.getHoverName()), 88, 58, GOLD);
        drawCentered(graphics, Component.translatable("screen.taverntokens.in_wallet", Currencies.format(menu.balance())), 88, 74, WHITE);
    }
}
