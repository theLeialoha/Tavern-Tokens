package dev.leialoha.mods.taverntokens.config;

import de.maxhenkel.configbuilder.ConfigBuilder;
import de.maxhenkel.configbuilder.entry.ConfigEntry;

public class TavernTokensConfig {

    public final ConfigEntry<Boolean> allowRollover;
    public final ConfigEntry<Float> lossPercentage;
    public final ConfigEntry<Boolean> allowDrops;

    public final ConfigEntry<Long> maxHeldAmount;
    public final ConfigEntry<Long> maxHeldAmountNBT;
    public final ConfigEntry<Boolean> allowItemsWithNBT;
    public final ConfigEntry<Boolean> allowStripItemsWithNBT;
    public final ConfigEntry<Boolean> allowBypassWithNBT;
    public final ConfigEntry<Boolean> coinPressAdminsOnly;
    public final ConfigEntry<Long> tipJarLimit;
    public final ConfigEntry<Long> piggyBankLimit;
    public final ConfigEntry<String> coinConversions;
    public final ConfigEntry<Float> conversionReduction;
    public final ConfigEntry<Boolean> allowModExchanges;

    public TavernTokensConfig(ConfigBuilder builder) {

        allowRollover = builder.booleanEntry("allow_rollover", true)
                .comment("Enables/Disables currency rollover on respawn",
                        "When enabled, all the contents (after loss) is kept upon respawn",
                        "When disabled, all the contents (after loss) will disappear completely");

        lossPercentage = builder.floatEntry("loss_percentage", 15f, 0f, 100f)
                .comment("Percentage of loss upon death",
                        "The percent of coins to lose upon death");

        allowDrops = builder.booleanEntry("allow_drops", true)
                .comment("Enables/Disables currency drops upon death",
                        "When enabled, a bag is dropped instead of losing currency",
                        "When disabled, currency loss will disappear completely");

        maxHeldAmount = builder.longEntry("max_held_amount", 16777216L, 0L, Long.MAX_VALUE)
                .comment("The amount of items that can be held in the wallet",
                        "Max: 9223372036854775807 (~144,115,188,075,855,870 stacks)",
                        "Default: 16777216 (262,144 stacks)");

        maxHeldAmountNBT = builder.longEntry("max_held_amount_nbt", 5L, 0L, Long.MAX_VALUE)
                .comment("The amount of items (with NBT) that can be held in the wallet",
                        "Default: 5");

        allowItemsWithNBT = builder.booleanEntry("allow_items_with_nbt", true)
                .comment("Enables/Disables weather items with NBT can be stored");

        allowStripItemsWithNBT = builder.booleanEntry("allow_strip_with_nbt", true)
                .comment("Enables/Disables weather items with NBT will be stripped",
                        "When enabled, items with NBT will have their NBT stripped before storing",
                        "When disabled, items stored with NBT will keep their NBT",
                        "Mods can choose this for the items they register");

        allowBypassWithNBT = builder.booleanEntry("allow_bypass_with_nbt", true)
                .comment("Enables/Disables weather items can bypass NBT checks",
                        "When enabled, items with the '#bypass_checks' tag will skip allow_nbt checks",
                        "When disabled, all items will be checked using allow_nbt validations",
                        "This option only takes effect if allow_nbt is disabled");

        coinPressAdminsOnly = builder.booleanEntry("coin_press_admins_only", false)
                .comment("Enables/Disables the coin press for players who are not admins",
                        "When enabled, only admins (operators) can use the coin press",
                        "When disabled, every player can use the coin press");

        tipJarLimit = builder.longEntry("tip_jar_limit", 256L, 1L, Long.MAX_VALUE)
                .comment("The amount of coins that fit into a tip jar",
                        "Only the config of the server counts, not the one of its players",
                        "Default: 256 (4 stacks)");

        piggyBankLimit = builder.longEntry("piggy_bank_limit", 1024L, 1L, Long.MAX_VALUE)
                .comment("The amount of coins that fit into a piggy bank",
                        "Only the config of the server counts, not the one of its players",
                        "Default: 1024 (16 stacks)");

        coinConversions = builder.stringEntry("coin_conversions", "")
                .comment("The coins that players can exchange in their wallet, separated by commas",
                        "Only the config of the server counts, not the one of its players",
                        "'->' only allows the exchange from left to right, '<->' allows the reverse too",
                        "Coins without a namespace are from this mod",
                        "Example: 9 copper_coin <-> 1 iron_coin, 9 iron_coin -> 1 gold_coin");

        conversionReduction = builder.floatEntry("conversion_reduction", 0f, 0f, 100f)
                .comment("Percentage of coins to lose when exchanging back to the smaller coins",
                        "Only the config of the server counts, not the one of its players",
                        "Only affects '<->' conversions, in the direction that gives more coins than it takes",
                        "The coins that are left are rounded down, and 100 turns that direction off",
                        "Example: with 10, '9 copper_coin <-> 1 iron_coin' gives 81 instead of 90 copper coins for 10 iron coins");

        allowModExchanges = builder.booleanEntry("allow_mod_exchanges", true)
                .comment("Enables/Disables the exchanges that other mods add",
                        "Only the config of the server counts, not the one of its players",
                        "When enabled, 'coin_conversions' still replaces the exchanges of mods between the same two coins",
                        "When disabled, players can only use the exchanges in 'coin_conversions'");
    }
}
