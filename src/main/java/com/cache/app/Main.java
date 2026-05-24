package com.cache.app;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        boolean useRealDb = args.length > 0 && "--with-db".equals(args[0]);

        CacheApplication app = new CacheApplication(useRealDb);
        app.loadInitialData();

        log.info("");
        log.info("=== Demo: Cache hit scenario (L1 hit after first PUT) ===");
        app.put("user:1", "John Doe");
        app.put("user:2", "Jane Smith");

        Optional<String> val1 = app.get("user:1");
        log.info("GET user:1 => {}", val1.orElse("NOT FOUND"));

        Optional<String> val2 = app.get("user:1");
        log.info("GET user:1 again => {}", val2.orElse("NOT FOUND"));

        log.info("");
        log.info("=== Demo: Cache miss scenario ===");
        Optional<String> missing = app.get("nonexistent:key");
        log.info("GET nonexistent:key => {}", missing.orElse("NOT FOUND"));

        log.info("");
        log.info("=== Demo: Invalidation via Observer pattern ===");
        app.put("session:abc", "token_secret_123");
        Optional<String> beforeInvalidate = app.get("session:abc");
        log.info("Before invalidate => {}", beforeInvalidate.orElse("NOT FOUND"));

        app.invalidate("session:abc");

        Optional<String> afterInvalidate = app.get("session:abc");
        log.info("After invalidate  => {}", afterInvalidate.orElse("NOT FOUND"));

        log.info("");
        log.info("=== Demo: Multiple GETs to show LRU / LFU behavior ===");
        for (int i = 0; i < 5; i++) {
            app.get("user:2");
        }
        for (int i = 0; i < 2; i++) {
            app.get("user:1");
        }

        log.info("");
        app.printStats();
    }
}
