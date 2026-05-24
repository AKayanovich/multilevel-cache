package com.cache.observer;

public class CacheInvalidationEvent {

    private final String key;
    private final long timestamp;

    public CacheInvalidationEvent(String key) {
        this.key = key;
        this.timestamp = System.currentTimeMillis();
    }

    public String getKey() {
        return key;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "CacheInvalidationEvent{"
                + "key='" + key + '\''
                + ", timestamp=" + timestamp
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CacheInvalidationEvent that = (CacheInvalidationEvent) o;
        if (timestamp != that.timestamp) return false;
        return key == null ? that.key == null : key.equals(that.key);
    }

    @Override
    public int hashCode() {
        int result = key == null ? 0 : key.hashCode();
        result = 31 * result + (int) (timestamp ^ (timestamp >>> 32));
        return result;
    }
}
