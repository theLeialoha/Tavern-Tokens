package dev.leialoha.mods.taverntokens.wallet;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.leialoha.mods.taverntokens.TavernTokens;

import net.minecraft.world.item.Item;

public record CoinConversion(long fromCount, Item from, long toCount, Item to, boolean reversible) {

    public static final String SEPARATOR = ", ";
    public static final String ONE_WAY = "->";
    public static final String BOTH_WAYS = "<->";
    private static final Pattern FORMAT = Pattern.compile("(\\d{1,18}) +(\\S+) *(<?->) *(\\d{1,18}) +(\\S+)");
    private static final String NAMESPACE = TavernTokens.MOD_ID + ":";

    private static String loadedText = "";
    private static List<CoinConversion> loaded = List.of();

    public CoinConversion {
        if (fromCount <= 0 || toCount <= 0) throw new IllegalArgumentException("Both counts must be above 0");
        if (from == to) throw new IllegalArgumentException("Both sides are the same coin");
    }

    public static CoinConversion parse(String text) {
        Matcher parts = FORMAT.matcher(text.trim());
        if (!parts.matches()) throw new IllegalArgumentException("It must look like '9 copper_coin <-> 1 iron_coin'");
        return new CoinConversion(Long.parseLong(parts.group(1)), item(parts.group(2)), Long.parseLong(parts.group(4)), item(parts.group(5)),
            parts.group(3).equals(BOTH_WAYS));
    }

    public static boolean isValid(String text) {
        try {
            parse(text);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static List<String> split(String text) {
        List<String> entries = new ArrayList<>();
        for (String entry : text.split(",")) {
            if (!entry.isBlank()) entries.add(entry.trim());
        }
        return entries;
    }

    public static synchronized List<CoinConversion> configured() {
        String text = TavernTokens.CONFIG.coinConversions.get();
        if (text.equals(loadedText)) return loaded;
        List<CoinConversion> conversions = new ArrayList<>();
        for (String entry : split(text)) {
            try {
                conversions.add(parse(entry));
            } catch (IllegalArgumentException e) {
                TavernTokens.LOGGER.warn("Skipping the coin conversion '{}': {}", entry, e.getMessage());
            }
        }
        loaded = List.copyOf(conversions);
        loadedText = text;
        return loaded;
    }

    public static List<CoinExchange> exchanges() {
        List<CoinExchange> exchanges = new ArrayList<>();
        for (CoinConversion conversion : configured()) {
            if (!Currencies.isCurrency(conversion.from) || !Currencies.isCurrency(conversion.to)) continue;
            if (!conversion.reversible) {
                exchanges.add(new CoinExchange(conversion.from, conversion.fromCount, conversion.to, conversion.toCount));
                continue;
            }
            exchanges.add(reversible(conversion.from, conversion.fromCount, conversion.to, conversion.toCount));
            exchanges.add(reversible(conversion.to, conversion.toCount, conversion.from, conversion.fromCount));
        }
        return exchanges.stream().filter(exchange -> exchange.reduction() < CoinExchange.FULL_REDUCTION).distinct().toList();
    }

    private static CoinExchange reversible(Item from, long price, Item to, long reward) {
        int reduction = reward > price ? Math.round(TavernTokens.CONFIG.conversionReduction.get() * 100) : 0;
        return new CoinExchange(from, price, to, reward, reduction);
    }

    public static String shortId(String id) {
        return id.startsWith(NAMESPACE) ? id.substring(NAMESPACE.length()) : id;
    }

    private static Item item(String id) {
        Item item = Currencies.find(id.contains(":") ? id : NAMESPACE + id);
        if (item == null) throw new IllegalArgumentException("There is no item called '" + id + "'");
        return item;
    }
}
