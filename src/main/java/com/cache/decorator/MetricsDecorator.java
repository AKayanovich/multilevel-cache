package com.cache.decorator;

import com.cache.cache.CacheSystem;
import com.cache.entity.CacheStats;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class MetricsDecorator extends CacheDecorator {

    private static final Logger log = LoggerFactory.getLogger(MetricsDecorator.class);

    private final CacheStats stats = new CacheStats();

    public MetricsDecorator(CacheSystem wrapped) {
        super(wrapped);
    }

    @Override
    public Optional<String> get(String key) {
        stats.setTotalRequests(stats.getTotalRequests() + 1);
        Optional<String> value = super.get(key);
        if (value.isPresent()) {
            stats.setHits(stats.getHits() + 1);
        } else {
            stats.setMisses(stats.getMisses() + 1);
        }
        return value;
    }

    @Override
    public void put(String key, String value) {
        super.put(key, value);
    }

    @Override
    public void invalidate(String key) {
        stats.setEvictions(stats.getEvictions() + 1);
        super.invalidate(key);
    }

    @Override
    public CacheStats getStats() {
        log.info("Performance report: {}", stats);
        return stats;
    }
}
