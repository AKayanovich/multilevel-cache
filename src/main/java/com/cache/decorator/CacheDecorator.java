package com.cache.decorator;

import com.cache.cache.CacheSystem;
import com.cache.entity.CacheStats;

import java.util.Optional;

public abstract class CacheDecorator implements CacheSystem {

    protected final CacheSystem wrapped;

    protected CacheDecorator(CacheSystem wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public Optional<String> get(String key) {
        return wrapped.get(key);
    }

    @Override
    public void put(String key, String value) {
        wrapped.put(key, value);
    }

    @Override
    public void invalidate(String key) {
        wrapped.invalidate(key);
    }

    @Override
    public CacheStats getStats() {
        return wrapped.getStats();
    }
}
