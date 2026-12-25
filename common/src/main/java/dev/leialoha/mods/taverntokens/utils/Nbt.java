package dev.leialoha.mods.taverntokens.utils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public final class Nbt {

    private Nbt() {}

    public static String getString(CompoundTag tag, String key) {
        //? if >=26.1 {
        /*return tag.getStringOr(key, "");
        *///?} else {
        return tag.getString(key);
        //?}
    }

    public static long getLong(CompoundTag tag, String key) {
        //? if >=26.1 {
        /*return tag.getLongOr(key, 0L);
        *///?} else {
        return tag.getLong(key);
        //?}
    }

    public static int getInt(CompoundTag tag, String key, int fallback) {
        return tag.contains(key) ? (int) getLong(tag, key) : fallback;
    }

    public static CompoundTag getCompound(CompoundTag tag, String key) {
        //? if >=26.1 {
        /*return tag.getCompoundOrEmpty(key);
        *///?} else {
        return tag.getCompound(key);
        //?}
    }

    public static ListTag getList(CompoundTag tag, String key) {
        //? if >=26.1 {
        /*return tag.getListOrEmpty(key);
        *///?} else {
        return tag.getList(key, 10);
        //?}
    }

    public static CompoundTag getCompound(ListTag list, int index) {
        //? if >=26.1 {
        /*return list.getCompoundOrEmpty(index);
        *///?} else {
        return list.getCompound(index);
        //?}
    }
}
