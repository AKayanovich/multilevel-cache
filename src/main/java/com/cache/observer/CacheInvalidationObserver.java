package com.cache.observer;

public interface CacheInvalidationObserver {

    void onInvalidation(CacheInvalidationEvent event);
}
