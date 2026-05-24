package com.cache.entity;

public class CacheEntry {

    private final String key;
    private final String value;
    private final long createdAt;
    private long lastAccessedAt;
    private int accessCount;
    private int level;

    public CacheEntry(String key, String value, int level) {
        this.key = key;
        this.value = value;
        this.level = level;
        this.createdAt = System.currentTimeMillis();
        this.lastAccessedAt = this.createdAt;
        this.accessCount = 0;
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getLastAccessedAt() {
        return lastAccessedAt;
    }

    public void setLastAccessedAt(long lastAccessedAt) {
        this.lastAccessedAt = lastAccessedAt;
    }

    public int getAccessCount() {
        return accessCount;
    }

    public void setAccessCount(int accessCount) {
        this.accessCount = accessCount;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    @Override
    public String toString() {
        return "CacheEntry{"
                + "key='" + key + '\''
                + ", value='" + value + '\''
                + ", level=" + level
                + ", accessCount=" + accessCount
                + ", createdAt=" + createdAt
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CacheEntry that = (CacheEntry) o;
        if (key == null ? that.key != null : !key.equals(that.key)) return false;
        return value == null ? that.value == null : value.equals(that.value);
    }

    @Override
    public int hashCode() {
        int result = key == null ? 0 : key.hashCode();
        result = 31 * result + (value == null ? 0 : value.hashCode());
        return result;
    }
}
