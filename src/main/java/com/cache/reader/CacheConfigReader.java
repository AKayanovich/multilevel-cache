package com.cache.reader;

import com.cache.entity.CacheConfig;
import com.cache.exception.FileReadException;
import com.cache.validator.CacheConfigValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CacheConfigReader {

    private static final Logger log = LoggerFactory.getLogger(CacheConfigReader.class);

    private final CacheConfigValidator validator = new CacheConfigValidator();

    public List<CacheConfig> read(String resourcePath) {
        URL resource = getClass().getClassLoader().getResource(resourcePath);
        if (resource == null) {
            throw new FileReadException("Resource not found: " + resourcePath);
        }
        try (Stream<String> lines = Files.lines(Paths.get(resource.toURI()))) {
            return lines
                    .skip(1)
                    .filter(line -> !line.isBlank())
                    .map(this::parseLine)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } catch (IOException | URISyntaxException e) {
            throw new FileReadException("Failed to read config file: " + resourcePath, e);
        }
    }

    private CacheConfig parseLine(String line) {
        String[] parts = line.split(",");
        if (parts.length != 4) {
            log.warn("Skipping invalid config line (wrong column count): '{}'", line);
            return null;
        }
        try {
            int level = Integer.parseInt(parts[0].trim());
            String strategy = parts[1].trim();
            int capacity = Integer.parseInt(parts[2].trim());
            long ttl = Long.parseLong(parts[3].trim());
            CacheConfig config = new CacheConfig(level, strategy, capacity, ttl);
            validator.validate(config);
            log.info("Loaded config: {}", config);
            return config;
        } catch (NumberFormatException e) {
            log.warn("Skipping invalid config line (number format error): '{}'", line);
            return null;
        } catch (Exception e) {
            log.warn("Skipping invalid config line ('{}') reason: {}", line, e.getMessage());
            return null;
        }
    }
}
