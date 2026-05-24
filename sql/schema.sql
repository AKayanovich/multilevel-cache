CREATE DATABASE IF NOT EXISTS cache_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cache_db;

CREATE TABLE IF NOT EXISTS cache_data (
    cache_key   VARCHAR(255) NOT NULL,
    cache_value TEXT         NOT NULL,
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (cache_key)
);

INSERT INTO cache_data (cache_key, cache_value) VALUES
    ('user:1',        'John Doe'),
    ('user:2',        'Jane Smith'),
    ('user:3',        'Bob Johnson'),
    ('product:1',     'Laptop Pro 15'),
    ('product:2',     'Wireless Mouse'),
    ('session:abc123','token_xyz_789_secure'),
    ('config:timeout','5000')
ON DUPLICATE KEY UPDATE cache_value = VALUES(cache_value);
