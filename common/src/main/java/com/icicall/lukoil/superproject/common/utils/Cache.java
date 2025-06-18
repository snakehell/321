package com.icicall.lukoil.superproject.common.utils;

import lombok.AccessLevel;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

//TODO: try to replace with Spring cache
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Cache<K, V> {
    Map<K, V> values;
    Function<? super K, ? extends V> mappingFunction;

    public Cache(@NonNull Function<? super K, ? extends V> mappingFunction) {
        values = new HashMap<>();
        this.mappingFunction = mappingFunction;
    }

    public Cache(@NonNull Map<K, V> values) {
        this.values = new HashMap<>(values);
        mappingFunction = null;
    }

    public Optional<V> find(K key) {
        if (mappingFunction == null || values.containsKey(key)) {
            return Optional.ofNullable(values.get(key));
        }

        V value = mappingFunction.apply(key);
        values.put(key, value);
        return Optional.ofNullable(value);
    }
}
