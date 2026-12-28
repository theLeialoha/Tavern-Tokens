package dev.leialoha.mods.taverntokens.kiosk;

public final class SignalLength {

    public static final int SECOND = 20;
    public static final int MAX_TICKS = 10 * SECOND;
    public static final int STEPS = SECOND - 1 + MAX_TICKS / SECOND;

    private SignalLength() {}

    public static int clamp(int ticks) {
        return Math.max(1, Math.min(MAX_TICKS, ticks));
    }

    public static int ticks(int step) {
        return clamp(step < SECOND ? step + 1 : (step - SECOND + 2) * SECOND);
    }

    public static int step(int ticks) {
        int length = clamp(ticks);
        return length <= SECOND ? length - 1 : length / SECOND + SECOND - 2;
    }
}
