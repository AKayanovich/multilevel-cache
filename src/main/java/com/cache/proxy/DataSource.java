package com.cache.proxy;

import java.util.Optional;

public interface DataSource {

    Optional<String> load(String key);

    void save(String key, String value);

    void delete(String key);
}
