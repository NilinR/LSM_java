package com.amethyst.db;

import java.io.IOException;
import java.util.Scanner;
import java.io.File;

/**
 * Interactive CLI for the LSM Tree Database
 */
public class Main {
    private static final String DATA_DIR = "data";
    private static final int MEMTABLE_MAX_SIZE = 5; // Small size for easy testing
    
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║   Amethyst DB - LSM Tree Database          ║");
        System.out.println("║   Log-Structured Merge Tree Implementation ║");
        System.out.println("╚════════════════════════════════════════════╝");
        System.out.println();
        
        try {
            LSMTree db = new LSMTree(DATA_DIR, MEMTABLE_MAX_SIZE);
            System.out.println("Database initialized successfully!");
            System.out.println("Data directory: " + DATA_DIR);
            System.out.println("MemTable max size: " + MEMTABLE_MAX_SIZE + " entries");
            System.out.println();
            
            runInteractiveCLI(db);
            
            db.close();
            System.out.println("Database closed successfully.");
            
        } catch (IOException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
    
    private static void runInteractiveCLI(LSMTree db) {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            
            printHelp();
            
            while (running) {
                System.out.print("\namethyst> ");
                String input = scanner.nextLine().trim();
                
                if (input.isEmpty()) {
                    continue;
                }
                
                String[] parts = input.split("\\s+", 2);
                String command = parts[0].toLowerCase();
                
                try {
                    switch (command) {
                        case "put", "set" -> {
                            if (parts.length < 2) {
                                System.out.println("Usage: put <key> <value>");
                                break;
                            }
                            String[] keyValue = parts[1].split("\\s+", 2);
                            if (keyValue.length < 2) {
                                System.out.println("Usage: put <key> <value>");
                                break;
                            }
                            db.put(keyValue[0], keyValue[1]);
                            System.out.println("Stored successfully");
                        }
                        case "get" -> {
                            if (parts.length < 2) {
                                System.out.println("Usage: get <key>");
                                break;
                            }
                            String key = parts[1].trim();
                            String value = db.get(key);
                            if (value != null) {
                                System.out.println("Value: " + value);
                            } else {
                                System.out.println("Key not found: " + key);
                            }
                        }
                            
                        case "delete", "del" -> {
                            if (parts.length < 2) {
                                System.out.println("Usage: delete <key>");
                                break;
                            }
                            String delKey = parts[1].trim();
                            db.delete(delKey);
                            System.out.println("Delete marker created");
                        }
                            
                        case "clear", "clearall" -> {
                            System.out.print("WARNING: This will delete ALL data! Type 'yes' to confirm: ");
                            String confirm = scanner.nextLine().trim();
                            if (confirm.equalsIgnoreCase("yes")) {
                                deleteAllData(DATA_DIR);
                                System.out.println("All data deleted! Please restart the database.");
                                running = false;
                            } else {
                                System.out.println("Clear operation cancelled");
                            }
                        }
                        case "stats", "status", "info" -> System.out.println(db.getStats());
                            
                        case "flush" -> {
                            db.flush();
                            System.out.println("MemTable flushed to disk");
                        }
                        case "demo" -> runDemo(db);
                            
                        case "help", "?" -> printHelp();
                        case "exit", "quit", "q" -> {
                            running = false;
                            System.out.println("Exiting...");
                        }
                        default -> {
                            System.out.println("Unknown command: " + command);
                            System.out.println("Type 'help' for available commands.");
                        }
                    }
                } catch (IOException e) {
                    System.err.println("Error executing command: " + e.getMessage());
                }
            }
        }
    }
    
    private static void deleteAllData(String dataDir) {
        File dir = new File(dataDir);
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile() && (file.getName().endsWith(".sst") || file.getName().endsWith(".db"))) {
                        file.delete();
                        System.out.println("Deleted: " + file.getName());
                    }
                }
            }
        }
        System.out.println("All SSTable files deleted");
    }
    
    private static void printHelp() {
        System.out.println("Available commands:");
        System.out.println("  put <key> <value>  - Insert or update a key-value pair");
        System.out.println("  get <key>          - Retrieve value for a key");
        System.out.println("  delete <key>       - Delete a key (marks with tombstone)");
        System.out.println("  stats              - Show database statistics (MemTable, SSTables)");
        System.out.println("  flush              - Force flush MemTable to disk");
        System.out.println("  clear              - Delete all SSTables (requires confirmation)");
        System.out.println("  demo               - Run a demonstration");
        System.out.println("  help               - Show this help message");
        System.out.println("  exit               - Exit the database");
        System.out.println();
        System.out.println("How LSM Tree works:");
        System.out.println("  1. Writes go to MemTable (in-memory sorted tree)");
        System.out.println("  2. When MemTable is full, it's flushed to disk as an SSTable");
        System.out.println("  3. Reads check MemTable first, then SSTables (newest to oldest)");
        System.out.println("  4. SSTables are immutable and sorted for fast lookups");
        System.out.println("  5. Deletes use tombstones - they mark keys as deleted");
    }
    
    private static void runDemo(LSMTree db) throws IOException {
        System.out.println("\n=== Running LSM Tree Demo ===\n");
        
        System.out.println("Step 1: Inserting data into MemTable...");
        db.put("user:1", "Alice");
        db.put("user:2", "Bob");
        db.put("user:3", "Charlie");
        System.out.println(db.getStats());
        
        System.out.println("\nStep 2: Inserting more data (will trigger flush)...");
        db.put("user:4", "David");
        db.put("user:5", "Eve");
        db.put("user:6", "Frank"); // This triggers flush
        System.out.println(db.getStats());
        
        System.out.println("\nStep 3: Retrieving data...");
        System.out.println("get user:1 -> " + db.get("user:1"));
        System.out.println("get user:5 -> " + db.get("user:5"));
        
        System.out.println("\nStep 4: Updating existing key...");
        db.put("user:1", "Alice Updated");
        System.out.println("get user:1 -> " + db.get("user:1"));
        
        System.out.println("\nStep 5: Inserting more to trigger another flush...");
        db.put("user:7", "Grace");
        db.put("user:8", "Henry");
        db.put("user:9", "Iris");
        db.put("user:10", "Jack");
        db.put("user:11", "Kate"); // This triggers second flush
        
        System.out.println(db.getStats());
        
        System.out.println("\n=== Demo Complete ===");
        System.out.println("You can see how data flows from MemTable -> SSTable!");
    }
}
