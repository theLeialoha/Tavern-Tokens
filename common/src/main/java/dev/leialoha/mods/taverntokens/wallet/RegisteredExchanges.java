package dev.leialoha.mods.taverntokens.wallet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Exchange;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public final class RegisteredExchanges {

    private static final Map<ResourceLocation, Exchange> REGISTERED = new TreeMap<>();
    private static final Map<ResourceLocation, Optional<Exchange>> CHANGES = new HashMap<>();
    private static volatile List<CoinConversion> resolved;

    private RegisteredExchanges() {}

    public static synchronized void register(ResourceLocation id, Exchange exchange) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(exchange, "exchange");
        if (REGISTERED.putIfAbsent(id, exchange) != null) throw new IllegalArgumentException("The exchange " + id + " is already registered");
        resolved = null;
    }

    public static synchronized void replace(ResourceLocation id, Exchange exchange) {
        CHANGES.put(Objects.requireNonNull(id, "id"), Optional.of(exchange));
        resolved = null;
    }

    public static synchronized void remove(ResourceLocation id) {
        CHANGES.put(Objects.requireNonNull(id, "id"), Optional.empty());
        resolved = null;
    }

    public static List<CoinConversion> conversions() {
        List<CoinConversion> conversions = resolved;
        return conversions == null ? resolve() : conversions;
    }

    private static synchronized List<CoinConversion> resolve() {
        if (resolved != null) return resolved;
        List<CoinConversion> conversions = new ArrayList<>();
        REGISTERED.forEach((id, registered) -> CHANGES.getOrDefault(id, Optional.of(registered)).ifPresent(exchange -> {
            Item from = RegisteredItems.find(exchange.from());
            Item to = RegisteredItems.find(exchange.to());
            if (from == null || to == null || from == to) TavernTokens.LOGGER.error("Skipping the exchange {}, it needs two different items that exist", id);
            else conversions.add(new CoinConversion(exchange.fromCount(), from, exchange.toCount(), to, exchange.reversible()));
        }));
        resolved = List.copyOf(conversions);
        return resolved;
    }
}
