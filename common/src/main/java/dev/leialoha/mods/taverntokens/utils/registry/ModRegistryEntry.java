package dev.leialoha.mods.taverntokens.utils.registry;

import java.util.Collection;

import dev.leialoha.mods.taverntokens.TavernTokens;

import net.minecraft.resources.ResourceLocation;

public class ModRegistryEntry<T> {
    
    public final ResourceLocation location;
    public final T value;

    ModRegistryEntry(ResourceLocation location, T value) {
        this.location = location;
        this.value = value;
    }

    public static <V> Collection<ModRegistryEntry<V>> fromProvider(ModRegistrationProvider<V> provider) {
        return provider.getRawEntries().stream()
            .map(e -> new ModRegistryEntry<>(TavernTokens.id(provider.getModID(), e.id()), e.get()))
            .toList();
    }


}
