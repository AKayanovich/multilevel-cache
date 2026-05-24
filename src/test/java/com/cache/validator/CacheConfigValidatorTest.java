package com.cache.validator;

import com.cache.entity.CacheConfig;
import com.cache.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CacheConfigValidatorTest {

    private CacheConfigValidator validator;

    @BeforeEach
    void setUp() {
        validator = new CacheConfigValidator();
    }

    @Test
    void validate_validLruConfig_noException() {
        CacheConfig config = new CacheConfig(1, "LRU", 100, 300);
        assertDoesNotThrow(() -> validator.validate(config));
    }

    @Test
    void validate_validLfuConfig_noException() {
        CacheConfig config = new CacheConfig(2, "LFU", 500, 600);
        assertDoesNotThrow(() -> validator.validate(config));
    }

    @Test
    void validate_validTtlConfig_noException() {
        CacheConfig config = new CacheConfig(3, "TTL", 1000, 3600);
        assertDoesNotThrow(() -> validator.validate(config));
    }

    @Test
    void validate_nullConfig_throwsValidationException() {
        assertThrows(ValidationException.class, () -> validator.validate(null));
    }

    @Test
    void validate_invalidLevel_throwsValidationException() {
        CacheConfig config = new CacheConfig(4, "LRU", 100, 300);
        assertThrows(ValidationException.class, () -> validator.validate(config));
    }

    @Test
    void validate_unknownStrategy_throwsValidationException() {
        CacheConfig config = new CacheConfig(1, "FIFO", 100, 300);
        assertThrows(ValidationException.class, () -> validator.validate(config));
    }

    @Test
    void validate_blankStrategy_throwsValidationException() {
        CacheConfig config = new CacheConfig(1, "", 100, 300);
        assertThrows(ValidationException.class, () -> validator.validate(config));
    }

    @Test
    void validate_negativeCapacity_throwsValidationException() {
        CacheConfig config = new CacheConfig(1, "LRU", -10, 300);
        assertThrows(ValidationException.class, () -> validator.validate(config));
    }

    @Test
    void validate_zeroCapacity_throwsValidationException() {
        CacheConfig config = new CacheConfig(1, "LRU", 0, 300);
        assertThrows(ValidationException.class, () -> validator.validate(config));
    }

    @Test
    void validate_negativeTtl_throwsValidationException() {
        CacheConfig config = new CacheConfig(1, "LRU", 100, -1);
        assertThrows(ValidationException.class, () -> validator.validate(config));
    }

    @Test
    void isValid_validConfig_returnsTrue() {
        CacheConfig config = new CacheConfig(1, "LRU", 100, 300);
        assertTrue(validator.isValid(config));
    }

    @Test
    void isValid_invalidConfig_returnsFalse() {
        CacheConfig config = new CacheConfig(99, "UNKNOWN", -5, -1);
        assertFalse(validator.isValid(config));
    }

    @Test
    void validate_lowercaseStrategy_noException() {
        CacheConfig config = new CacheConfig(1, "lru", 100, 300);
        assertDoesNotThrow(() -> validator.validate(config));
    }
}
