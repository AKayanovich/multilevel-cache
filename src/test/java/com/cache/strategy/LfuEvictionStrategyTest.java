package com.cache.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LfuEvictionStrategyTest {

    private LfuEvictionStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new LfuEvictionStrategy(3);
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
        assertFalse(strategy.get("nonexistent").isPresent());
    }

    @Test
    void put_exceedsCapacity_evictsLeastFrequentlyUsed() {
        strategy.put("a", "1");
        strategy.put("b", "2");
        strategy.put("c", "3");

        strategy.get("a");
        strategy.get("a");
        strategy.get("b");

        strategy.put("d", "4");

        assertFalse(strategy.containsKey("c"));
        assertTrue(strategy.containsKey("a"));
        assertTrue(strategy.containsKey("b"));
        assertTrue(strategy.containsKey("d"));
    }

    @Test
    void remove_existingKey_removedSuccessfully() {
        strategy.put("key", "value");
        strategy.remove("key");
        assertFalse(strategy.containsKey("key"));
    }

    @Test
    void size_returnsCorrectCount() {
        strategy.put("k1", "v1");
        strategy.put("k2", "v2");
        assertEquals(2, strategy.size());
    }

    @Test
    void put_updateExisting_doesNotIncreaseSize() {
        strategy.put("key", "old");
        strategy.put("key", "updated");
        assertEquals(1, strategy.size());
        assertEquals("updated", strategy.get("key").get());
    }

    @Test
    void get_incrementsFrequency_highFrequencyKeyKeptOnEviction() {
        strategy.put("rare", "1");
        strategy.put("common", "2");
        strategy.put("medium", "3");

        for (int i = 0; i < 10; i++) {
            strategy.get("common");
        }
        for (int i = 0; i < 5; i++) {
            strategy.get("medium");
        }

        strategy.put("new", "4");

        assertTrue(strategy.containsKey("common"));
        assertTrue(strategy.containsKey("medium"));
    }
}
