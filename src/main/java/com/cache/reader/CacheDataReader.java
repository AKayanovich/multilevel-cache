package com.cache.reader;

import com.cache.exception.FileReadException;
import com.cache.validator.CacheEntryValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.AbstractMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CacheDataReader {

    private static final Logger log = LoggerFactory.getLogger(CacheDataReader.class);

    private final CacheEntryValidator validator = new CacheEntryValidator();

    public List<Map.Entry<String, String>> read(String resourcePath) {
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
            throw new FileReadException("Failed to read data file: " + resourcePath, e);
        }
    }

    private Map.Entry<String, String> parseLine(String line) {
        int commaIndex = line.indexOf(',');
        if (commaIndex < 0) {
            log.warn("Skipping invalid data line (no comma): '{}'", line);
            return null;
        }
        String key = line.substring(0, commaIndex).trim();
        String value = line.substring(commaIndex + 1).trim();
        if (!validator.isValidKeyValue(key, value)) {
            log.warn("Skipping invalid data line (validation failed): '{}'", line);
            return null;
        }
        log.info("Loaded entry: key='{}' value='{}'", key, value);
        return new AbstractMap.SimpleEntry<>(key, value);
    }
}
