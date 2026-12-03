package net.tracen.umapyoi.registry.custom;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.IForgeRegistry;

import javax.annotation.Nonnull;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class DeferredProvider<T> implements CustomProvider<ResourceLocation, T> {
    private final Supplier<IForgeRegistry<T>> getter;
    public DeferredProvider(Supplier<IForgeRegistry<T>> getter) {
        this.getter = getter;
    }

    @Nonnull
    @Override
    public Set<Map.Entry<ResourceLocation, T>> entrySet(HolderLookup.Provider lookup) {
        var registry = getter.get();
        if (registry == null) return Set.of();
        return registry.getEntries().stream().map(e -> new AbstractMap.SimpleEntry<>(e.getKey().location(), e.getValue())).collect(Collectors.toSet());
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean containsValue(HolderLookup.Provider lookup, T value) {
        var registry = getter.get();
        if (registry == null) return false;
        return registry.containsValue(value);
    }

    @Override
    public boolean containsKey(HolderLookup.Provider lookup, ResourceLocation key) {
        var registry = getter.get();
        if (registry == null) return false;
        return registry.containsKey(key);
    }

    @Override
    public T get(HolderLookup.Provider lookup, ResourceLocation key) {
        var registry = getter.get();
        if (registry == null) return null;
        return registry.getValue(key);
    }

    @Nonnull
    @Override
    public Set<ResourceLocation> keySet(HolderLookup.Provider lookup) {
        var registry = getter.get();
        if (registry == null) return Set.of();
        return registry.getKeys();
    }

    @Override
    public ResourceLocation getKey(HolderLookup.Provider lookup, T value) {
        var registry = getter.get();
        if (registry == null) return null;
        return registry.getKey(value);
    }
}
