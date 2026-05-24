package com.cache.cache;

import com.cache.strategy.TtlEvictionStrategy;

public class L3Cache extends CacheLevel {

    public static final int DEFAULT_CAPACITY = 1000;
    public static final long DEFAULT_TTL_SECONDS = 3600;

    public L3Cache() {
        super(3, new TtlEvictionStrategy(DEFAULT_TTL_SECONDS));
    }

    public L3Cache(long ttlSeconds) {
        super(3, new TtlEvictionStrategy(ttlSeconds));
    }
}
