package com.cache.observer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class CacheInvalidationNotifierTest {

    @Mock
    private CacheInvalidationObserver observerA;

    @Mock
    private CacheInvalidationObserver observerB;

    private CacheInvalidationNotifier notifier;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        notifier = new CacheInvalidationNotifier();
    }

    @Test
    void notifyInvalidation_singleObserver_isNotified() {
        notifier.subscribe(observerA);
        CacheInvalidationEvent event = new CacheInvalidationEvent("key1");

        notifier.notifyInvalidation(event);

        verify(observerA).onInvalidation(event);
    }

    @Test
    void notifyInvalidation_multipleObservers_allNotified() {
        notifier.subscribe(observerA);
        notifier.subscribe(observerB);
        CacheInvalidationEvent event = new CacheInvalidationEvent("key1");

        notifier.notifyInvalidation(event);

        verify(observerA).onInvalidation(event);
        verify(observerB).onInvalidation(event);
    }

    @Test
    void notifyInvalidation_noObservers_noException() {
        CacheInvalidationEvent event = new CacheInvalidationEvent("key1");
        notifier.notifyInvalidation(event);
    }

    @Test
    void unsubscribe_removedObserver_notNotified() {
        notifier.subscribe(observerA);
        notifier.subscribe(observerB);
        notifier.unsubscribe(observerA);

        notifier.notifyInvalidation(new CacheInvalidationEvent("key1"));

        verify(observerA, never()).onInvalidation(any());
        verify(observerB).onInvalidation(any());
    }

    @Test
    void notifyInvalidation_multipleEvents_observerReceivesAll() {
        notifier.subscribe(observerA);

        notifier.notifyInvalidation(new CacheInvalidationEvent("key1"));
        notifier.notifyInvalidation(new CacheInvalidationEvent("key2"));
        notifier.notifyInvalidation(new CacheInvalidationEvent("key3"));

        verify(observerA, times(3)).onInvalidation(any());
    }

    @Test
    void notifyInvalidation_correctKeyPropagated() {
        notifier.subscribe(observerA);

        notifier.notifyInvalidation(new CacheInvalidationEvent("specific:key:123"));

        verify(observerA).onInvalidation(argThat(e -> "specific:key:123".equals(e.getKey())));
    }
}
