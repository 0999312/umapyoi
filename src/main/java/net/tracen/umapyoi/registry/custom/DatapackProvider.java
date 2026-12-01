package net.tracen.umapyoi.registry.custom;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class DatapackProvider<T> implements CustomProvider<ResourceLocation, T> {
    private final ResourceKey<Registry<T>> key;
    public DatapackProvider(ResourceKey<Registry<T>> key) {
        this.key = key;
    }

    @Override
    public Set<Map.Entry<ResourceLocation, T>> entrySet(HolderLookup.Provider lookup) {
        return lookup.lookup(key)
                .map(HolderLookup::listElements)
                .map(s ->
                        s.map(r -> (Map.Entry<ResourceLocation, T>) new AbstractMap.SimpleEntry<>(r.key().location(), r.value())).collect(Collectors.toSet())
                ).orElse(Set.of());
    }

    @Override
    public boolean containsValue(HolderLookup.Provider lookup, T value) {
        return lookup.lookup(key)
                .map(HolderLookup::listElements)
                .map(s -> s.anyMatch(r -> r.value() == value))
                .orElse(false);
    }

    @Override
    public boolean containsKey(HolderLookup.Provider lookup, ResourceLocation keys) {
        return lookup.lookup(key)
                .map(HolderLookup::listElementIds)
                .map(s -> s.anyMatch(r -> r.location().equals(keys)))
                .orElse(false);
    }

    @Override
    public T get(HolderLookup.Provider lookup, ResourceLocation keys) {
        return lookup.lookup(key)
                .map(t -> t.get(ResourceKey.create(key, keys)))
                .flatMap(opt -> opt.map(Holder::value))
                .orElse(null);
    }

    @Override
    public Set<ResourceLocation> keySet(HolderLookup.Provider lookup) {
        return lookup.lookup(key)
                .map(HolderLookup::listElementIds)
                .map(s -> s.map(ResourceKey::location).collect(Collectors.toSet()))
                .orElse(Set.of());
    }

    @Override
    public ResourceLocation getKey(HolderLookup.Provider lookup, T value) {
        return lookup.lookup(key)
                .map(HolderLookup::listElements)
                .flatMap(s -> s.filter(r -> r.value() == value).map(r -> r.key().location()).findFirst())
                .orElse(null);
    }
}
