package com.cache.decorator;

import com.cache.cache.CacheSystem;
import com.cache.exception.CacheException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class CompressionDecorator extends CacheDecorator {

    private static final Logger log = LoggerFactory.getLogger(CompressionDecorator.class);

    public CompressionDecorator(CacheSystem wrapped) {
        super(wrapped);
    }

    @Override
    public Optional<String> get(String key) {
        return super.get(key).map(this::decompress);
    }

    @Override
    public void put(String key, String value) {
        super.put(key, compress(value));
        log.debug("Stored compressed value for key='{}'", key);
    }

    private String compress(String value) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try (GZIPOutputStream gzip = new GZIPOutputStream(bos)) {
                gzip.write(value.getBytes(StandardCharsets.UTF_8));
            }
            return Base64.getEncoder().encodeToString(bos.toByteArray());
        } catch (IOException e) {
            throw new CacheException("Failed to compress value", e);
        }
    }

    private String decompress(String compressed) {
        try {
            byte[] bytes = Base64.getDecoder().decode(compressed);
            try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(bytes));
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(gzip, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new CacheException("Failed to decompress value", e);
        }
    }
}
