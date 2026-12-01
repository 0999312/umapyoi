package net.tracen.umapyoi.registry.custom;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import javax.annotation.Nonnull;
import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class DeferredProvider<T> implements CustomProvider<ResourceLocation, T> {
    private final Registry<T> registry;
    public DeferredProvider(Registry<T> getter) {
        this.registry = getter;
    }

    @Nonnull
    @Override
    public Set<Map.Entry<ResourceLocation, T>> entrySet(HolderLookup.Provider lookup) {
        if (registry == null) return Set.of();
        return registry.entrySet().stream().map(e -> new AbstractMap.SimpleEntry<>(e.getKey().location(), e.getValue())).collect(Collectors.toSet());
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean containsValue(HolderLookup.Provider lookup, T value) {
        if (registry == null) return false;
        return registry.containsValue(value);
    }

    @Override
    public boolean containsKey(HolderLookup.Provider lookup, ResourceLocation key) {
        if (registry == null) return false;
        return registry.containsKey(key);
    }

    @Override
    public T get(HolderLookup.Provider lookup, ResourceLocation key) {
        if (registry == null) return null;
        return registry.getOptional(key).orElse(null);
    }

    @Nonnull
    @Override
    public Set<ResourceLocation> keySet(HolderLookup.Provider lookup) {
        if (registry == null) return Set.of();
        return registry.keySet();
    }

    @Override
    public ResourceLocation getKey(HolderLookup.Provider lookup, T value) {
        if (registry == null) return null;
        return registry.getKey(value);
    }
}
