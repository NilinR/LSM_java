package com.amethyst.db;

import java.io.Serializable;

/**
 * Represents a key-value entry in the database
 */
public class Entry implements Serializable, Comparable<Entry> {
    private static final long serialVersionUID = 1L;
    
    private final String key;
    private final String value;
    private final long timestamp;
    private final boolean deleted; // For tombstone marking
    
    public Entry(String key, String value, long timestamp) {
        this(key, value, timestamp, false);
    }
    
    public Entry(String key, String value, long timestamp, boolean deleted) {
        this.key = key;
        this.value = value;
        this.timestamp = timestamp;
        this.deleted = deleted;
    }
    
    public String getKey() {
        return key;
    }
    
    public String getValue() {
        return value;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public boolean isDeleted() {
        return deleted;
    }
    
    @Override
    public int compareTo(Entry other) {
        return this.key.compareTo(other.key);
    }
    
    @Override
    public String toString() {
        return String.format("Entry{key='%s', value='%s', timestamp=%d, deleted=%b}", 
                           key, value, timestamp, deleted);
    }
}
