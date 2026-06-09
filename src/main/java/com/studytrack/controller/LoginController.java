package com.studytrack.controller;

import com.studytrack.Main;
import com.studytrack.dao.UserDAO;
import com.studytrack.model.User;
import com.studytrack.util.SessionManager;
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

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Email dan password harus diisi!");
            return;
        }

        UserDAO dao = new UserDAO();
        User user = dao.login(email, password);

        if (user != null) {
            SessionManager.login(user);

            try {
                String nextPage = "/fxml/dashboard.fxml";
                String title = "StudyTrack - Dashboard";
                if (user.getRole() != null && user.getRole().equalsIgnoreCase("admin")) {
                    nextPage = "/fxml/admin-dashboard.fxml";
                    title = "StudyTrack - Admin Dashboard";
                }

                Parent root = FXMLLoader.load(getClass().getResource(nextPage));
                Stage stage = (Stage) emailField.getScene().getWindow();
                Scene scene = new Scene(root, 900, 600);
                stage.setTitle(title);
                stage.setScene(scene);
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
                showError("Gagal membuka dashboard");
            }
        } else {
            showError("Email atau password salah!");
        }
    }

    @FXML
    private void goToRegister() {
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

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);

        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Login Gagal");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}