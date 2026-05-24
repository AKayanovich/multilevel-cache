package com.cache.cache;

import com.cache.strategy.LfuEvictionStrategy;

public class L2Cache extends CacheLevel {

    public static final int DEFAULT_CAPACITY = 500;

    public L2Cache() {
        super(2, new LfuEvictionStrategy(DEFAULT_CAPACITY));
    }

    public L2Cache(int capacity) {
        super(2, new LfuEvictionStrategy(capacity));
    }
}
