package com.studytrack.controller;

import com.studytrack.model.User;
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

    // Deklarasi UserDAO sebagai field class
    private UserDAO userDAO;

    // Constructor - inisialisasi UserDAO
    public RegisterController() {
        this.userDAO = new UserDAO();
    }

    @FXML
    private void handleRegister() {
        String nama = namaField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // ===== DEBUG LOGGING =====
        System.out.println("=== REGISTER DEBUG ===");
        System.out.println("Nama: " + nama);
        System.out.println("Email: " + email);
        System.out.println("Password: " + password);
        System.out.println("Confirm Password: " + confirmPassword);

        // ===== VALIDASI INPUT KOSONG =====
        if (nama.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("Semua field harus diisi!");
            return;
        }

        // ===== VALIDASI PASSWORD MINIMAL =====
        if (password.length() < 6) {
            showError("Password minimal 6 karakter!");
            return;
        }

        // ===== VALIDASI PASSWORD COCOK =====
        if (!password.equals(confirmPassword)) {
            showError("Password dan konfirmasi password tidak cocok!");
            return;
        }

        // ===== VALIDASI FORMAT EMAIL =====
        if (!email.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            showError("Format email tidak valid!");
            return;
        }

        // ===== CEK EMAIL SUDAH TERDAFTAR =====
        System.out.println("Mengecek apakah email sudah terdaftar...");
        User existingUser = userDAO.findByEmail(email);

        if (existingUser != null) {
            System.out.println("ERROR: Email sudah terdaftar!");
            System.out.println("User existing: " + existingUser.getNama() + " (ID: " + existingUser.getId() + ")");
            showError("Email sudah terdaftar. Gunakan email lain!");
            return;
        } else {
            System.out.println("OK: Email belum terdaftar, lanjut register");
        }

        // ===== PROSES REGISTRASI =====
        try {
            System.out.println("Membuat user baru...");
            User newUser = new User(email, password, nama);

            System.out.println("Menyimpan ke database...");
            boolean success = userDAO.save(newUser);

            if (success) {
                System.out.println("SUCCESS: Registrasi berhasil!");
                showSuccess("Registrasi berhasil! Silakan login.");
                goToLogin();
            } else {
                System.out.println("FAILED: Gagal menyimpan ke database");
                showError("Gagal mendaftar. Silakan coba lagi.");
            }
        } catch (Exception e) {
            System.out.println("EXCEPTION: " + e.getMessage());
            e.printStackTrace();
            showError("Terjadi kesalahan: " + e.getMessage());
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
            showError("Gagal membuka halaman login");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);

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