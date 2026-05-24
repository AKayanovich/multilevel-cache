package com.cache.entity;

public class CacheConfig {

    private final int level;
    private final String strategyType;
    private final int capacity;
    private final long ttlSeconds;

    public CacheConfig(int level, String strategyType, int capacity, long ttlSeconds) {
        this.level = level;
        this.strategyType = strategyType;
        this.capacity = capacity;
        this.ttlSeconds = ttlSeconds;
    }

    public int getLevel() {
        return level;
    }

    public String getStrategyType() {
        return strategyType;
    }

    public int getCapacity() {
        return capacity;
    }

    public long getTtlSeconds() {
        return ttlSeconds;
    }

    @Override
    public String toString() {
        return "CacheConfig{"
                + "level=" + level
                + ", strategyType='" + strategyType + '\''
                + ", capacity=" + capacity
                + ", ttlSeconds=" + ttlSeconds
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CacheConfig that = (CacheConfig) o;
        if (level != that.level) return false;
        if (capacity != that.capacity) return false;
        if (ttlSeconds != that.ttlSeconds) return false;
        return strategyType == null ? that.strategyType == null : strategyType.equals(that.strategyType);
    }

    @Override
    public int hashCode() {
        int result = level;
        result = 31 * result + (strategyType == null ? 0 : strategyType.hashCode());
        result = 31 * result + capacity;
        result = 31 * result + (int) (ttlSeconds ^ (ttlSeconds >>> 32));
        return result;
    }
}
