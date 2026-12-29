package dev.leialoha.mods.taverntokens.registry;

import dev.leialoha.mods.taverntokens.TavernTokens;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {
    public static TagKey<Item> VALID_CURRENCY = TagKey.create(Registries.ITEM, TavernTokens.id("valid_currency"));
    public static TagKey<Item> COINS = TagKey.create(Registries.ITEM, TavernTokens.id("coins"));
    public static TagKey<Item> BYPASS_CHECKS = TagKey.create(Registries.ITEM, TavernTokens.id("bypass_checks"));
    public static TagKey<Item> WALLET_KEEP = TagKey.create(Registries.ITEM, TavernTokens.id("wallet_keep"));

    public static void register() {
    }

}
