package net.tracen.umapyoi.registry.custom;


import net.minecraft.core.HolderLookup;

import java.util.Map;
import java.util.Set;

public interface CustomProvider<K, V> {
    Set<Map.Entry<K, V>> entrySet(HolderLookup.Provider lookup);
    boolean containsValue(HolderLookup.Provider lookup, V value);
    boolean containsKey(HolderLookup.Provider lookup, K key);
    V get(HolderLookup.Provider lookup, K key);
    Set<K> keySet(HolderLookup.Provider lookup);
    K getKey(HolderLookup.Provider lookup, V value);
}
