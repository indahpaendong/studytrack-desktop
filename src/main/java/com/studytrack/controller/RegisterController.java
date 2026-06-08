package com.studytrack.controller;
import com.studytrack.model.User;
import com.studytrack.dao.UserDAO;
import com.studytrack.dao.UserDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
// ===============================

public class RegisterController {

    @FXML
    private TextField namaField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void handleRegister() {
        String nama = namaField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validasi input
        if (nama.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Semua field harus diisi!");
            return;
        }

        if (password.length() < 6) {
            showError("Password minimal 6 karakter!");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Password tidak cocok!");
            return;
        }

        // Validasi format email
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showError("Format email tidak valid!");
            return;
        }

        // Proses registrasi
        UserDAO userDAO = new UserDAO();
        User newUser = new User(email, password, nama);

        boolean success = userDAO.register(newUser);

        if (success) {
            showSuccess("Registrasi berhasil! Silakan login.");
            goToLogin();
        } else {
            showError("Email sudah terdaftar. Gunakan email lain!");
        }
    }

    @FXML
    private void goToLogin() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) namaField.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setTitle("StudyTrack - Login");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);

        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Registrasi Gagal");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Registrasi Berhasil");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}