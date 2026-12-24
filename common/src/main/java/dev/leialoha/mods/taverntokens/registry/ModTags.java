package dev.leialoha.mods.taverntokens.registry;

import dev.leialoha.mods.taverntokens.TavernTokens;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {
    public static TagKey<Item> VALID_CURRENCY = TagKey.create(Registries.ITEM, new ResourceLocation(TavernTokens.MOD_ID, "valid_currency"));
    public static TagKey<Item> BYPASS_CHECKS = TagKey.create(Registries.ITEM, new ResourceLocation(TavernTokens.MOD_ID, "bypass_checks"));
    public static TagKey<Item> WALLET_KEEP = TagKey.create(Registries.ITEM, new ResourceLocation(TavernTokens.MOD_ID, "wallet_keep"));

    public static void register() {
    }

}
