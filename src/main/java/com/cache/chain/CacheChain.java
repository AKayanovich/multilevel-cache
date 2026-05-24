package com.cache.chain;

import com.cache.cache.CacheSystem;
import com.cache.entity.CacheStats;
import com.cache.observer.CacheInvalidationEvent;
import com.cache.observer.CacheInvalidationNotifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class CacheChain implements CacheSystem {

    private static final Logger log = LoggerFactory.getLogger(CacheChain.class);

    private final CacheHandler head;
    private final List<CacheHandler> allHandlers;
    private final CacheInvalidationNotifier notifier;

    public CacheChain(List<CacheHandler> handlers, CacheInvalidationNotifier notifier) {
        if (handlers == null || handlers.isEmpty()) {
            throw new IllegalArgumentException("Handlers list must not be empty");
        }
        this.allHandlers = handlers;
        this.notifier = notifier;
        this.head = handlers.get(0);

        for (int i = 0; i < handlers.size() - 1; i++) {
            handlers.get(i).setNext(handlers.get(i + 1));
        }

        log.info("Cache chain assembled with {} handlers", handlers.size());
    }

    @Override
    public Optional<String> get(String key) {
        log.debug("Chain GET key='{}'", key);
        return head.handle(key);
    }

    @Override
    public void put(String key, String value) {
        log.debug("Chain PUT key='{}' value='{}'", key, value);
        head.store(key, value);
    }

    @Override
    public void invalidate(String key) {
        log.info("Chain INVALIDATE key='{}'", key);
        notifier.notifyInvalidation(new CacheInvalidationEvent(key));
    }

    @Override
    public CacheStats getStats() {
        return new CacheStats();
    }
}
