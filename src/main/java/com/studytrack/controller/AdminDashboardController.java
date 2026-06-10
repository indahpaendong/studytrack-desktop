package com.studytrack.controller;

import com.studytrack.dao.UserDAO;
import com.studytrack.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class AdminDashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label totalUsersLabel;

    @FXML
    private Label activeUsersLabel;

    private User currentUser;

    public void setUser(User user) {
        this.currentUser = user;
        if (welcomeLabel != null) {
            welcomeLabel.setText("Selamat datang, Admin " + user.getName() + "!");
        }
        loadAdminData();
    }

    private void loadAdminData() {
        UserDAO userDAO = new UserDAO();
        List<User> allUsers = userDAO.getAllUsers();

        int totalUsers = allUsers.size();
        long activeUsers = allUsers.stream().filter(User::isActive).count();

        if (totalUsersLabel != null) {
            totalUsersLabel.setText(String.valueOf(totalUsers));
        }
        if (activeUsersLabel != null) {
            activeUsersLabel.setText(String.valueOf(activeUsers));
        }

        System.out.println("[Admin] Total users loaded: " + totalUsers);
    }

    @FXML
    private void openUserManagement() {
        navigateToPage("/fxml/admin-users.fxml", "Kelola User");
    }

    // ✅ DIPERBAIKI: nama method disesuaikan dengan onAction="#openActivityMonitor" di FXML
    @FXML
    private void openActivityMonitor() {
        navigateToPage("/fxml/admin-activities.fxml", "Pantau Aktivitas");
    }

    @FXML
    private void openCategoryManagement() {
        navigateToPage("/fxml/admin-categories.fxml", "Kelola Kategori");
    }

    // ✅ DIPERBAIKI: nama method disesuaikan dengan onAction="#openBackupRestore" di FXML
    @FXML
    private void openBackupRestore() {
        navigateToPage("/fxml/admin-backup.fxml", "Backup & Restore");
    }

    @FXML
    private void logout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();

            Stage stage = getStage();

            if (stage != null) {
                stage.setScene(new Scene(root));
                stage.setTitle("StudyTrack - Login");
                stage.show();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Helper method untuk navigasi
    private void navigateToPage(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = getStage();

            if (stage != null) {
                stage.setScene(new Scene(root));
                stage.setTitle("StudyTrack - " + title);
                stage.show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading " + fxmlPath + ": " + e.getMessage());
        }
    }

    // Helper method untuk mendapatkan Stage
    private Stage getStage() {
        if (welcomeLabel != null && welcomeLabel.getScene() != null) {
            return (Stage) welcomeLabel.getScene().getWindow();
        } else if (totalUsersLabel != null && totalUsersLabel.getScene() != null) {
            return (Stage) totalUsersLabel.getScene().getWindow();
        }
        return null;
    }
}