package com.cache.strategy;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class TtlEvictionStrategy implements EvictionStrategy {

    private final long ttlMillis;
    private final Map<String, TtlEntry> store;

    public TtlEvictionStrategy(long ttlSeconds) {
        this.ttlMillis = ttlSeconds * 1000;
        this.store = new HashMap<>();
    }

    @Override
    public Optional<String> get(String key) {
        TtlEntry entry = store.get(key);
        if (entry == null || entry.isExpired()) {
            store.remove(key);
            return Optional.empty();
        }
        return Optional.of(entry.value);
    }

    @Override
    public void put(String key, String value) {
        store.put(key, new TtlEntry(value, ttlMillis));
    }

    @Override
    public void remove(String key) {
        store.remove(key);
    }

    @Override
    public boolean containsKey(String key) {
        TtlEntry entry = store.get(key);
        if (entry == null || entry.isExpired()) {
            store.remove(key);
            return false;
        }
        return true;
    }

    @Override
    public int size() {
        return (int) store.values().stream()
                .filter(e -> !e.isExpired())
                .count();
    }

    private static class TtlEntry {
        final String value;
        final long expiryTime;

        TtlEntry(String value, long ttlMillis) {
            this.value = value;
            this.expiryTime = System.currentTimeMillis() + ttlMillis;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }
}
