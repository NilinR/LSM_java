package com.amethyst.db;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * LSM Tree Database Engine
 * Coordinates MemTable and SSTables for efficient writes and reads
 */
public class LSMTree {
    private MemTable memTable;
    private final List<SSTable> sstables;
    private final String dataDir;
    private final int memTableMaxSize;
    private int sstableCounter;
    
    public LSMTree(String dataDir, int memTableMaxSize) throws IOException {
        this.dataDir = dataDir;
        this.memTableMaxSize = memTableMaxSize;
        this.sstables = new ArrayList<>();
        this.memTable = new MemTable(memTableMaxSize);
        this.sstableCounter = 0;
        
        // Create data directory if it doesn't exist
        Files.createDirectories(Paths.get(dataDir));
        
        // Load existing SSTables
        loadExistingSSTables();
    }
    
    /**
     * Put a key-value pair into the database
     */
    public void put(String key, String value) throws IOException {
        System.out.println("Inserting: " + key + " -> " + value);
        
        // Write to MemTable
        memTable.put(key, value);
        
        // Check if MemTable is full and needs to be flushed
        if (memTable.isFull()) {
            System.out.println("MemTable is full! Flushing to disk...");
            flushMemTable();
        }
    }
    
    /**
     * Get a value by key
     * Searches MemTable first, then SSTables from newest to oldest
     */
    public String get(String key) {
        System.out.println("Searching for key: " + key);
        
        // First check MemTable (most recent data)
        Entry entry = memTable.get(key);
        if (entry != null) {
            System.out.println("  Found in MemTable");
            if (entry.isDeleted()) {
                return null; // Tombstone
            }
            return entry.getValue();
        }
        
        // Then check SSTables from newest to oldest
        for (int i = sstables.size() - 1; i >= 0; i--) {
            SSTable sstable = sstables.get(i);
            entry = sstable.get(key);
            if (entry != null) {
                System.out.println("  Found in SSTable: " + sstable.getFilePath());
                if (entry.isDeleted()) {
                    return null; // Tombstone
                }
                return entry.getValue();
            }
        }
        
        System.out.println("  Key not found");
        return null; // Not found
    }
    
    /**
     * Delete a key (creates a tombstone)
     */
    public void delete(String key) throws IOException {
        System.out.println("Deleting key: " + key);
        memTable.delete(key);
        
        if (memTable.isFull()) {
            flushMemTable();
        }
    }
    
    /**
     * Flush MemTable to disk as a new SSTable
     */
    private void flushMemTable() throws IOException {
        if (memTable.isEmpty()) {
            return;
        }
        
        // Create new SSTable file
        String sstableFile = dataDir + File.separator + "sstable_" + sstableCounter + ".db";
        sstableCounter++;
        
        // Create SSTable from MemTable entries
        SSTable sstable = new SSTable(sstableFile, memTable.getAllEntries(), 0);
        sstable.flush();
        
        // Add to SSTables list
        sstables.add(sstable);
        
        // Clear MemTable
        memTable.clear();
        memTable = new MemTable(memTableMaxSize);
        
        System.out.println("Created new SSTable: " + sstableFile);
    }
    
    /**
     * Load existing SSTables from disk
     */
    private void loadExistingSSTables() throws IOException {
        File dir = new File(dataDir);
        File[] files = dir.listFiles((d, name) -> name.startsWith("sstable_") && name.endsWith(".db"));
        
        if (files != null && files.length > 0) {
            System.out.println("Loading existing SSTables...");
            Arrays.sort(files); // Load in order
            
            for (File file : files) {
                try {
                    SSTable sstable = SSTable.load(file.getAbsolutePath(), 0);
                    sstables.add(sstable);
                    System.out.println("  Loaded: " + file.getName());
                    
                    // Update counter
                    String name = file.getName();
                    int num = Integer.parseInt(name.substring(8, name.length() - 3));
                    if (num >= sstableCounter) {
                        sstableCounter = num + 1;
                    }
                } catch (ClassNotFoundException e) {
                    System.err.println("Failed to load SSTable: " + file.getName());
                }
            }
        }
    }
    
    /**
     * Force flush MemTable to disk
     */
    public void flush() throws IOException {
        flushMemTable();
    }
    
    /**
     * Get database statistics
     */
    public String getStats() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== LSM Tree Statistics ===\n");
        sb.append("MemTable size: ").append(memTable.size())
          .append("/").append(memTableMaxSize).append("\n");
        sb.append("Number of SSTables: ").append(sstables.size()).append("\n");
        
        if (!sstables.isEmpty()) {
            sb.append("\nSSTables:\n");
            for (int i = 0; i < sstables.size(); i++) {
                sb.append("  ").append(i + 1).append(". ").append(sstables.get(i)).append("\n");
            }
        }
        
        sb.append("\nMemTable contents:\n");
        if (memTable.isEmpty()) {
            sb.append("  (empty)\n");
        } else {
            for (Entry entry : memTable.getAllEntries()) {
                sb.append("  ").append(entry.getKey()).append(" -> ").append(entry.getValue()).append("\n");
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Close the database (flush remaining data)
     */
    public void close() throws IOException {
        System.out.println("Closing database...");
        flush();
    }
}
