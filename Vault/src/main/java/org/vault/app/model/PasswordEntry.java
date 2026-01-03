package org.vault.app.model;

import java.util.UUID;

public class PasswordEntry{
    private String id;
    private String title;
    private String username;
    private String encryptedPassword;

    // Constructor - password is REQUIRED for new entries
    public PasswordEntry(String title, String username, String encryptedPassword){
        this.id = UUID.randomUUID().toString();  // REAL unique ID
        this.title = title;
        this.username = username;
        this.encryptedPassword = encryptedPassword;
    }
    
    // GETTERS
    public String getId(){ 
        return id; 
    }
    
    public String getTitle(){ 
        return title; 
    }
    
    public String getUsername(){ 
        return username; 
    }
    
    public String getEncryptedPassword(){ 
        return encryptedPassword; 
    }

    // SETTERS - for editing existing entries
    public void setTitle(String title){
        if (title != null && !title.trim().isEmpty()) {
            this.title = title;
        }
    }

    public void setUsername(String username){
        if (username != null && !username.trim().isEmpty()) {
            this.username = username;
        }
    }

    public void setEncryptedPassword(String encryptedPassword){
        if (encryptedPassword != null && !encryptedPassword.trim().isEmpty()) {
            this.encryptedPassword = encryptedPassword;
        }
    }
}