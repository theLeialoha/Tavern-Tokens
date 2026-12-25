package dev.leialoha.mods.taverntokens.registry;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.press.CoinPressingRecipe;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistrationProvider;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistryObject;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class ModRecipes {
    public static final ModRegistrationProvider<RecipeType<?>> TYPES = ModRegistrationProvider.of(BuiltInRegistries.RECIPE_TYPE, TavernTokens.MOD_ID);
    public static final ModRegistrationProvider<RecipeSerializer<?>> SERIALIZERS = ModRegistrationProvider.of(BuiltInRegistries.RECIPE_SERIALIZER, TavernTokens.MOD_ID);

    public static final ModRegistryObject<RecipeType<CoinPressingRecipe>> COIN_PRESSING = TYPES.register("coin_pressing", new RecipeType<CoinPressingRecipe>() {
        @Override
        public String toString() {
            return TavernTokens.MOD_ID + ":coin_pressing";
        }
    });
    public static final ModRegistryObject<RecipeSerializer<CoinPressingRecipe>> COIN_PRESSING_SERIALIZER = SERIALIZERS.register("coin_pressing", CoinPressingRecipe.createSerializer());
}
