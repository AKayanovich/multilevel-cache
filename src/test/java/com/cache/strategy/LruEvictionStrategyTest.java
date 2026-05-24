package com.cache.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LruEvictionStrategyTest {

    private LruEvictionStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new LruEvictionStrategy(3);
    }

    @Test
    void get_existingKey_returnsValue() {
        strategy.put("key1", "value1");
        Optional<String> result = strategy.get("key1");
        assertTrue(result.isPresent());
        assertEquals("value1", result.get());
    }

    @Test
    void get_missingKey_returnsEmpty() {
        Optional<String> result = strategy.get("missing");
        assertFalse(result.isPresent());
    }

    @Test
    void put_exceedsCapacity_evictsLeastRecentlyUsed() {
        strategy.put("a", "1");
        strategy.put("b", "2");
        strategy.put("c", "3");

        strategy.get("a");
        strategy.get("b");

        strategy.put("d", "4");

        assertFalse(strategy.containsKey("c"));
        assertTrue(strategy.containsKey("a"));
        assertTrue(strategy.containsKey("b"));
        assertTrue(strategy.containsKey("d"));
    }

    @Test
    void remove_existingKey_keyNoLongerPresent() {
        strategy.put("key1", "value1");
        strategy.remove("key1");
        assertFalse(strategy.containsKey("key1"));
    }

    @Test
    void size_afterPuts_returnsCorrectSize() {
        strategy.put("k1", "v1");
        strategy.put("k2", "v2");
        assertEquals(2, strategy.size());
    }

    @Test
    void put_updateExisting_valueIsUpdated() {
        strategy.put("key", "old");
        strategy.put("key", "new");
        assertEquals("new", strategy.get("key").get());
        assertEquals(1, strategy.size());
    }
}
