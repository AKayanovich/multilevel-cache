package com.cache.cache;

import com.cache.strategy.LruEvictionStrategy;

public class L1Cache extends CacheLevel {

    public static final int DEFAULT_CAPACITY = 100;

    public L1Cache() {
        super(1, new LruEvictionStrategy(DEFAULT_CAPACITY));
    }

    public L1Cache(int capacity) {
        super(1, new LruEvictionStrategy(capacity));
    }
}
