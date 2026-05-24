package com.cache.strategy;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class LfuEvictionStrategy implements EvictionStrategy {

    private final int capacity;
    private final Map<String, String> values;
    private final Map<String, Integer> frequencies;

    public LfuEvictionStrategy(int capacity) {
        this.capacity = capacity;
        this.values = new HashMap<>();
        this.frequencies = new HashMap<>();
    }

    @Override
    public Optional<String> get(String key) {
        if (!values.containsKey(key)) {
            return Optional.empty();
        }
        frequencies.merge(key, 1, Integer::sum);
        return Optional.of(values.get(key));
    }

    @Override
    public void put(String key, String value) {
        if (values.containsKey(key)) {
            values.put(key, value);
            frequencies.merge(key, 1, Integer::sum);
            return;
        }
        if (values.size() >= capacity) {
            evictLeastFrequent();
        }
        values.put(key, value);
        frequencies.put(key, 1);
    }

    @Override
    public void remove(String key) {
        values.remove(key);
        frequencies.remove(key);
    }

    @Override
    public boolean containsKey(String key) {
        return values.containsKey(key);
    }

    @Override
    public int size() {
        return values.size();
    }

    private void evictLeastFrequent() {
        frequencies.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .ifPresent(k -> {
                    values.remove(k);
                    frequencies.remove(k);
                });
    }
}
