package com.cache.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class CacheInvalidationNotifier {

    private static final Logger log = LoggerFactory.getLogger(CacheInvalidationNotifier.class);

    private final List<CacheInvalidationObserver> observers = new ArrayList<>();

    public void subscribe(CacheInvalidationObserver observer) {
        observers.add(observer);
        log.debug("Observer subscribed: {}", observer.getClass().getSimpleName());
    }

    public void unsubscribe(CacheInvalidationObserver observer) {
        observers.remove(observer);
        log.debug("Observer unsubscribed: {}", observer.getClass().getSimpleName());
    }

    public void notifyInvalidation(CacheInvalidationEvent event) {
        log.info("Broadcasting invalidation event for key: '{}'  to {} observers",
                event.getKey(), observers.size());
        for (CacheInvalidationObserver observer : observers) {
            observer.onInvalidation(event);
        }
    }
}
