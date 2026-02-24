package com.amethyst.db;

import java.io.*;
import java.util.*;

/**
 * Sorted String Table - immutable on-disk sorted data structure
 */
public class SSTable {
    private final String filePath;
    private final List<Entry> entries;
    private final int level;
    
    public SSTable(String filePath, List<Entry> entries, int level) {
        this.filePath = filePath;
        this.entries = new ArrayList<>(entries);
        this.level = level;
        Collections.sort(this.entries); // Ensure sorted
    }
    
    /**
     * Write the SSTable to disk
     */
    public void flush() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(filePath)))) {
            oos.writeInt(entries.size());
            for (Entry entry : entries) {
                oos.writeObject(entry);
            }
        }
        System.out.println("Flushed SSTable to: " + filePath + " (" + entries.size() + " entries)");
    }
    
    /**
     * Read an SSTable from disk
     */
    public static SSTable load(String filePath, int level) throws IOException, ClassNotFoundException {
        List<Entry> entries = new ArrayList<>();
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(filePath)))) {
            int size = ois.readInt();
            for (int i = 0; i < size; i++) {
                Entry entry = (Entry) ois.readObject();
                entries.add(entry);
            }
        }
        
        return new SSTable(filePath, entries, level);
    }
    
    /**
     * Binary search to find a key in the SSTable
     */
    public Entry get(String key) {
        int left = 0;
        int right = entries.size() - 1;
        
        while (left <= right) {
            int mid = left + (right - left) / 2;
            Entry midEntry = entries.get(mid);
            int cmp = key.compareTo(midEntry.getKey());
            
            if (cmp == 0) {
                return midEntry;
            } else if (cmp < 0) {
                right = mid - 1;
            } else {
                left = mid + 1;
            }
        }
        
        return null; // Key not found
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public int getLevel() {
        return level;
    }
    
    public int size() {
        return entries.size();
    }
    
    public List<Entry> getEntries() {
        return new ArrayList<>(entries);
    }
    
    @Override
    public String toString() {
        return String.format("SSTable{file='%s', level=%d, entries=%d}", 
                           new File(filePath).getName(), level, entries.size());
    }
}
