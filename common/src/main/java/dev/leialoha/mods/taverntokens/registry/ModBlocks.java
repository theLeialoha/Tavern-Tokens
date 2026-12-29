package dev.leialoha.mods.taverntokens.registry;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.jar.CoinJarBlock;
import dev.leialoha.mods.taverntokens.kiosk.KioskBlock;
import dev.leialoha.mods.taverntokens.press.CoinPressBlock;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistrationProvider;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistryObject;

import net.minecraft.core.registries.BuiltInRegistries;
//? if >=26.1 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.world.level.block.Block;
//? if <26.4
import net.minecraft.world.level.block.SoundType;
//? if >=26.4
//import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
    public static final ModRegistrationProvider<Block> BLOCKS = ModRegistrationProvider.of(BuiltInRegistries.BLOCK, TavernTokens.MOD_ID);

    public static final ModRegistryObject<Block> COIN_PRESS = BLOCKS.register("coin_press", new CoinPressBlock(properties("coin_press")
        .mapColor(MapColor.METAL).strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));

    public static final ModRegistryObject<Block> WALLET_KIOSK = BLOCKS.register("wallet_kiosk", new KioskBlock(properties("wallet_kiosk")
        .mapColor(MapColor.METAL).strength(3.5F, 1200).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    public static final ModRegistryObject<Block> TIP_JAR = BLOCKS.register("tip_jar", new CoinJarBlock(properties("tip_jar")
        .mapColor(MapColor.NONE).strength(0.3F).sound(SoundType.GLASS).noOcclusion(), true, 8, 11, 8));

    public static final ModRegistryObject<Block> PIGGY_BANK = BLOCKS.register("piggy_bank", new CoinJarBlock(properties("piggy_bank")
        .mapColor(MapColor.COLOR_MAGENTA).strength(0.5F).sound(SoundType.DECORATED_POT_CRACKED).noOcclusion().noLootTable(), false, 10, 12, 15));

    private static BlockBehaviour.Properties properties(String name) {
        //? if >=26.1 {
        /*return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, TavernTokens.id(name)));
        *///?} else {
        return BlockBehaviour.Properties.of();
        //?}
    }

    public static ModRegistrationProvider<Block> bootStrap() {
        return BLOCKS;
    }
}
