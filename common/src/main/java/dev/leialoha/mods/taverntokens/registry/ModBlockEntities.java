package dev.leialoha.mods.taverntokens.registry;

import java.util.Set;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.jar.CoinJarBlockEntity;
import dev.leialoha.mods.taverntokens.kiosk.KioskBlockEntity;
import dev.leialoha.mods.taverntokens.press.CoinPressBlockEntity;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistrationProvider;
import dev.leialoha.mods.taverntokens.utils.registry.ModRegistryObject;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {

    public static final ModRegistrationProvider<BlockEntityType<?>> BLOCK_ENTITIES = ModRegistrationProvider.of(BuiltInRegistries.BLOCK_ENTITY_TYPE, TavernTokens.MOD_ID);

    public static final ModRegistryObject<BlockEntityType<CoinPressBlockEntity>> COIN_PRESS = BLOCK_ENTITIES.register("coin_press",
        //? if >=26.1 {
        /*new BlockEntityType<>(CoinPressBlockEntity::new, Set.of(ModBlocks.COIN_PRESS.get())));
        *///?} else {
        new BlockEntityType<>(CoinPressBlockEntity::new, Set.of(ModBlocks.COIN_PRESS.get()), null));
        //?}

    public static final ModRegistryObject<BlockEntityType<KioskBlockEntity>> WALLET_KIOSK = BLOCK_ENTITIES.register("wallet_kiosk",
        //? if >=26.1 {
        /*new BlockEntityType<>(KioskBlockEntity::new, Set.of(ModBlocks.WALLET_KIOSK.get())));
        *///?} else {
        new BlockEntityType<>(KioskBlockEntity::new, Set.of(ModBlocks.WALLET_KIOSK.get()), null));
        //?}

    public static final ModRegistryObject<BlockEntityType<CoinJarBlockEntity>> COIN_JAR = BLOCK_ENTITIES.register("coin_jar",
        //? if >=26.1 {
        /*new BlockEntityType<>(CoinJarBlockEntity::new, Set.of(ModBlocks.TIP_JAR.get(), ModBlocks.PIGGY_BANK.get())));
        *///?} else {
        new BlockEntityType<>(CoinJarBlockEntity::new, Set.of(ModBlocks.TIP_JAR.get(), ModBlocks.PIGGY_BANK.get()), null));
        //?}

    public static ModRegistrationProvider<BlockEntityType<?>> bootStrap() {
        return BLOCK_ENTITIES;
    }
}
