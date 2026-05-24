package com.cache.validator;

import com.cache.entity.CacheConfig;
import com.cache.exception.ValidationException;

import java.util.Arrays;
import java.util.List;

public class CacheConfigValidator {

    private static final List<String> VALID_STRATEGIES = Arrays.asList("LRU", "LFU", "TTL");
    private static final List<Integer> VALID_LEVELS = Arrays.asList(1, 2, 3);
    private static final int MIN_CAPACITY = 1;
    private static final long MIN_TTL = 0;

    public void validate(CacheConfig config) {
        if (config == null) {
            throw new ValidationException("CacheConfig must not be null");
        }
        if (!VALID_LEVELS.contains(config.getLevel())) {
            throw new ValidationException(
                    "Invalid cache level: " + config.getLevel() + ". Must be one of " + VALID_LEVELS);
        }
        if (config.getStrategyType() == null || config.getStrategyType().isBlank()) {
            throw new ValidationException("Strategy type must not be blank");
        }
        if (!VALID_STRATEGIES.contains(config.getStrategyType().toUpperCase())) {
            throw new ValidationException(
                    "Invalid strategy: " + config.getStrategyType() + ". Must be one of " + VALID_STRATEGIES);
        }
        if (config.getCapacity() < MIN_CAPACITY) {
            throw new ValidationException(
                    "Capacity must be >= " + MIN_CAPACITY + ", got: " + config.getCapacity());
        }
        if (config.getTtlSeconds() < MIN_TTL) {
            throw new ValidationException(
                    "TTL must be >= " + MIN_TTL + ", got: " + config.getTtlSeconds());
        }
    }

    public boolean isValid(CacheConfig config) {
        try {
            validate(config);
            return true;
        } catch (ValidationException e) {
            return false;
        }
    }
}
