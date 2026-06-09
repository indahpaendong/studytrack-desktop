package com.studytrack.controller;

import com.studytrack.dao.UserDAO;
import com.studytrack.model.User;
import com.studytrack.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class ProfileController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label messageLabel;

    private User currentUser;
    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            nameField.setText(currentUser.getName());
            emailField.setText(currentUser.getEmail());
            messageLabel.setText("");
        }
    }

    @FXML
    private void saveProfile() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (name.isEmpty() || email.isEmpty()) {
            showError("Nama dan email harus diisi.");
            return;
        }

        if (!password.isBlank()) {
            if (password.length() < 6) {
                showError("Password minimal 6 karakter.");
                return;
            }
            if (!password.equals(confirmPassword)) {
                showError("Password tidak cocok.");
                return;
            }
        }

        User updateUser = new User();
        updateUser.setId(currentUser.getId());
        updateUser.setName(name);
        updateUser.setEmail(email);
        if (!password.isBlank()) {
            updateUser.setPasswordHash(password);
        }

        if (userDAO.updateProfile(updateUser)) {
            currentUser.setName(name);
            currentUser.setEmail(email);
            SessionManager.login(currentUser);
            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText("Profil berhasil diperbarui.");
            passwordField.clear();
            confirmPasswordField.clear();
        } else {
            showError("Gagal memperbarui profil. Coba lagi.");
        }
    }

    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/dashboard.fxml"));
            Stage stage = (Stage) nameField.getScene().getWindow();
            Scene scene = new Scene(root, 900, 600);
            stage.setTitle("StudyTrack - Dashboard");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showError("Gagal kembali ke dashboard.");
        }
    }

    @FXML
    private void logout() {
        SessionManager.logout();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) nameField.getScene().getWindow();
            Scene scene = new Scene(root, 600, 400);
            stage.setTitle("StudyTrack - Login");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showError("Gagal logout.");
        }
    }

    private void showError(String message) {
        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText(message);

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Profil Gagal Disimpan");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
