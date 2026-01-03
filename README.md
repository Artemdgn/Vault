# Vault - Password Manager

A secure desktop password management application built with Java and JavaFX, featuring AES-256 encryption and master password authentication.

## Features

- AES-256 encryption with PBKDF2 key derivation
- Master password protection
- Create, Read, Update, Delete password entries
- Dark theme interface
- HashMap-based O(1) lookup performance
- Local encrypted storage

## Technologies

- Java
- JavaFX
- AES-256 Encryption
- PBKDF2WithHmacSHA256
- Java Cryptography Extension (JCE)
- HashMap data structures

## How to Run

Double-click `VaultManager.bat` to run the application.

Requirements: Java and JavaFX must be installed and paths configured in the batch file.

## Usage

- Create a master password on first launch
- Use Add/View/Edit/Delete buttons to manage passwords
- All passwords are encrypted automatically

## Project Structure

```
src/main/java/org/vault/app/
├── Main.java                      # Main application and UI
├── model/
│   └── PasswordEntry.java         # Password entry model
├── manager/
│   └── PasswordManager.java       # Password management
└── security/
    ├── EncryptionService.java     # AES encryption
    └── MasterPasswordService.java # Master password
```

## Security

- AES-256 encryption for all passwords
- PBKDF2 with 65,536 iterations
- Master password hashed, never stored in plain text
- Local storage only

## Note

If you forget your master password, there is no recovery option.
