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
        loadAdminPage("/fxml/admin-users.fxml", "StudyTrack - Manajemen Akun");
    }

    @FXML
    private void openActivityMonitor() {
        loadAdminPage("/fxml/admin-activities.fxml", "StudyTrack - Pantau Aktivitas");
    }

    @FXML
    private void openCategoryManagement() {
        loadAdminPage("/fxml/admin-categories.fxml", "StudyTrack - Kelola Kategori");
    }

    @FXML
    private void openBackupRestore() {
        loadAdminPage("/fxml/admin-backup.fxml", "StudyTrack - Backup & Restore");
    }

    private void loadAdminPage(String resource, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(resource));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            Scene scene = new Scene(root, 900, 600);
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showInfo("Gagal membuka halaman admin: " + title);
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Admin Panel");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
