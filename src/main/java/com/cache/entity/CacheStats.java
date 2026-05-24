package com.cache.entity;

public class CacheStats {

    private long hits;
    private long misses;
    private long evictions;
    private long totalRequests;

    public CacheStats() {
        this.hits = 0;
        this.misses = 0;
        this.evictions = 0;
        this.totalRequests = 0;
    }

    public long getHits() {
        return hits;
    }

    public void setHits(long hits) {
        this.hits = hits;
    }

    public long getMisses() {
        return misses;
    }

    public void setMisses(long misses) {
        this.misses = misses;
    }

    public long getEvictions() {
        return evictions;
    }

    public void setEvictions(long evictions) {
        this.evictions = evictions;
    }

    public long getTotalRequests() {
        return totalRequests;
    }

    public void setTotalRequests(long totalRequests) {
        this.totalRequests = totalRequests;
    }

    @Override
    public String toString() {
        double hitRate = totalRequests == 0 ? 0.0 : (double) hits / totalRequests * 100;
        return "CacheStats{"
                + "hits=" + hits
                + ", misses=" + misses
                + ", evictions=" + evictions
                + ", totalRequests=" + totalRequests
                + ", hitRate=" + String.format("%.1f", hitRate) + "%"
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CacheStats that = (CacheStats) o;
        if (hits != that.hits) return false;
        if (misses != that.misses) return false;
        if (evictions != that.evictions) return false;
        return totalRequests == that.totalRequests;
    }

    @Override
    public int hashCode() {
        int result = (int) (hits ^ (hits >>> 32));
        result = 31 * result + (int) (misses ^ (misses >>> 32));
        result = 31 * result + (int) (evictions ^ (evictions >>> 32));
        result = 31 * result + (int) (totalRequests ^ (totalRequests >>> 32));
        return result;
    }
}
