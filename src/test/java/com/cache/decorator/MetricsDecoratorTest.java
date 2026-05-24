package com.cache.decorator;

import com.cache.cache.CacheSystem;
import com.cache.entity.CacheStats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class MetricsDecoratorTest {

    @Mock
    private CacheSystem inner;

    private MetricsDecorator decorator;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        decorator = new MetricsDecorator(inner);
    }

    @Test
    void get_hit_incrementsHitsAndTotalRequests() {
        when(inner.get("key")).thenReturn(Optional.of("value"));

        decorator.get("key");

        CacheStats stats = decorator.getStats();
        assertEquals(1, stats.getHits());
        assertEquals(0, stats.getMisses());
        assertEquals(1, stats.getTotalRequests());
    }

    @Test
    void get_miss_incrementsMissesAndTotalRequests() {
        when(inner.get("key")).thenReturn(Optional.empty());

        decorator.get("key");

        CacheStats stats = decorator.getStats();
        assertEquals(0, stats.getHits());
        assertEquals(1, stats.getMisses());
        assertEquals(1, stats.getTotalRequests());
    }

    @Test
    void invalidate_incrementsEvictions() {
        decorator.invalidate("key");

        CacheStats stats = decorator.getStats();
        assertEquals(1, stats.getEvictions());
    }

    @Test
    void multipleGets_statsAccumulateCorrectly() {
        when(inner.get("hit")).thenReturn(Optional.of("value"));
        when(inner.get("miss")).thenReturn(Optional.empty());

        decorator.get("hit");
        decorator.get("hit");
        decorator.get("hit");
        decorator.get("miss");
        decorator.get("miss");

        CacheStats stats = decorator.getStats();
        assertEquals(3, stats.getHits());
        assertEquals(2, stats.getMisses());
        assertEquals(5, stats.getTotalRequests());
    }

    @Test
    void freshDecorator_statsAreAllZero() {
        CacheStats stats = decorator.getStats();
        assertEquals(0, stats.getHits());
        assertEquals(0, stats.getMisses());
        assertEquals(0, stats.getEvictions());
        assertEquals(0, stats.getTotalRequests());
    }
}
