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
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    // Fungsi Login
    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Error", "Email dan password harus diisi!");
            return;
        }

        UserDAO dao = new UserDAO();
        User user = dao.login(email, password);

        if (user != null) {
            SessionManager.login(user);
            try {
                // Load FXML berdasarkan role
                String fxmlPath;
                if ("admin".equals(user.getRole())) {
                    fxmlPath = "/fxml/admin-dashboard.fxml";
                } else {
                    fxmlPath = "/fxml/dashboard.fxml";
                }

                FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                Parent root = loader.load();

                // ✅ HAPUS bagian yang error - kita skip setUser untuk sementara

                Stage stage = (Stage) emailField.getScene().getWindow();
                Scene scene = new Scene(root);
                stage.setTitle("StudyTrack - Dashboard");
                stage.setScene(scene);
                stage.show();

            } catch (IOException e) {
                e.printStackTrace();
                showError("Error", "Gagal memuat dashboard: " + e.getMessage());
            }
        } else {
            showError("Login Gagal", "Email atau password salah!");
        }
    }

    // Pindah ke Halaman Registrasi
    @FXML
    private void handleRegister() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/register.fxml"));
            Stage stage = (Stage) emailField.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setTitle("StudyTrack - Registrasi");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void forgotPassword() {
        showError("Info", "Fitur Lupa Password belum tersedia. Silakan hubungi admin.");
    }

    // Fitur Toggle Show/Hide Password
    @FXML
    private void togglePassword() {
        String currentText = passwordField.getText();
        if (!currentText.isEmpty()) {
            // Logika sederhana untuk toggle (biasanya butuh TextField terpisah untuk show/hide text)
            // Untuk saat ini kita abaikan karena kompleksitas FXML,
            // atau gunakan TextField standar dengan promptText "Password"
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}