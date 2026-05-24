package com.cache.cache;

import com.cache.strategy.EvictionStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class CacheLevel {

    private static final Logger log = LoggerFactory.getLogger(CacheLevel.class);

    private final int levelNumber;
    private final EvictionStrategy strategy;

    public CacheLevel(int levelNumber, EvictionStrategy strategy) {
        this.levelNumber = levelNumber;
        this.strategy = strategy;
    }

    public Optional<String> get(String key) {
        Optional<String> value = strategy.get(key);
        if (value.isPresent()) {
            log.debug("[L{}] HIT  key='{}'", levelNumber, key);
        } else {
            log.debug("[L{}] MISS key='{}'", levelNumber, key);
        }
        return value;
    }

    public void put(String key, String value) {
        log.debug("[L{}] PUT  key='{}' value='{}'", levelNumber, key, value);
        strategy.put(key, value);
    }

    public void remove(String key) {
        log.debug("[L{}] DEL  key='{}'", levelNumber, key);
        strategy.remove(key);
    }

    public boolean containsKey(String key) {
        return strategy.containsKey(key);
    }

    public int size() {
        return strategy.size();
    }

    public int getLevelNumber() {
        return levelNumber;
    }
}
