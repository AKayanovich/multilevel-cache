package com.cache.decorator;

import com.cache.cache.CacheSystem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class LoggingDecorator extends CacheDecorator {

    private static final Logger log = LoggerFactory.getLogger(LoggingDecorator.class);

    public LoggingDecorator(CacheSystem wrapped) {
        super(wrapped);
    }

    @Override
    public Optional<String> get(String key) {
        log.info(">>> GET key='{}'", key);
        long start = System.currentTimeMillis();
        Optional<String> value = super.get(key);
        long elapsed = System.currentTimeMillis() - start;
        if (value.isPresent()) {
            log.info("<<< GET key='{}' => found in {}ms", key, elapsed);
        } else {
            log.info("<<< GET key='{}' => not found in {}ms", key, elapsed);
        }
        return value;
    }

    @Override
    public void put(String key, String value) {
        log.info(">>> PUT key='{}' value='{}'", key, value);
        super.put(key, value);
        log.info("<<< PUT key='{}' done", key);
    }

    @Override
    public void invalidate(String key) {
        log.info(">>> INVALIDATE key='{}'", key);
        super.invalidate(key);
        log.info("<<< INVALIDATE key='{}' done", key);
    }
}
