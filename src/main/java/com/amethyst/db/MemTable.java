package com.amethyst.db;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * In-memory sorted data structure (Red-Black Tree based)
 * Stores recent writes before flushing to disk
 */
public class MemTable {
    private final ConcurrentSkipListMap<String, Entry> data;
    private final int maxSize;
    private int currentSize;
    
    public MemTable(int maxSize) {
        this.data = new ConcurrentSkipListMap<>();
        this.maxSize = maxSize;
        this.currentSize = 0;
    }
    
    /**
     * Put a key-value pair into the MemTable
     */
    public void put(String key, String value) {
        Entry entry = new Entry(key, value, System.currentTimeMillis());
        data.put(key, entry);
        currentSize++;
    }
    
    /**
     * Mark a key as deleted (tombstone)
     */
    public void delete(String key) {
        Entry entry = new Entry(key, null, System.currentTimeMillis(), true);
        data.put(key, entry);
        currentSize++;
    }
    
    /**
     * Get a value by key
     */
    public Entry get(String key) {
        return data.get(key);
    }
    
    /**
     * Check if MemTable has reached its size limit
     */
    public boolean isFull() {
        return currentSize >= maxSize;
    }
    
    /**
     * Get all entries sorted by key
     */
    public List<Entry> getAllEntries() {
        return new ArrayList<>(data.values());
    }
    
    /**
     * Clear the MemTable
     */
    public void clear() {
        data.clear();
        currentSize = 0;
    }
    
    public int size() {
        return currentSize;
    }
    
    public boolean isEmpty() {
        return currentSize == 0;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("MemTable [size=").append(currentSize).append("/").append(maxSize).append("]\n");
        for (Entry entry : data.values()) {
            sb.append("  ").append(entry.getKey()).append(" -> ").append(entry.getValue()).append("\n");
        }
        return sb.toString();
    }
}
