package net.tracen.umapyoi.registry.custom;

import net.minecraft.core.HolderLookup;

import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public record DefaultProvider<K, V>(Supplier<K> keyFunc, Supplier<V> valueFunc) implements CustomProvider<K, V>{
    @Override
    public Set<Map.Entry<K, V>> entrySet(HolderLookup.Provider lookup) {
        return Set.of(new AbstractMap.SimpleEntry<>(keyFunc.get(), valueFunc.get()));
    }

    @Override
    public boolean containsValue(HolderLookup.Provider lookup, V value) {
        return valueFunc.get() == value;
    }

    @Override
    public boolean containsKey(HolderLookup.Provider lookup, K key) {
        return keyFunc.get().equals(key);
    }

    @Override
    public V get(HolderLookup.Provider lookup, K key) {
        return valueFunc.get();
    }

    @Override
    public Set<K> keySet(HolderLookup.Provider lookup) {
        return Set.of(keyFunc.get());
    }

    @Override
    public K getKey(HolderLookup.Provider lookup, V value) {
        return keyFunc.get();
    }
}
