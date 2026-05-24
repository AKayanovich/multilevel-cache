package com.cache.strategy;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class LruEvictionStrategy implements EvictionStrategy {

    private final int capacity;
    private final LinkedHashMap<String, String> store;

    public LruEvictionStrategy(int capacity) {
        this.capacity = capacity;
        this.store = new LinkedHashMap<String, String>(capacity, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                return size() > capacity;
            }
        };
    }

    @Override
    public Optional<String> get(String key) {
        return Optional.ofNullable(store.get(key));
    }

    @Override
    public void put(String key, String value) {
        store.put(key, value);
    }

    @Override
    public void remove(String key) {
        store.remove(key);
    }

    @Override
    public boolean containsKey(String key) {
        return store.containsKey(key);
    }

    @Override
    public int size() {
        return store.size();
    }

    public int getCapacity() {
        return capacity;
    }
}
