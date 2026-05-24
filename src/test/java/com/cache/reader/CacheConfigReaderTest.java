package com.cache.reader;

import com.cache.entity.CacheConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CacheConfigReaderTest {

    private CacheConfigReader reader;

    @BeforeEach
    void setUp() {
        reader = new CacheConfigReader();
    }

    @Test
    void read_validFile_returnsOnlyValidConfigs() {
        List<CacheConfig> configs = reader.read("data/cache_config.txt");
        assertFalse(configs.isEmpty());
        assertEquals(3, configs.size());
    }

    @Test
    void read_validFile_correctLevels() {
        List<CacheConfig> configs = reader.read("data/cache_config.txt");
        assertEquals(1, configs.get(0).getLevel());
        assertEquals(2, configs.get(1).getLevel());
        assertEquals(3, configs.get(2).getLevel());
    }

    @Test
    void read_validFile_correctStrategies() {
        List<CacheConfig> configs = reader.read("data/cache_config.txt");
        assertEquals("LRU", configs.get(0).getStrategyType());
        assertEquals("LFU", configs.get(1).getStrategyType());
        assertEquals("TTL", configs.get(2).getStrategyType());
    }

    @Test
    void read_validFile_correctCapacities() {
        List<CacheConfig> configs = reader.read("data/cache_config.txt");
        assertEquals(100, configs.get(0).getCapacity());
        assertEquals(500, configs.get(1).getCapacity());
        assertEquals(1000, configs.get(2).getCapacity());
    }

    @Test
    void read_nonExistentFile_throwsException() {
        assertThrows(Exception.class, () -> reader.read("data/nonexistent.txt"));
    }
}
