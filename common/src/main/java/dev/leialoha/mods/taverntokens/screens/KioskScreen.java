package dev.leialoha.mods.taverntokens.screens;

import dev.leialoha.mods.taverntokens.kiosk.KioskMenu;
import dev.leialoha.mods.taverntokens.utils.PlatformHook;
import dev.leialoha.mods.taverntokens.wallet.Currencies;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class KioskScreen extends CoinScreen<KioskMenu> {

    private static final boolean HAS_COMPUTERS = PlatformHook.get().isModLoaded("computercraft");

    private Button collect;
    private Button computers;
    private long shownPrice = -1;

    public KioskScreen(KioskMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, HAS_COMPUTERS ? 140 : 116);
    }

    @Override
    protected void init() {
        super.init();
        addCoinButtons(KioskMenu.COIN_X - 17, KioskMenu.COIN_Y - 1);
        amount = addAmountBox(62, 32, 62);
        addButton(Component.translatable("screen.taverntokens.wallet_kiosk.set"), 128, 31, 40, 20, () -> pressWithAmount(KioskMenu.SET_PRICE));
        collect = addButton(Component.translatable("screen.taverntokens.wallet_kiosk.collect"), 108, 56, 60, 18, () -> press(KioskMenu.COLLECT));
        computers = addButton(computerState(), 8, 112, 160, 20, () -> press(KioskMenu.TOGGLE_COMPUTERS));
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
        show(computers, HAS_COMPUTERS);
        computers.setMessage(computerState());
    }

    private Component computerState() {
        return Component.translatable("screen.taverntokens.wallet_kiosk.computers",
            menu.areComputersAllowed() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    @Override
    protected void drawContents(GuiGraphics graphics) {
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
}
