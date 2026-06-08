package com.studytrack.controller;

import com.studytrack.model.User;
import com.studytrack.service.AuthService;
import com.studytrack.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button loginButton;

    @FXML
    private Button registerButton;  // ← TAMBAHKAN INI

    @FXML
    private Hyperlink registerLink;  // ← TAMBAHKAN INI

    private AuthService authService;

    public LoginController() {
        this.authService = new AuthService();
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String email = emailField.getText();
        String password = passwordField.getText();

        // Reset error
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // Validasi
        if (email.isEmpty() || password.isEmpty()) {
            showError("Email dan password harus diisi!");
            return;
        }

        if (!email.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            showError("Format email tidak valid!");
            return;
        }

        try {
            boolean success = authService.login(email, password);
            if (success) {
                // Simpan session user
                User user = authService.getUserByEmail(email);
                SessionManager.login(user);

                // Navigate ke dashboard
                navigateToDashboard(event);
            } else {
                showError("Email atau password salah!");
            }
        } catch (Exception e) {
            showError("Terjadi kesalahan: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void goToRegister(ActionEvent event) {  // ← TAMBAHKAN METHOD INI
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/register.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showError("Gagal membuka halaman registrasi");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void navigateToDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showError("Gagal membuka dashboard");
        }
    }
}