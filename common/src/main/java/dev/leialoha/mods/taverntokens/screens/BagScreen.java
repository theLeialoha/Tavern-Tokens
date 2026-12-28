package dev.leialoha.mods.taverntokens.screens;

import dev.leialoha.mods.taverntokens.item.BagMenu;
import dev.leialoha.mods.taverntokens.wallet.Currencies;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BagScreen extends CoinScreen<BagMenu> {

    private Button[] choices;
    private Button coin;
    private Button all;
    private Button fill;

    public BagScreen(BagMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 160);
    }

    @Override
    protected void init() {
        super.init();
        coin = addCoinButton(BagMenu.COIN_X, BagMenu.COIN_Y, BagMenu.CHOOSE);
        choices = addChoices(BagMenu.LIST_Y, BagMenu.SELECT, () -> amount.setValue(""));
        amount = addAmountBox(36, 24, 94);
        all = addButton(Component.translatable("screen.taverntokens.money_bag.all"), 136, 23, 32, 20,
            () -> amount.setValue(String.valueOf(menu.available())));
        fill = addButton(Component.translatable("screen.taverntokens.money_bag.fill"), 8, 61, 160, 20, () -> {
            pressWithAmount(BagMenu.FILL);
            amount.setValue("");
        });
        updateWidgets();
    }

    @Override
    protected void updateWidgets() {
        if (fill == null) return;
        long available = menu.available();
        coin.active = available > 0;
        all.active = available > 0;
        fill.active = typedAmount() > 0 && typedAmount() <= available;
        for (int index = 0; index < choices.length; index++) show(choices[index], menu.isChoosing() && menu.amount(index) > 0);
    }

    @Override
    protected void drawContents(GuiGraphics graphics) {
        Component available = menu.available() > 0 ? Component.translatable("screen.taverntokens.in_wallet", Currencies.format(menu.available()))
            : Component.translatable("screen.taverntokens.wallet_empty");
        drawCentered(graphics, available, 88, 49, GOLD);
        String list = menu.isChoosing() ? "choose_coin" : menu.amount(0) > 0 ? "money_bag.contents" : "money_bag.empty";
        drawCentered(graphics, Component.translatable("screen.taverntokens." + list), 88, 86, WHITE);
        if (menu.isChoosing()) return;
        for (int index = 0; index < BagMenu.CHOICES; index++) drawSlot(graphics, BagMenu.gridX(index), BagMenu.gridY(BagMenu.LIST_Y, index));
    }
}
