@echo off
title Vault Password Manager

set JAVAFX_PATH=C:\Users\Artem\Downloads\openjfx-25.0.1_windows-x64_bin-sdk\javafx-sdk-25.0.1\lib

if not exist "bin" (
    echo Compiling...
    mkdir bin
    javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml -d bin -sourcepath src/main/java src/main/java/org/vault/app/*.java src/main/java/org/vault/app/model/*.java src/main/java/org/vault/app/manager/*.java src/main/java/org/vault/app/security/*.java
    
    if errorlevel 1 (
        echo Compilation failed!
        pause
        exit /b 1
    )
)

echo Starting Vault Password Manager...
java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml -cp bin org.vault.app.Main

if errorlevel 1 pause