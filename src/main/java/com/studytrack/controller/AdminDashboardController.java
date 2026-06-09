package com.studytrack.controller;

import com.studytrack.model.User;
import com.studytrack.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminDashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    public void initialize() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            welcomeLabel.setText("Selamat datang, " + currentUser.getName() + "!");
        }
    }

    @FXML
    private void logout() {
        SessionManager.logout();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            Scene scene = new Scene(root, 600, 400);
            stage.setTitle("StudyTrack - Login");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openUserManagement() {
        showInfo("Fitur Manajemen Pengguna akan segera ditambahkan.");
    }

    @FXML
    private void openActivityMonitor() {
        showInfo("Fitur Pantau Aktivitas akan segera ditambahkan.");
    }

    @FXML
    private void openCategoryManagement() {
        showInfo("Fitur Kelola Kategori akan segera ditambahkan.");
    }

    @FXML
    private void openBackupRestore() {
        showInfo("Fitur Backup & Restore akan segera ditambahkan.");
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Admin Panel");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
