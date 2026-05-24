package com.cache.chain;

import com.cache.cache.L1Cache;
import com.cache.cache.L2Cache;
import com.cache.cache.L3Cache;
import com.cache.observer.CacheInvalidationNotifier;
import com.cache.proxy.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CacheChainTest {

    @Mock
    private DataSource dataSource;

    private CacheChain chain;
    private CacheLevelHandler l1Handler;
    private CacheLevelHandler l2Handler;
    private CacheLevelHandler l3Handler;
    private DatabaseHandler dbHandler;
    private CacheInvalidationNotifier notifier;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        notifier = new CacheInvalidationNotifier();
        l1Handler = new CacheLevelHandler(new L1Cache());
        l2Handler = new CacheLevelHandler(new L2Cache());
        l3Handler = new CacheLevelHandler(new L3Cache());
        dbHandler = new DatabaseHandler(dataSource);

        notifier.subscribe(l1Handler);
        notifier.subscribe(l2Handler);
        notifier.subscribe(l3Handler);
        notifier.subscribe(dbHandler);

        List<CacheHandler> handlers = Arrays.asList(l1Handler, l2Handler, l3Handler, dbHandler);
        chain = new CacheChain(handlers, notifier);
    }

    @Test
    void get_afterPut_returnsValue() {
        chain.put("key", "value");
        Optional<String> result = chain.get("key");
        assertTrue(result.isPresent());
        assertEquals("value", result.get());
    }

    @Test
    void get_cacheMissAllLevels_loadsFromDb() {
        when(dataSource.load("db:key")).thenReturn(Optional.of("db_value"));

        Optional<String> result = chain.get("db:key");

        assertTrue(result.isPresent());
        assertEquals("db_value", result.get());
        verify(dataSource).load("db:key");
    }

    @Test
    void get_notInCacheOrDb_returnsEmpty() {
        when(dataSource.load("missing")).thenReturn(Optional.empty());

        Optional<String> result = chain.get("missing");

        assertFalse(result.isPresent());
    }

    @Test
    void invalidate_removesKeyFromAllLevels() {
        chain.put("key", "value");
        chain.invalidate("key");

        when(dataSource.load("key")).thenReturn(Optional.empty());

        Optional<String> result = chain.get("key");
        assertFalse(result.isPresent());
    }

    @Test
    void get_dbHit_populatesUpperLevelsOnSubsequentCall() {
        when(dataSource.load("lazy:key")).thenReturn(Optional.of("lazy_value"));

        chain.get("lazy:key");
        chain.get("lazy:key");

        verify(dataSource).load("lazy:key");
    }

    @Test
    void put_storesInAllLevels() {
        chain.put("shared:key", "shared_value");

        assertTrue(l1Handler.getCacheLevel().containsKey("shared:key"));
        assertTrue(l2Handler.getCacheLevel().containsKey("shared:key"));
        assertTrue(l3Handler.getCacheLevel().containsKey("shared:key"));
    }
}
