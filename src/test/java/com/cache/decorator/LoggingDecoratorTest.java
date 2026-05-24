package com.cache.decorator;

import com.cache.cache.CacheSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoggingDecoratorTest {

    @Mock
    private CacheSystem inner;

    private LoggingDecorator decorator;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        decorator = new LoggingDecorator(inner);
    }

    @Test
    void get_delegatesToInner_returnsValue() {
        when(inner.get("key")).thenReturn(Optional.of("value"));

        Optional<String> result = decorator.get("key");

        assertTrue(result.isPresent());
        assertEquals("value", result.get());
        verify(inner).get("key");
    }

    @Test
    void get_miss_returnsEmpty() {
        when(inner.get("key")).thenReturn(Optional.empty());

        Optional<String> result = decorator.get("key");

        assertFalse(result.isPresent());
        verify(inner).get("key");
    }

    @Test
    void put_delegatesToInner() {
        decorator.put("key", "value");
        verify(inner).put("key", "value");
    }

    @Test
    void invalidate_delegatesToInner() {
        decorator.invalidate("key");
        verify(inner).invalidate("key");
    }
}
