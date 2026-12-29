package dev.leialoha.mods.taverntokens.screens;

import java.util.LinkedHashMap;
import java.util.Map;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.config.TavernTokensConfig;
import dev.leialoha.mods.taverntokens.wallet.CoinConversion;

import de.maxhenkel.configbuilder.entry.BooleanConfigEntry;
import de.maxhenkel.configbuilder.entry.ConfigEntry;
import de.maxhenkel.configbuilder.entry.FloatConfigEntry;
import de.maxhenkel.configbuilder.entry.LongConfigEntry;
import de.maxhenkel.configbuilder.entry.StringConfigEntry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {

    private static final int TOP = 22;
    private static final int MAX_ROW = 21;
    private static final int CONTROL_WIDTH = 120;
    private static final int MAX_WIDTH = 360;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF5555;

    private final Screen parent;
    private final Map<ConfigEntry<?>, String> names = new LinkedHashMap<>();
    private final Map<ConfigEntry<?>, String> values = new LinkedHashMap<>();
    private Button done;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("cloth_config.taverntokens.settings"));
        this.parent = parent;

        TavernTokensConfig config = TavernTokens.CONFIG;
        names.put(config.allowRollover, "allow_rollover");
        names.put(config.lossPercentage, "loss_percentage");
        names.put(config.allowDrops, "allow_drops");
        names.put(config.maxHeldAmount, "max_held_amount");
        names.put(config.maxHeldAmountNBT, "max_held_amount_nbt");
        names.put(config.allowItemsWithNBT, "allow_items_with_nbt");
        names.put(config.allowStripItemsWithNBT, "allow_strip_with_nbt");
        names.put(config.allowBypassWithNBT, "allow_bypass_with_nbt");
        names.put(config.coinPressAdminsOnly, "coin_press_admins_only");
        names.put(config.tipJarLimit, "tip_jar_limit");
        names.put(config.piggyBankLimit, "piggy_bank_limit");
        names.put(config.coinConversions, "coin_conversions");
        names.put(config.conversionReduction, "conversion_reduction");
        names.put(config.allowModExchanges, "allow_mod_exchanges");
        names.keySet().forEach(entry -> values.put(entry, String.valueOf(entry.get())));
    }

    @Override
    protected void init() {
        int y = TOP;
        for (Map.Entry<ConfigEntry<?>, String> entry : names.entrySet()) {
            AbstractWidget control = createControl(entry.getKey(), right() - CONTROL_WIDTH, y);
            control.setTooltip(Tooltip.create(Component.translatable("cloth_config.taverntokens." + entry.getValue() + ".description")));
            addRenderableWidget(control);
            y += row();
        }

        addRenderableWidget(Button.builder(Component.translatable("controls.reset"), button -> reset())
            .bounds(width / 2 - 154, height - 24, 100, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
            .bounds(width / 2 - 50, height - 24, 100, 20).build());
        done = addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> save())
            .bounds(width / 2 + 54, height - 24, 100, 20).build());
        updateDone();
    }

    private AbstractWidget createControl(ConfigEntry<?> entry, int x, int y) {
        Component name = Component.translatable("cloth_config.taverntokens." + names.get(entry));
        if (entry instanceof BooleanConfigEntry) {
            return Button.builder(state(entry), button -> {
                values.put(entry, String.valueOf(!Boolean.parseBoolean(values.get(entry))));
                button.setMessage(state(entry));
            }).bounds(x, y, CONTROL_WIDTH, row() - 1).build();
        }

        if (entry instanceof StringConfigEntry) {
            Component label = Component.translatable("cloth_config.taverntokens.coin_conversions.edit", CoinConversion.split(values.get(entry)).size());
            return Button.builder(label, button -> minecraft.setScreen(new ConversionsScreen(this, values.get(entry), value -> values.put(entry, value))))
                .bounds(x, y, CONTROL_WIDTH, row() - 1).build();
        }

        EditBox box = new EditBox(font, x + 1, y + 1, CONTROL_WIDTH - 2, row() - 3, name);
        box.setMaxLength(24);
        box.setValue(values.get(entry));
        box.setTextColor(isValid(entry) ? WHITE : RED);
        box.setResponder(value -> {
            values.put(entry, value);
            box.setTextColor(isValid(entry) ? WHITE : RED);
            updateDone();
        });
        return box;
    }

    private Component state(ConfigEntry<?> entry) {
        return Boolean.parseBoolean(values.get(entry)) ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
    }

    private boolean isValid(ConfigEntry<?> entry) {
        String value = values.get(entry).trim();
        try {
            if (entry instanceof LongConfigEntry number) {
                long parsed = Long.parseLong(value);
                return parsed >= number.getMin() && parsed <= number.getMax();
            }
            if (entry instanceof FloatConfigEntry number) {
                float parsed = Float.parseFloat(value);
                return parsed >= number.getMin() && parsed <= number.getMax();
            }
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }

    private void updateDone() {
        if (done != null) done.active = names.keySet().stream().allMatch(this::isValid);
    }

    private void reset() {
        names.keySet().forEach(entry -> values.put(entry, String.valueOf(entry.getDefault())));
        rebuildWidgets();
    }

    private void save() {
        names.keySet().forEach(entry -> {
            String value = values.get(entry).trim();
            if (entry instanceof BooleanConfigEntry toggle) toggle.set(Boolean.parseBoolean(value)).save();
            else if (entry instanceof LongConfigEntry number) number.set(Long.parseLong(value)).save();
            else if (entry instanceof FloatConfigEntry number) number.set(Float.parseFloat(value)).save();
            else if (entry instanceof StringConfigEntry text) text.set(value).save();
        });
        onClose();
    }

    private int row() {
        return Math.min(MAX_ROW, (height - 26 - TOP) / names.size());
    }

    private int left() {
        return Math.max(8, (width - MAX_WIDTH) / 2);
    }

    private int right() {
        return width - left();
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
        int y = TOP + (row() - 9) / 2;
        for (String name : names.values()) {
            graphics.drawString(font, Component.translatable("cloth_config.taverntokens." + name), left(), y, WHITE);
            y += row();
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
