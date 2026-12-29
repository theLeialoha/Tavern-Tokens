package dev.leialoha.mods.taverntokens.api;

import java.util.Objects;
import java.util.function.Supplier;

import net.minecraft.world.item.Item;

public record Exchange(long fromCount, Supplier<? extends Item> from, long toCount, Supplier<? extends Item> to, boolean reversible) {

    public Exchange {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        if (fromCount <= 0 || toCount <= 0) throw new IllegalArgumentException("Both counts must be above 0");
    }

    public static Exchange oneWay(long fromCount, Supplier<? extends Item> from, long toCount, Supplier<? extends Item> to) {
        return new Exchange(fromCount, from, toCount, to, false);
    }

    public static Exchange bothWays(long fromCount, Supplier<? extends Item> from, long toCount, Supplier<? extends Item> to) {
        return new Exchange(fromCount, from, toCount, to, true);
    }
}
