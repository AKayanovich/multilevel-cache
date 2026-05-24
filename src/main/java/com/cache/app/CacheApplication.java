package com.cache.app;

import com.cache.cache.CacheSystem;
import com.cache.cache.L1Cache;
import com.cache.cache.L2Cache;
import com.cache.cache.L3Cache;
import com.cache.chain.CacheChain;
import com.cache.chain.CacheHandler;
import com.cache.chain.CacheLevelHandler;
import com.cache.chain.DatabaseHandler;
import com.cache.decorator.CompressionDecorator;
import com.cache.decorator.LoggingDecorator;
import com.cache.decorator.MetricsDecorator;
import com.cache.entity.CacheConfig;
import com.cache.observer.CacheInvalidationNotifier;
import com.cache.proxy.DatabaseProxy;
import com.cache.reader.CacheConfigReader;
import com.cache.reader.CacheDataReader;
import com.cache.strategy.EvictionStrategyFactory;
import com.cache.cache.CacheLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CacheApplication {

    private static final Logger log = LoggerFactory.getLogger(CacheApplication.class);

    private final CacheSystem cacheSystem;
    private final MetricsDecorator metricsDecorator;

    public CacheApplication(boolean useRealDatabase) {
        log.info("=== Initializing Multi-Level Cache System ===");

        List<CacheConfig> configs = loadConfigs();

        CacheInvalidationNotifier notifier = new CacheInvalidationNotifier();
        List<CacheHandler> handlers = buildHandlers(configs, notifier, useRealDatabase);

        CacheChain chain = new CacheChain(handlers, notifier);

        MetricsDecorator metrics = new MetricsDecorator(chain);
        LoggingDecorator logging = new LoggingDecorator(metrics);
        CompressionDecorator compression = new CompressionDecorator(logging);

        this.metricsDecorator = metrics;
        this.cacheSystem = compression;

        log.info("=== Cache System Ready ===");
    }

    private List<CacheConfig> loadConfigs() {
        CacheConfigReader reader = new CacheConfigReader();
        log.info("Reading cache configuration from file...");
        List<CacheConfig> configs = reader.read("data/cache_config.txt");
        log.info("Loaded {} valid cache configs", configs.size());
        return configs;
    }

    private List<CacheHandler> buildHandlers(List<CacheConfig> configs,
                                              CacheInvalidationNotifier notifier,
                                              boolean useRealDatabase) {
        EvictionStrategyFactory factory = new EvictionStrategyFactory();

        List<CacheHandler> handlers = new ArrayList<>();

        for (CacheConfig config : configs) {
            CacheLevel level = new CacheLevel(
                    config.getLevel(),
                    factory.create(config.getStrategyType(), config.getCapacity(), config.getTtlSeconds())
            );
            CacheLevelHandler handler = new CacheLevelHandler(level);
            notifier.subscribe(handler);
            handlers.add(handler);
        }

        if (handlers.isEmpty()) {
            log.warn("No valid configs found, using default L1/L2/L3");
            handlers.add(createDefaultHandlers(notifier));
        }

        if (useRealDatabase) {
            DatabaseHandler dbHandler = new DatabaseHandler(new DatabaseProxy());
            notifier.subscribe(dbHandler);
            handlers.add(dbHandler);
        }

        return handlers;
    }

    private CacheLevelHandler createDefaultHandlers(CacheInvalidationNotifier notifier) {
        CacheLevelHandler l1 = new CacheLevelHandler(new L1Cache());
        CacheLevelHandler l2 = new CacheLevelHandler(new L2Cache());
        CacheLevelHandler l3 = new CacheLevelHandler(new L3Cache());
        notifier.subscribe(l1);
        notifier.subscribe(l2);
        notifier.subscribe(l3);
        l1.setNext(l2);
        l2.setNext(l3);
        return l1;
    }

    public void loadInitialData() {
        log.info("=== Loading Initial Data from File ===");
        CacheDataReader reader = new CacheDataReader();
        List<Map.Entry<String, String>> entries = reader.read("data/cache_data.txt");
        for (Map.Entry<String, String> entry : entries) {
            cacheSystem.put(entry.getKey(), entry.getValue());
        }
        log.info("Loaded {} valid entries into cache", entries.size());
    }

    public Optional<String> get(String key) {
        return cacheSystem.get(key);
    }

    public void put(String key, String value) {
        cacheSystem.put(key, value);
    }

    public void invalidate(String key) {
        cacheSystem.invalidate(key);
    }

    public void printStats() {
        log.info("=== Cache Performance Stats ===");
        metricsDecorator.getStats();
    }
}
