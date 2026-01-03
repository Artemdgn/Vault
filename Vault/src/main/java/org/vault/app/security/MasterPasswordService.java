package org.vault.app.security;

import java.io.*;

public class MasterPasswordService {
    private String correctPasswordHash;
    private static final String PASSWORD_FILE = "master.pwd";
    
    public MasterPasswordService() {
        loadPasswordFromFile();
    }
    
    private void loadPasswordFromFile() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(PASSWORD_FILE));
            correctPasswordHash = reader.readLine();
            reader.close();
        } catch (IOException e) {
            correctPasswordHash = null;
        }
    }
    
    public boolean isPasswordSet() {
        return correctPasswordHash != null;
    }
    
    public void setMasterPassword(String password) {
        this.correctPasswordHash = hashPassword(password);
        savePasswordToFile();
        System.out.println("Master password set");
    }
    
    public boolean verifyPassword(String password) {
        if (correctPasswordHash == null) return false;
        return correctPasswordHash.equals(hashPassword(password));
    }
    
    private String hashPassword(String password) {
        return Integer.toString(password.hashCode());
    }
    
    private void savePasswordToFile() {
        try {
            PrintWriter writer = new PrintWriter(PASSWORD_FILE);
            writer.println(correctPasswordHash);
            writer.close();
        } catch (IOException e) {
            System.out.println("Error saving master password");
        }
    }
}