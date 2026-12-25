package dev.leialoha.mods.taverntokens.screens;

import dev.leialoha.mods.taverntokens.item.BagMenu;
import dev.leialoha.mods.taverntokens.wallet.Currencies;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BagScreen extends CoinScreen<BagMenu> {

    private Button all;
    private Button fill;

    public BagScreen(BagMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 118);
    }

    @Override
    protected void init() {
        super.init();
        addCoinButtons(BagMenu.COIN_X - 17, BagMenu.COIN_Y - 1);
        amount = addAmountBox(62, 48, 70);
        all = addButton(Component.translatable("screen.taverntokens.money_bag.all"), 136, 47, 32, 20,
            () -> amount.setValue(String.valueOf(menu.available())));
        fill = addButton(Component.translatable("screen.taverntokens.money_bag.fill"), 8, 88, 160, 20, () -> {
            pressWithAmount(BagMenu.FILL);
            amount.setValue("");
        });
        updateWidgets();
    }

    @Override
    protected void updateWidgets() {
        if (fill == null) return;
        long available = menu.available();
        previous.active = available > 0;
        next.active = available > 0;
        all.active = available > 0;
        fill.active = typedAmount() > 0 && typedAmount() <= available;
    }

    @Override
    protected void drawContents(GuiGraphics graphics) {
        drawSlot(graphics, BagMenu.BAG_X, BagMenu.BAG_Y);
        drawSlot(graphics, BagMenu.COIN_X, BagMenu.COIN_Y);
        Component available = menu.available() > 0 ? Component.translatable("screen.taverntokens.in_wallet", Currencies.format(menu.available()))
            : Component.translatable("screen.taverntokens.wallet_empty");
        drawCentered(graphics, available, 88, 74, GOLD);
    }
}
