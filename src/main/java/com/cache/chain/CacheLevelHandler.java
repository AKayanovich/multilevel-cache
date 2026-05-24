package com.cache.chain;

import com.cache.cache.CacheLevel;
import com.cache.observer.CacheInvalidationEvent;
import com.cache.observer.CacheInvalidationObserver;

import java.util.Optional;

public class CacheLevelHandler extends CacheHandler implements CacheInvalidationObserver {

    private final CacheLevel cacheLevel;

    public CacheLevelHandler(CacheLevel cacheLevel) {
        this.cacheLevel = cacheLevel;
    }

    @Override
    public Optional<String> handle(String key) {
        Optional<String> value = cacheLevel.get(key);
        if (value.isPresent()) {
            return value;
        }
        Optional<String> nextValue = passToNext(key);
        nextValue.ifPresent(v -> cacheLevel.put(key, v));
        return nextValue;
    }

    @Override
    public void store(String key, String value) {
        cacheLevel.put(key, value);
        storeInNext(key, value);
    }

    @Override
    public void evict(String key) {
        cacheLevel.remove(key);
    }

    @Override
    public void onInvalidation(CacheInvalidationEvent event) {
        cacheLevel.remove(event.getKey());
    }

    public CacheLevel getCacheLevel() {
        return cacheLevel;
    }
}
