package dev.leialoha.mods.taverntokens.screens;

import java.text.DecimalFormat;

import dev.leialoha.mods.taverntokens.networking.PacketHandler;
import dev.leialoha.mods.taverntokens.wallet.CoinExchange;
import dev.leialoha.mods.taverntokens.wallet.Currencies;
import dev.leialoha.mods.taverntokens.wallet.ExchangeMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ExchangeScreen extends CoinScreen<ExchangeMenu> {

    private static final int PANEL_X = ExchangeMenu.LIST_WIDTH;
    private static final int SCROLL_X = ExchangeMenu.ROW_X + ExchangeMenu.ROW_WIDTH + 1;
    private static final int LIST_BOTTOM = ExchangeMenu.ROW_Y + ExchangeMenu.ROWS * ExchangeMenu.ROW_HEIGHT;

    private static final int TAB_HEIGHT = 20;

    private static final DecimalFormat PERCENT = new DecimalFormat("0.##");

    private final Button[] rows = new Button[ExchangeMenu.ROWS];
    private Button up;
    private Button down;
    private Button exchangesTab;
    private Button backTab;
    private Button all;
    private Button exchange;

    public ExchangeScreen(ExchangeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 147, ExchangeMenu.LIST_WIDTH);
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new WalletButton(leftPos + PANEL_X + 7, topPos + 7, WalletButton.BACK, PacketHandler::requestWallet));
        for (int row = 0; row < rows.length; row++) {
            int button = ExchangeMenu.SELECT + row;
            rows[row] = addButton(Component.empty(), ExchangeMenu.ROW_X, ExchangeMenu.ROW_Y + row * ExchangeMenu.ROW_HEIGHT, ExchangeMenu.ROW_WIDTH,
                ExchangeMenu.ROW_HEIGHT, () -> {
                    press(button);
                    amount.setValue("");
                });
        }
        up = addButton(Component.literal("^"), SCROLL_X, ExchangeMenu.ROW_Y, 12, 20, () -> press(ExchangeMenu.SCROLL_UP));
        down = addButton(Component.literal("v"), SCROLL_X, LIST_BOTTOM - 20, 12, 20, () -> press(ExchangeMenu.SCROLL_DOWN));
        exchangesTab = addTab("screen.taverntokens.exchange.tab", 0, 58, ExchangeMenu.SHOW_EXCHANGES);
        backTab = addTab("screen.taverntokens.exchange.tab_back", 59, 86, ExchangeMenu.SHOW_BACK);
        amount = addAmountBox(PANEL_X + 10, 74, 118);
        all = addButton(Component.translatable("screen.taverntokens.money_bag.all"), PANEL_X + 134, 73, 34, 20,
            () -> amount.setValue(String.valueOf(times(menu.available()) * menu.price())));
        exchange = addButton(Component.translatable("screen.taverntokens.exchange.confirm"), PANEL_X + 8, 117, 160, 20, () -> {
            pressWithAmount(ExchangeMenu.EXCHANGE);
            amount.setValue("");
        });
        updateWidgets();
    }

    private Button addTab(String label, int x, int width, int button) {
        return addButton(Component.translatable(label), x, -TAB_HEIGHT, width, TAB_HEIGHT, () -> {
            press(button);
            amount.setValue("");
        });
    }

    private long times(long amount) {
        return CoinExchange.times(amount, menu.price(), menu.reward());
    }

    private long received(long amount) {
        return CoinExchange.received(times(amount), menu.reward(), menu.reduction());
    }

    private static String shorten(long amount) {
        return amount < 1000 ? String.valueOf(amount) : Currencies.shorten(amount);
    }

    @Override
    //? if >=1.21 {
    /*public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scroll) {
        return scrollList(mouseX, scroll) || super.mouseScrolled(mouseX, mouseY, scrollX, scroll);
    *///?} else {
    public boolean mouseScrolled(double mouseX, double mouseY, double scroll) {
        return scrollList(mouseX, scroll) || super.mouseScrolled(mouseX, mouseY, scroll);
    //?}
    }

    private boolean scrollList(double mouseX, double scroll) {
        if (mouseX < leftPos || mouseX >= leftPos + PANEL_X) return false;
        if (scroll > 0 && menu.canScrollUp()) press(ExchangeMenu.SCROLL_UP);
        else if (scroll < 0 && menu.canScrollDown()) press(ExchangeMenu.SCROLL_DOWN);
        return true;
    }

    @Override
    protected void updateWidgets() {
        if (exchange == null) return;
        for (int row = 0; row < rows.length; row++) {
            show(rows[row], menu.price(row) > 0);
            rows[row].active = !menu.isSelected(row);
            rows[row].setMessage(Component.literal(shorten(menu.price(row)) + " -> " + shorten(menu.reward(row))));
        }
        show(up, menu.canScrollUp() || menu.canScrollDown());
        show(down, menu.canScrollUp() || menu.canScrollDown());
        up.active = menu.canScrollUp();
        down.active = menu.canScrollDown();
        show(backTab, menu.canShowBack());
        exchangesTab.active = menu.isShowingBack();
        backTab.active = !menu.isShowingBack();
        all.active = received(menu.available()) > 0;
        exchange.active = received(typedAmount()) > 0 && typedAmount() <= menu.available();
    }

    @Override
    protected void drawContents(GuiGraphics graphics) {
        drawCentered(graphics, Component.translatable("screen.taverntokens.exchange.list"), PANEL_X / 2, 8, WHITE);
        drawSlot(graphics, ExchangeMenu.FROM_X, ExchangeMenu.COIN_Y);
        drawSlot(graphics, ExchangeMenu.TO_X, ExchangeMenu.COIN_Y);
        drawCentered(graphics, Component.literal("->"), PANEL_X + 88, ExchangeMenu.COIN_Y + 4, WHITE);
        if (menu.price() <= 0) {
            drawCentered(graphics, Component.translatable("screen.taverntokens.exchange.none"), PANEL_X + 88, 60, GOLD);
            return;
        }
        drawCentered(graphics, Component.literal(Currencies.format(menu.price())), ExchangeMenu.FROM_X + 8, 45, WHITE);
        drawCentered(graphics, Component.literal(Currencies.format(menu.reward())), ExchangeMenu.TO_X + 8, 45, WHITE);
        drawCentered(graphics, Component.translatable("screen.taverntokens.in_wallet", Currencies.format(menu.available())), PANEL_X + 88, 60, GOLD);
        if (menu.reduction() > 0)
            drawCentered(graphics, Component.translatable("screen.taverntokens.exchange.reduction", PERCENT.format(menu.reduction() / 100.0)), PANEL_X + 88, 45, GOLD);
        long received = received(typedAmount());
        if (received > 0)
            drawCentered(graphics, Component.translatable("screen.taverntokens.exchange.result", Currencies.format(times(typedAmount()) * menu.price()),
                Currencies.format(received)), PANEL_X + 88, 101, WHITE);
        else if (typedAmount() > 0)
            drawCentered(graphics, Component.translatable("screen.taverntokens.exchange.at_least",
                Currencies.format(CoinExchange.minimum(menu.price(), menu.reward(), menu.reduction()))), PANEL_X + 88, 101, WHITE);
    }
}
