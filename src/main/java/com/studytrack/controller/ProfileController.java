package com.studytrack.controller;

import com.studytrack.model.User;
import com.studytrack.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ProfileController {

    @FXML private Label lblProfileName;
    @FXML private Label lblProfileEmail;
    @FXML private TextField txtName;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtNewPassword;
    @FXML private PasswordField txtConfirmPassword;

    private User currentUser;

    @FXML
    public void initialize() {
        // Ambil data user yang sedang login
        currentUser = SessionManager.getCurrentUser();

        if (currentUser != null) {
            lblProfileName.setText(currentUser.getName());
            lblProfileEmail.setText(currentUser.getEmail());

            txtName.setText(currentUser.getName());
            txtEmail.setText(currentUser.getEmail());
        }
    }

    // Fungsi Simpan Profil
    @FXML
    private void saveProfile() {
        String newName = txtName.getText().trim();
        String newPass = txtNewPassword.getText();
        String confirmPass = txtConfirmPassword.getText();

        if (newName.isEmpty()) {
            showAlert("Error", "Nama tidak boleh kosong!");
            return;
        }

        // Jika ada input password baru
        if (!newPass.isEmpty()) {
            if (!newPass.equals(confirmPass)) {
                showAlert("Error", "Konfirmasi password tidak cocok!");
                return;
            }
            // Di sini nanti panggil UserDAO.updatePassword(currentUser.getId(), newPass)
            // Untuk sekarang kita simulasi saja
        }

        // Update User object di memory
        currentUser.setName(newName);

        // Di sini nanti panggil UserDAO.updateProfile(currentUser)

        lblProfileName.setText(newName);

        showAlert("Sukses", "Profil berhasil diperbarui!");

        // Kosongkan field password setelah simpan
        txtNewPassword.clear();
        txtConfirmPassword.clear();
    }

    @FXML
    private void cancelEdit() {
        // Reset form ke data awal
        initialize();
        txtNewPassword.clear();
        txtConfirmPassword.clear();
    }

    @FXML
    private void goToDashboard() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/dashboard.fxml"));
            Stage stage = (Stage) lblProfileName.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("StudyTrack - Dashboard");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void logout() {
        SessionManager.logout();
        goToDashboard(); // Atau redirect ke login
    }

    // Fitur Keamanan (Placeholder)
    @FXML
    private void changePassword() {
        showAlert("Info", "Fitur Ubah Password akan segera hadir!");
    }

    @FXML
    private void logoutAllDevices() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout Semua Perangkat");
        alert.setHeaderText("Apakah Anda yakin?");
        alert.setContentText("Anda akan logout dari semua perangkat lain.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            showAlert("Sukses", "Berhasil logout dari perangkat lain.");
            logout();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}