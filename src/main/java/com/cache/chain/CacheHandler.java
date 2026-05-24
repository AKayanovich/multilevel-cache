package com.cache.chain;

import java.util.Optional;

public abstract class CacheHandler {

    private CacheHandler next;

    public CacheHandler setNext(CacheHandler next) {
        this.next = next;
        return next;
    }

    public abstract Optional<String> handle(String key);

    public abstract void store(String key, String value);

    public abstract void evict(String key);

    protected Optional<String> passToNext(String key) {
        if (next != null) {
            return next.handle(key);
        }
        return Optional.empty();
    }

    protected void storeInNext(String key, String value) {
        if (next != null) {
            next.store(key, value);
        }
    }
}
