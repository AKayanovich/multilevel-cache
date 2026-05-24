package com.cache.chain;

import com.cache.observer.CacheInvalidationEvent;
import com.cache.observer.CacheInvalidationObserver;
import com.cache.proxy.DataSource;

import java.util.Optional;

public class DatabaseHandler extends CacheHandler implements CacheInvalidationObserver {

    private final DataSource dataSource;

    public DatabaseHandler(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<String> handle(String key) {
        return dataSource.load(key);
    }

    @Override
    public void store(String key, String value) {
        dataSource.save(key, value);
    }

    @Override
    public void evict(String key) {
        dataSource.delete(key);
    }

    @Override
    public void onInvalidation(CacheInvalidationEvent event) {
        dataSource.delete(event.getKey());
    }
}
