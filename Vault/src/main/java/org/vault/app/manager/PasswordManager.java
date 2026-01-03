package org.vault.app.manager;

import org.vault.app.model.PasswordEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.io.FileReader;

public class PasswordManager {
    private List<PasswordEntry> entries;
    private Map<String, PasswordEntry> searchMap;
    
    public PasswordManager() {
        this.entries = new ArrayList<>();
        this.searchMap = new HashMap<>();
    }
    
    public void addEntry(PasswordEntry entry) {
        entries.add(entry);
        searchMap.put(entry.getTitle().toLowerCase(), entry);
        searchMap.put(entry.getUsername().toLowerCase(), entry);
    }
    
    public List<PasswordEntry> getAllEntries() {
        return entries;
    }
    
    public int getEntryCount() {
        return entries.size();
    }
    
    public List<PasswordEntry> searchEntries(String searchTerm) {
        List<PasswordEntry> results = new ArrayList<>();
        String term = searchTerm.toLowerCase();
        
        PasswordEntry byTitle = searchMap.get(term);
        PasswordEntry byUsername = searchMap.get(term);
        
        if (byTitle != null) results.add(byTitle);
        if (byUsername != null && byUsername != byTitle) results.add(byUsername);
        
        return results;
    }
    
    public void saveToFile(String filename) {
        try {
            PrintWriter writer = new PrintWriter(filename);
            for (PasswordEntry entry : entries) {
                String line = entry.getTitle() + "|" + entry.getUsername() + "|" + entry.getEncryptedPassword();
                writer.println(line);
            }
            writer.close();
            System.out.println("Saved " + entries.size() + " entries");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void loadFromFile(String filename) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line;
            int count = 0;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    PasswordEntry entry = new PasswordEntry(parts[0], parts[1], parts[2]);
                    entries.add(entry);
                    searchMap.put(entry.getTitle().toLowerCase(), entry);
                    searchMap.put(entry.getUsername().toLowerCase(), entry);
                    count++;
                }
            }
            
            reader.close();
            System.out.println("Loaded " + count + " entries");
        } catch (Exception e) {
            System.out.println("Load failed: " + e.getMessage());
        }
    }
}
