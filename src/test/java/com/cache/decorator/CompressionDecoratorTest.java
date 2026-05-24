package com.cache.decorator;

import com.cache.cache.CacheSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CompressionDecoratorTest {

    @Mock
    private CacheSystem inner;

    private CompressionDecorator decorator;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        decorator = new CompressionDecorator(inner);
    }

    @Test
    void put_compressesValueBeforeStoring() {
        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);

        decorator.put("key", "hello world");

        verify(inner).put(eq("key"), valueCaptor.capture());
        assertNotEquals("hello world", valueCaptor.getValue());
    }

    @Test
    void get_decompressesValueAfterRetrieving() {
        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
        decorator.put("key", "hello world");
        verify(inner).put(eq("key"), valueCaptor.capture());

        when(inner.get("key")).thenReturn(Optional.of(valueCaptor.getValue()));

        Optional<String> result = decorator.get("key");

        assertTrue(result.isPresent());
        assertEquals("hello world", result.get());
    }

    @Test
    void get_emptyFromInner_returnsEmpty() {
        when(inner.get("key")).thenReturn(Optional.empty());

        Optional<String> result = decorator.get("key");

        assertFalse(result.isPresent());
    }

    @Test
    void roundTrip_largeValue_correctlyCompressedAndDecompressed() {
        String largeValue = "data".repeat(1000);
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);

        decorator.put("big", largeValue);
        verify(inner).put(eq("big"), captor.capture());

        String compressed = captor.getValue();
        when(inner.get("big")).thenReturn(Optional.of(compressed));

        Optional<String> result = decorator.get("big");
        assertTrue(result.isPresent());
        assertEquals(largeValue, result.get());
    }

    @Test
    void put_compressedValueShorterThanOriginal_forLargeInput() {
        String largeValue = "a".repeat(500);
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);

        decorator.put("key", largeValue);
        verify(inner).put(eq("key"), captor.capture());

        assertTrue(captor.getValue().length() < largeValue.length());
    }
}
