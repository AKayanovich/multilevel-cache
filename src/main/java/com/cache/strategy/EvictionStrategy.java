package com.cache.strategy;

import java.util.Optional;

public interface EvictionStrategy {

    Optional<String> get(String key);

    void put(String key, String value);

    void remove(String key);

    boolean containsKey(String key);

    int size();
}
