package dev.leialoha.mods.taverntokens.screens;

import java.util.function.IntConsumer;

import dev.leialoha.mods.taverntokens.kiosk.SignalLength;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class SignalSlider extends AbstractSliderButton {

    private static final String KEY = "screen.taverntokens.wallet_kiosk.signal";

    private final IntConsumer action;
    private int step;
    private boolean moved;

    public SignalSlider(int x, int y, int width, int height, int ticks, IntConsumer action) {
        super(x, y, width, height, CommonComponents.EMPTY, 0);
        this.action = action;
        setTooltip(Tooltip.create(Component.translatable(KEY + ".description")));
        follow(ticks);
    }

    public void follow(int ticks) {
        if (moved) return;
        step = SignalLength.step(ticks);
        value = step / (double) (SignalLength.STEPS - 1);
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        int ticks = SignalLength.ticks(step);
        String unit = ticks < SignalLength.SECOND ? ticks == 1 ? ".tick" : ".ticks" : ticks == SignalLength.SECOND ? ".second" : ".seconds";
        setMessage(Component.translatable(KEY + unit, ticks < SignalLength.SECOND ? ticks : ticks / SignalLength.SECOND));
    }

    @Override
    protected void applyValue() {
        int newStep = (int) Math.round(value * (SignalLength.STEPS - 1));
        if (newStep == step) return;
        step = newStep;
        moved = true;
        updateMessage();
        action.accept(step);
    }
}
