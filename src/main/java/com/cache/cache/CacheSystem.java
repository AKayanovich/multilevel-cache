package com.cache.cache;

import com.cache.entity.CacheStats;

import java.util.Optional;

public interface CacheSystem {

    Optional<String> get(String key);

    void put(String key, String value);

    void invalidate(String key);

    CacheStats getStats();
}
