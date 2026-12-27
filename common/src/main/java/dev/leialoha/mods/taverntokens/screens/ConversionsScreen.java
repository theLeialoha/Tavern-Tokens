package dev.leialoha.mods.taverntokens.screens;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import dev.leialoha.mods.taverntokens.wallet.CoinConversion;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ConversionsScreen extends Screen {

    private static final int TOP = 24;
    private static final int ROW = 22;
    private static final int GAP = 4;
    private static final int MAX_WIDTH = 360;
    private static final int COUNT_WIDTH = 42;
    private static final int SMALL_WIDTH = 24;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF5555;

    private final Screen parent;
    private final Consumer<String> save;
    private final List<Row> rows = new ArrayList<>();
    private int page;
    private Button done;

    public ConversionsScreen(Screen parent, String conversions, Consumer<String> save) {
        super(Component.translatable("cloth_config.taverntokens.coin_conversions"));
        this.parent = parent;
        this.save = save;
        CoinConversion.split(conversions).forEach(entry -> rows.add(Row.of(entry)));
    }

    @Override
    protected void init() {
        page = Math.max(0, Math.min(page, pages() - 1));
        int perPage = rowsPerPage();
        int y = TOP;
        for (Row row : rows.subList(page * perPage, Math.min(rows.size(), (page + 1) * perPage))) {
            addRow(row, y);
            y += ROW;
        }

        int bottom = height - 24;
        addRenderableWidget(Button.builder(Component.translatable("cloth_config.taverntokens.coin_conversions.add"), button -> {
            rows.add(new Row());
            page = pages() - 1;
            rebuildWidgets();
        }).bounds(width / 2 - 154, bottom, 100, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose()).bounds(width / 2 - 50, bottom, 100, 20).build());
        done = addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            save.accept(String.join(CoinConversion.SEPARATOR, rows.stream().map(Row::toString).toList()));
            onClose();
        }).bounds(width / 2 + 54, bottom, 100, 20).build());
        if (pages() > 1) {
            addRenderableWidget(Button.builder(Component.literal("<"), button -> turn(-1)).bounds(width / 2 - 60, bottom - 24, 20, 20).build());
            addRenderableWidget(Button.builder(Component.literal(">"), button -> turn(1)).bounds(width / 2 + 40, bottom - 24, 20, 20).build());
        }
        updateDone();
    }

    private void addRow(Row row, int y) {
        int whole = Math.min(MAX_WIDTH, width - 16);
        int coinWidth = (whole - 2 * COUNT_WIDTH - 2 * SMALL_WIDTH - 5 * GAP) / 2;
        int x = (width - whole) / 2;
        List<EditBox> boxes = new ArrayList<>();
        Runnable check = () -> {
            boxes.forEach(box -> box.setTextColor(CoinConversion.isValid(row.toString()) ? WHITE : RED));
            updateDone();
        };

        boxes.add(addBox("count", x, y, COUNT_WIDTH, row.fromCount, value -> row.fromCount = value, check));
        x += COUNT_WIDTH + GAP;
        boxes.add(addBox("coin", x, y, coinWidth, row.from, value -> row.from = value, check));
        x += coinWidth + GAP;
        addRenderableWidget(Button.builder(Component.literal(row.arrow), button -> {
            row.arrow = row.arrow.equals(CoinConversion.BOTH_WAYS) ? CoinConversion.ONE_WAY : CoinConversion.BOTH_WAYS;
            button.setMessage(Component.literal(row.arrow));
        }).tooltip(Tooltip.create(Component.translatable("cloth_config.taverntokens.coin_conversions.direction"))).bounds(x, y, SMALL_WIDTH, 20).build());
        x += SMALL_WIDTH + GAP;
        boxes.add(addBox("count", x, y, COUNT_WIDTH, row.toCount, value -> row.toCount = value, check));
        x += COUNT_WIDTH + GAP;
        boxes.add(addBox("coin", x, y, coinWidth, row.to, value -> row.to = value, check));
        x += coinWidth + GAP;
        addRenderableWidget(Button.builder(Component.literal("x"), button -> {
            rows.remove(row);
            rebuildWidgets();
        }).tooltip(Tooltip.create(Component.translatable("cloth_config.taverntokens.coin_conversions.remove"))).bounds(x, y, SMALL_WIDTH, 20).build());
        check.run();
    }

    private EditBox addBox(String name, int x, int y, int boxWidth, String value, Consumer<String> change, Runnable check) {
        EditBox box = new EditBox(font, x + 1, y + 1, boxWidth - 2, 18, Component.translatable("cloth_config.taverntokens.coin_conversions." + name));
        box.setMaxLength(name.equals("count") ? 18 : 128);
        box.setValue(value);
        box.setTooltip(Tooltip.create(box.getMessage()));
        box.setResponder(typed -> {
            change.accept(typed.trim());
            check.run();
        });
        return addRenderableWidget(box);
    }

    private void updateDone() {
        if (done != null) done.active = rows.stream().allMatch(row -> CoinConversion.isValid(row.toString()));
    }

    private void turn(int steps) {
        page = Math.floorMod(page + steps, pages());
        rebuildWidgets();
    }

    private int rowsPerPage() {
        return Math.max(1, (height - TOP - 50) / ROW);
    }

    private int pages() {
        return Math.max(1, (rows.size() + rowsPerPage() - 1) / rowsPerPage());
    }

    @Override
    //? if >=26.4 {
    /*public void extractRenderState(GuiGraphics graphics) {
        super.extractRenderState(graphics);
    *///?} elif >=26.1 {
    /*public void extractRenderState(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    *///?} elif >=1.21 {
    /*public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
    *///?} else {
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    //?}
        graphics.drawCenteredString(font, title, width / 2, 8, WHITE);
        if (rows.isEmpty())
            graphics.drawCenteredString(font, Component.translatable("cloth_config.taverntokens.coin_conversions.empty"), width / 2, height / 2 - 4, WHITE);
        if (pages() > 1) graphics.drawCenteredString(font, Component.literal(page + 1 + " / " + pages()), width / 2, height - 42, WHITE);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    private static final class Row {

        private String fromCount = "1";
        private String from = "";
        private String arrow = CoinConversion.BOTH_WAYS;
        private String toCount = "1";
        private String to = "";

        private static Row of(String entry) {
            Row row = new Row();
            boolean bothWays = entry.contains(CoinConversion.BOTH_WAYS);
            row.arrow = bothWays ? CoinConversion.BOTH_WAYS : CoinConversion.ONE_WAY;
            String[] sides = entry.split(row.arrow, 2);
            String[] left = sides[0].trim().split(" +", 2);
            String[] right = sides.length < 2 ? new String[] {""} : sides[1].trim().split(" +", 2);
            row.fromCount = left[0];
            row.from = left.length < 2 ? "" : CoinConversion.shortId(left[1]);
            row.toCount = right[0];
            row.to = right.length < 2 ? "" : CoinConversion.shortId(right[1]);
            return row;
        }

        @Override
        public String toString() {
            return fromCount + " " + from + " " + arrow + " " + toCount + " " + to;
        }
    }
}
