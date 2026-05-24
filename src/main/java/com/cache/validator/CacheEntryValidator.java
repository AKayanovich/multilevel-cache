package com.cache.validator;

import com.cache.exception.ValidationException;

public class CacheEntryValidator {

    private static final int MAX_KEY_LENGTH = 255;
    private static final int MAX_VALUE_LENGTH = 65535;

    public void validateKey(String key) {
        if (key == null || key.isBlank()) {
            throw new ValidationException("Cache key must not be blank");
        }
        if (key.length() > MAX_KEY_LENGTH) {
            throw new ValidationException(
                    "Cache key length exceeds maximum of " + MAX_KEY_LENGTH + " characters");
        }
    }

    public void validateValue(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Cache value must not be blank");
        }
        if (value.length() > MAX_VALUE_LENGTH) {
            throw new ValidationException(
                    "Cache value length exceeds maximum of " + MAX_VALUE_LENGTH + " characters");
        }
    }

    public void validateKeyValue(String key, String value) {
        validateKey(key);
        validateValue(value);
    }

    public boolean isValidKey(String key) {
        try {
            validateKey(key);
            return true;
        } catch (ValidationException e) {
            return false;
        }
    }

    public boolean isValidKeyValue(String key, String value) {
        try {
            validateKeyValue(key, value);
            return true;
        } catch (ValidationException e) {
            return false;
        }
    }
}
