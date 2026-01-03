package org.vault.app;

import org.vault.app.model.PasswordEntry;
import org.vault.app.security.EncryptionService;
import org.vault.app.security.MasterPasswordService;
import org.vault.app.manager.PasswordManager;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Main extends Application {
    private PasswordManager manager;
    private EncryptionService encryptor;
    private MasterPasswordService masterPasswordService;
    private ListView<String> passwordList;
    private String masterPassword;

    @Override
    public void start(Stage primaryStage) {
        manager = new PasswordManager();
        masterPasswordService = new MasterPasswordService();
        
        // Login or setup
        if (!authenticate()) {
            System.exit(0);
            return;
        }
        
        // Load vault
        manager.loadFromFile("my_vault.txt");
        
        // Create main window
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #1e1e1e;");
        
        Label title = new Label("🔐 Vault Password Manager");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #e0e0e0;");
        
        passwordList = new ListView<>();
        passwordList.setPrefHeight(300);
        passwordList.setStyle("-fx-background-color: #2d2d2d; -fx-text-fill: #e0e0e0; -fx-border-color: #3d3d3d;");
        refreshList();
        
        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER);
        
        Button addBtn = new Button("Add");
        Button viewBtn = new Button("View");
        Button editBtn = new Button("Edit");
        Button deleteBtn = new Button("Delete");
        
        // Light matte buttons
        addBtn.setStyle("-fx-background-color: #4a9d5f; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8 20;");
        viewBtn.setStyle("-fx-background-color: #5a8db8; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8 20;");
        editBtn.setStyle("-fx-background-color: #d69a3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8 20;");
        deleteBtn.setStyle("-fx-background-color: #c75450; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8 20;");
        
        addBtn.setOnAction(e -> addPassword());
        viewBtn.setOnAction(e -> viewPassword());
        editBtn.setOnAction(e -> editPassword());
        deleteBtn.setOnAction(e -> deletePassword());
        
        buttons.getChildren().addAll(addBtn, viewBtn, editBtn, deleteBtn);
        
        root.getChildren().addAll(title, passwordList, buttons);
        
        Scene scene = new Scene(root, 600, 450);
        primaryStage.setTitle("Vault");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    private boolean authenticate() {
        if (masterPasswordService.isPasswordSet()) {
            return showLogin();
        } else {
            return showSetup();
        }
    }
    
    private boolean showSetup() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Setup");
        dialog.setHeaderText("Create Master Password");
        
        // Dark theme for dialog
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #2d2d2d;");
        dialogPane.lookup(".header-panel").setStyle("-fx-background-color: #2d2d2d;");
        dialogPane.lookup(".header-panel .label").setStyle("-fx-text-fill: #e0e0e0;");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setStyle("-fx-background-color: #3d3d3d; -fx-text-fill: #e0e0e0; -fx-prompt-text-fill: #808080;");
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        content.getChildren().add(passwordField);
        
        dialogPane.setContent(content);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        var result = dialog.showAndWait();
        if (result.isPresent()) {
            masterPassword = passwordField.getText();
            if (!masterPassword.isEmpty()) {
                masterPasswordService.setMasterPassword(masterPassword);
                encryptor = new EncryptionService(masterPassword);
                return true;
            }
        }
        return false;
    }
    
    private boolean showLogin() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Login");
        dialog.setHeaderText("Enter Master Password");
        
        // Dark theme for dialog
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #2d2d2d;");
        dialogPane.lookup(".header-panel").setStyle("-fx-background-color: #2d2d2d;");
        dialogPane.lookup(".header-panel .label").setStyle("-fx-text-fill: #e0e0e0;");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setStyle("-fx-background-color: #3d3d3d; -fx-text-fill: #e0e0e0; -fx-prompt-text-fill: #808080;");
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        content.getChildren().add(passwordField);
        
        dialogPane.setContent(content);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        var result = dialog.showAndWait();
        if (result.isPresent()) {
            String pwd = passwordField.getText();
            if (masterPasswordService.verifyPassword(pwd)) {
                masterPassword = pwd;
                encryptor = new EncryptionService(pwd);
                return true;
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText("Incorrect password!");
                styleDarkAlert(alert);
                alert.showAndWait();
            }
        }
        return false;
    }
    
    private void refreshList() {
        passwordList.getItems().clear();
        for (PasswordEntry entry : manager.getAllEntries()) {
            passwordList.getItems().add(entry.getTitle() + " | " + entry.getUsername());
        }
    }
    
    private void addPassword() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Password");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.setStyle("-fx-background-color: #2d2d2d;");
        
        TextField titleField = new TextField();
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();
        
        String fieldStyle = "-fx-background-color: #3d3d3d; -fx-text-fill: #e0e0e0; -fx-prompt-text-fill: #808080;";
        titleField.setStyle(fieldStyle);
        usernameField.setStyle(fieldStyle);
        passwordField.setStyle(fieldStyle);
        
        Label titleLabel = new Label("Title:");
        Label usernameLabel = new Label("Username:");
        Label passwordLabel = new Label("Password:");
        titleLabel.setStyle("-fx-text-fill: #e0e0e0;");
        usernameLabel.setStyle("-fx-text-fill: #e0e0e0;");
        passwordLabel.setStyle("-fx-text-fill: #e0e0e0;");
        
        grid.add(titleLabel, 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(usernameLabel, 0, 1);
        grid.add(usernameField, 1, 1);
        grid.add(passwordLabel, 0, 2);
        grid.add(passwordField, 1, 2);
        
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #2d2d2d;");
        dialogPane.setContent(grid);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        var result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String encrypted = encryptor.encrypt(passwordField.getText());
            PasswordEntry entry = new PasswordEntry(titleField.getText(), usernameField.getText(), encrypted);
            manager.addEntry(entry);
            manager.saveToFile("my_vault.txt");
            refreshList();
        }
    }
    
    private void viewPassword() {
        int index = passwordList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showAlert("Select an entry first");
            return;
        }
        
        PasswordEntry entry = manager.getAllEntries().get(index);
        String decrypted = encryptor.decrypt(entry.getEncryptedPassword());
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Password Details");
        alert.setHeaderText(entry.getTitle());
        alert.setContentText("Username: " + entry.getUsername() + "\nPassword: " + decrypted);
        styleDarkAlert(alert);
        alert.showAndWait();
    }
    
    private void editPassword() {
        int index = passwordList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showAlert("Select an entry first");
            return;
        }
        
        PasswordEntry entry = manager.getAllEntries().get(index);
        String decrypted = encryptor.decrypt(entry.getEncryptedPassword());
        
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Password");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.setStyle("-fx-background-color: #2d2d2d;");
        
        TextField titleField = new TextField(entry.getTitle());
        TextField usernameField = new TextField(entry.getUsername());
        PasswordField passwordField = new PasswordField();
        passwordField.setText(decrypted);
        
        String fieldStyle = "-fx-background-color: #3d3d3d; -fx-text-fill: #e0e0e0;";
        titleField.setStyle(fieldStyle);
        usernameField.setStyle(fieldStyle);
        passwordField.setStyle(fieldStyle);
        
        Label titleLabel = new Label("Title:");
        Label usernameLabel = new Label("Username:");
        Label passwordLabel = new Label("Password:");
        titleLabel.setStyle("-fx-text-fill: #e0e0e0;");
        usernameLabel.setStyle("-fx-text-fill: #e0e0e0;");
        passwordLabel.setStyle("-fx-text-fill: #e0e0e0;");
        
        grid.add(titleLabel, 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(usernameLabel, 0, 1);
        grid.add(usernameField, 1, 1);
        grid.add(passwordLabel, 0, 2);
        grid.add(passwordField, 1, 2);
        
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #2d2d2d;");
        dialogPane.setContent(grid);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        var result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            entry.setTitle(titleField.getText());
            entry.setUsername(usernameField.getText());
            entry.setEncryptedPassword(encryptor.encrypt(passwordField.getText()));
            manager.saveToFile("my_vault.txt");
            refreshList();
        }
    }
    
    private void deletePassword() {
        int index = passwordList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showAlert("Select an entry first");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setContentText("Delete this password?");
        styleDarkAlert(confirm);
        var result = confirm.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            manager.getAllEntries().remove(index);
            manager.saveToFile("my_vault.txt");
            refreshList();
        }
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText(message);
        styleDarkAlert(alert);
        alert.showAndWait();
    }
    
    private void styleDarkAlert(Alert alert) {
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #2d2d2d;");
        dialogPane.lookup(".content.label").setStyle("-fx-text-fill: #e0e0e0;");
        dialogPane.lookup(".header-panel").setStyle("-fx-background-color: #2d2d2d;");
        if (dialogPane.lookup(".header-panel .label") != null) {
            dialogPane.lookup(".header-panel .label").setStyle("-fx-text-fill: #e0e0e0;");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}