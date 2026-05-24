package com.cache.strategy;

import com.cache.exception.ValidationException;

public class EvictionStrategyFactory {

    public EvictionStrategy create(String strategyType, int capacity, long ttlSeconds) {
        if (strategyType == null) {
            throw new ValidationException("Strategy type must not be null");
        }
        switch (strategyType.toUpperCase()) {
            case "LRU":
                return new LruEvictionStrategy(capacity);
            case "LFU":
                return new LfuEvictionStrategy(capacity);
            case "TTL":
                return new TtlEvictionStrategy(ttlSeconds);
            default:
                throw new ValidationException("Unknown eviction strategy: " + strategyType);
        }
    }
}
