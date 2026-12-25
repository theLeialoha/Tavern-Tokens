package dev.leialoha.mods.taverntokens.press;

//? if <26.1
import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModRecipes;

//? if <1.21 {
import com.google.gson.JsonObject;
//?}
//? if >=1.21 <26.1
//import net.minecraft.core.HolderLookup;
//? if <1.21 {
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
//?}
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
//? if >=26.1
//import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
//? if >=26.1 {
/*import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
*///?}
import net.minecraft.world.item.crafting.RecipeSerializer;
//? if <1.21
import net.minecraft.world.item.crafting.ShapedRecipe;
//? if >=26.1
//import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
//? if >=1.21
//import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public class CoinPressingRecipe extends SingleItemRecipe {

    //? if >=26.1 {
    /*public CoinPressingRecipe(Recipe.CommonInfo info, Ingredient ingredient, ItemStackTemplate result) {
        super(info, ingredient, result);
    }

    @Override
    public RecipeSerializer<CoinPressingRecipe> getSerializer() {
        return ModRecipes.COIN_PRESSING_SERIALIZER.get();
    }

    @Override
    public RecipeType<CoinPressingRecipe> getType() {
        return ModRecipes.COIN_PRESSING.get();
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.STONECUTTER;
    }
    *///?} elif >=1.21 {
    /*public CoinPressingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.COIN_PRESSING.get(), ModRecipes.COIN_PRESSING_SERIALIZER.get(), group, ingredient, result);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.COIN_PRESS.get());
    }
    *///?} else {
    public CoinPressingRecipe(ResourceLocation id, String group, Ingredient ingredient, ItemStack result) {
        super(ModRecipes.COIN_PRESSING.get(), ModRecipes.COIN_PRESSING_SERIALIZER.get(), id, group, ingredient, result);
    }

    @Override
    public boolean matches(Container container, Level level) {
        return ingredient.test(container.getItem(0));
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.COIN_PRESS.get());
    }
    //?}

    public static ItemStack findCoins(Level level, Container input) {
        if (level.getServer() == null || input.getItem(0).isEmpty()) return ItemStack.EMPTY;
        //? if >=26.1 {
        /*SingleRecipeInput ingredient = new SingleRecipeInput(input.getItem(0));
        return level.getServer().getRecipeManager().getRecipeFor(ModRecipes.COIN_PRESSING.get(), ingredient, level)
            .map(recipe -> recipe.value().assemble(ingredient)).orElse(ItemStack.EMPTY);
        *///?} elif >=1.21 {
        /*SingleRecipeInput ingredient = new SingleRecipeInput(input.getItem(0));
        return level.getServer().getRecipeManager().getRecipeFor(ModRecipes.COIN_PRESSING.get(), ingredient, level)
            .map(recipe -> recipe.value().assemble(ingredient, level.registryAccess())).orElse(ItemStack.EMPTY);
        *///?} else {
        return level.getServer().getRecipeManager().getRecipeFor(ModRecipes.COIN_PRESSING.get(), input, level)
            .map(recipe -> recipe.assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
        //?}
    }

    //? if >=26.1 {
    /*public static RecipeSerializer<CoinPressingRecipe> createSerializer() {
        return new RecipeSerializer<>(simpleMapCodec(CoinPressingRecipe::new), simpleStreamCodec(CoinPressingRecipe::new));
    }
    *///?} elif >=1.21 {
    /*public static RecipeSerializer<CoinPressingRecipe> createSerializer() {
        return new Serializer<>(CoinPressingRecipe::new) {};
    }
    *///?} else {
    public static RecipeSerializer<CoinPressingRecipe> createSerializer() {
        return new PressingSerializer();
    }

    private static final class PressingSerializer implements RecipeSerializer<CoinPressingRecipe> {

        @Override
        public CoinPressingRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new CoinPressingRecipe(id, GsonHelper.getAsString(json, "group", ""),
                Ingredient.fromJson(GsonHelper.getNonNull(json, "ingredient"), false),
                ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")));
        }

        @Override
        public CoinPressingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new CoinPressingRecipe(id, buffer.readUtf(), Ingredient.fromNetwork(buffer), buffer.readItem());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, CoinPressingRecipe recipe) {
            buffer.writeUtf(recipe.group);
            recipe.ingredient.toNetwork(buffer);
            buffer.writeItem(recipe.result);
        }
    }
    //?}
}
