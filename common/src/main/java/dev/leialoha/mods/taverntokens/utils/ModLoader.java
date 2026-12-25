package dev.leialoha.mods.taverntokens.utils;

public enum ModLoader {
    FORGE("net.minecraftforge.fml.ModLoader"),
    NEOFORGE("net.neoforged.neoforge.internal.CommonModLoader"),
    FABRIC("net.fabricmc.loader.api.FabricLoader"),
    QUILT("org.quiltmc.loader.api.QuiltLoader"),
    UNKNOWN(null);

    final boolean hasClass;

    ModLoader(String clazz) {
        this.hasClass = hasClass(clazz);
    }

    private static boolean hasClass(String className) {
        try {
            Class<?> clazz = Class.forName(className);
            return clazz != null;
        } catch (Exception e) {}
        return false;
    }

    static ModLoader get() {
        for (ModLoader loader : values())
            if (loader.hasClass) return loader;
        return UNKNOWN;
    }

    public String getName() {
        return this.name().toLowerCase();
    }

}
