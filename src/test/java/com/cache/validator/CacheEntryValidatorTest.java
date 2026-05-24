package com.cache.validator;

import com.cache.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CacheEntryValidatorTest {

    private CacheEntryValidator validator;

    @BeforeEach
    void setUp() {
        validator = new CacheEntryValidator();
    }

    @Test
    void validateKey_validKey_noException() {
        assertDoesNotThrow(() -> validator.validateKey("user:1"));
    }

    @Test
    void validateKey_nullKey_throwsValidationException() {
        assertThrows(ValidationException.class, () -> validator.validateKey(null));
    }

    @Test
    void validateKey_blankKey_throwsValidationException() {
        assertThrows(ValidationException.class, () -> validator.validateKey("   "));
    }

    @Test
    void validateKey_emptyKey_throwsValidationException() {
        assertThrows(ValidationException.class, () -> validator.validateKey(""));
    }

    @Test
    void validateKey_tooLongKey_throwsValidationException() {
        String longKey = "k".repeat(256);
        assertThrows(ValidationException.class, () -> validator.validateKey(longKey));
    }

    @Test
    void validateValue_validValue_noException() {
        assertDoesNotThrow(() -> validator.validateValue("John Doe"));
    }

    @Test
    void validateValue_nullValue_throwsValidationException() {
        assertThrows(ValidationException.class, () -> validator.validateValue(null));
    }

    @Test
    void validateValue_blankValue_throwsValidationException() {
        assertThrows(ValidationException.class, () -> validator.validateValue("  "));
    }

    @Test
    void validateKeyValue_validPair_noException() {
        assertDoesNotThrow(() -> validator.validateKeyValue("user:1", "John Doe"));
    }

    @Test
    void validateKeyValue_invalidKey_throwsValidationException() {
        assertThrows(ValidationException.class, () -> validator.validateKeyValue("", "value"));
    }

    @Test
    void validateKeyValue_invalidValue_throwsValidationException() {
        assertThrows(ValidationException.class, () -> validator.validateKeyValue("key", ""));
    }

    @Test
    void isValidKey_validKey_returnsTrue() {
        assertTrue(validator.isValidKey("product:42"));
    }

    @Test
    void isValidKey_nullKey_returnsFalse() {
        assertFalse(validator.isValidKey(null));
    }

    @Test
    void isValidKeyValue_validPair_returnsTrue() {
        assertTrue(validator.isValidKeyValue("session:abc", "token123"));
    }

    @Test
    void isValidKeyValue_emptyValue_returnsFalse() {
        assertFalse(validator.isValidKeyValue("key", ""));
    }
}
