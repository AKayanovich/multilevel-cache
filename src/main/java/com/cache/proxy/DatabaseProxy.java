package com.cache.proxy;

import com.cache.exception.DataSourceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Properties;

public class DatabaseProxy implements DataSource {

    private static final Logger log = LoggerFactory.getLogger(DatabaseProxy.class);

    private static final String SELECT_SQL = "SELECT cache_value FROM cache_data WHERE cache_key = ?";
    private static final String UPSERT_SQL =
            "INSERT INTO cache_data (cache_key, cache_value) VALUES (?, ?) "
                    + "ON DUPLICATE KEY UPDATE cache_value = VALUES(cache_value)";
    private static final String DELETE_SQL = "DELETE FROM cache_data WHERE cache_key = ?";

    private final String url;
    private final String user;
    private final String password;

    public DatabaseProxy() {
        Properties props = loadProperties();
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");
        String driver = props.getProperty("db.driver");
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new DataSourceException("MySQL driver not found: " + driver, e);
        }
    }

    @Override
    public Optional<String> load(String key) {
        log.info("[DB] Loading key='{}' from MySQL", key);
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(SELECT_SQL)) {
            stmt.setString(1, key);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String value = rs.getString("cache_value");
                    log.info("[DB] Found key='{}' value='{}'", key, value);
                    return Optional.of(value);
                }
            }
        } catch (SQLException e) {
            throw new DataSourceException("Failed to load key='" + key + "' from DB", e);
        }
        log.info("[DB] Key='{}' not found in database", key);
        return Optional.empty();
    }

    @Override
    public void save(String key, String value) {
        log.info("[DB] Saving key='{}' value='{}'", key, value);
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(UPSERT_SQL)) {
            stmt.setString(1, key);
            stmt.setString(2, value);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataSourceException("Failed to save key='" + key + "' to DB", e);
        }
    }

    @Override
    public void delete(String key) {
        log.info("[DB] Deleting key='{}'", key);
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {
            stmt.setString(1, key);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataSourceException("Failed to delete key='" + key + "' from DB", e);
        }
    }

    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new DataSourceException("db.properties not found in classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new DataSourceException("Failed to load db.properties", e);
        }
        return props;
    }
}
