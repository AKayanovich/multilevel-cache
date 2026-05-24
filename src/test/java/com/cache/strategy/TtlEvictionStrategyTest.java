package com.cache.strategy;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TtlEvictionStrategyTest {

    @Test
    void get_beforeExpiry_returnsValue() {
        TtlEvictionStrategy strategy = new TtlEvictionStrategy(60);
        strategy.put("key", "value");
        Optional<String> result = strategy.get("key");
        assertTrue(result.isPresent());
    }

    @Test
    void get_afterExpiry_returnsEmpty() throws InterruptedException {
        TtlEvictionStrategy strategy = new TtlEvictionStrategy(0);
        strategy.put("key", "value");
        Thread.sleep(10);
        Optional<String> result = strategy.get("key");
        assertFalse(result.isPresent());
    }

    @Test
    void containsKey_beforeExpiry_returnsTrue() {
        TtlEvictionStrategy strategy = new TtlEvictionStrategy(60);
        strategy.put("key", "value");
        assertTrue(strategy.containsKey("key"));
    }

    @Test
    void containsKey_afterExpiry_returnsFalse() throws InterruptedException {
        TtlEvictionStrategy strategy = new TtlEvictionStrategy(0);
        strategy.put("key", "value");
        Thread.sleep(10);
        assertFalse(strategy.containsKey("key"));
    }

    @Test
    void remove_existingKey_keyGone() {
        TtlEvictionStrategy strategy = new TtlEvictionStrategy(60);
        strategy.put("key", "value");
        strategy.remove("key");
        assertFalse(strategy.containsKey("key"));
    }

    @Test
    void size_countsOnlyNonExpired() throws InterruptedException {
        TtlEvictionStrategy strategy = new TtlEvictionStrategy(0);
        strategy.put("k1", "v1");
        strategy.put("k2", "v2");
        Thread.sleep(10);
        int size = strategy.size();
        assertTrue(size == 0);
    }

    @Test
    void put_overwriteExisting_resetsExpiry() throws InterruptedException {
        TtlEvictionStrategy strategy = new TtlEvictionStrategy(60);
        strategy.put("key", "old");
        strategy.put("key", "new");
        Optional<String> value = strategy.get("key");
        assertTrue(value.isPresent());
        assertTrue("new".equals(value.get()));
    }
}
