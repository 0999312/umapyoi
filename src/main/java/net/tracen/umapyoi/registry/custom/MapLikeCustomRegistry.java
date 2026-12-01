package net.tracen.umapyoi.registry.custom;

import net.minecraft.core.HolderLookup;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class MapLikeCustomRegistry<K, V> {
    private LinkedHashSet<CustomProvider<K, V>> providers = new LinkedHashSet<>();

    @SafeVarargs
    public MapLikeCustomRegistry(CustomProvider<K, V>... providers) {
        for (var p: providers) {
            addProvider(p);
        }
    }

    public void addProvider(CustomProvider<K, V> provider) {
        providers.add(provider);
    }

    
    public int size(HolderLookup.Provider lookup) {
        return Math.toIntExact(providers.stream().map(v -> v.keySet(lookup)).flatMap(Set::stream).distinct().count());
    }


    public boolean isEmpty(HolderLookup.Provider lookup) {
        return this.size(lookup) == 0;
    }


    public boolean containsKey(HolderLookup.Provider lookup, K key) {
        return providers.stream().anyMatch(p -> p.containsKey(lookup, key));
    }


    public boolean containsValue(HolderLookup.Provider lookup, V value) {
        return providers.stream().anyMatch(p -> p.containsValue(lookup, value));
    }


    public V get(HolderLookup.Provider lookup, K key) {
        return providers.stream().map(p -> p.get(lookup, key)).filter(Objects::nonNull).findFirst().orElse(null);
    }

    @Nullable

    public V put(K key, V value) {
        throw new UnsupportedOperationException();
    }


    public V remove(Object key) {
        throw new UnsupportedOperationException();
    }


    public void putAll(@Nonnull Map<? extends K, ? extends V> m) {
        throw new UnsupportedOperationException();
    }


    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Nonnull
    public Set<K> keySet(HolderLookup.Provider lookup) {
        return providers.stream().map(v -> v.keySet(lookup)).flatMap(Set::stream).collect(Collectors.toSet());
    }

    @Nonnull
    public Collection<V> values(HolderLookup.Provider lookup) {
        return providers.stream().map(v -> v.entrySet(lookup))
                .flatMap(Collection::stream)
                .collect(distinctByKeyToSet(Map.Entry::getKey))
                .stream()
                .map(Map.Entry::getValue).collect(Collectors.toSet());
    }

    @Nonnull
    public Set<Map.Entry<K, V>> entrySet(HolderLookup.Provider lookup) {
        return providers.stream().map(v -> v.entrySet(lookup)).flatMap(Set::stream)
                .collect(distinctByKeyToSet(Map.Entry::getKey));
    }

    public static <T, K> Collector<T, ?, Set<T>> distinctByKeyToSet(Function<? super T, ? extends K> keyExtractor) {
        return Collector.of(
                HashMap<K, T>::new,
                (map, item) -> map.putIfAbsent(keyExtractor.apply(item), item),
                (left, right) -> {
                    right.forEach(left::putIfAbsent);
                    return left;
                },
                map -> new HashSet<>(map.values()),
                Collector.Characteristics.UNORDERED
        );
    }

    public K getKey(HolderLookup.Provider lookup, V value) {
        return providers.stream().map(p -> p.getKey(lookup, value)).filter(Objects::nonNull).findFirst().orElse(null);
    }
}
