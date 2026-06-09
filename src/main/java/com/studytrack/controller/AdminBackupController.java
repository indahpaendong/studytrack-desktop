package com.studytrack.controller;

import com.studytrack.util.BackupUtil;
import com.studytrack.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class AdminBackupController {

    @FXML private Label messageLabel;

    @FXML
    private void exportBackup() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Backup");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("SQL Files", "*.sql"));
        File file = chooser.showSaveDialog(messageLabel.getScene().getWindow());
        if (file == null) return;
        boolean ok = BackupUtil.exportBackup(Path.of(file.getAbsolutePath()));
        messageLabel.setText(ok ? "Backup berhasil diekspor." : "Gagal mengekspor backup.");
    }

    @FXML
    private void importBackup() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Import Backup");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("SQL Files", "*.sql"));
        File file = chooser.showOpenDialog(messageLabel.getScene().getWindow());
        if (file == null) return;
        boolean ok = BackupUtil.restoreBackup(Path.of(file.getAbsolutePath()));
        messageLabel.setText(ok ? "Backup berhasil diimpor." : "Gagal mengimpor backup.");
    }

    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/admin-dashboard.fxml"));
            Stage stage = (Stage) messageLabel.getScene().getWindow();
            Scene scene = new Scene(root, 900, 600);
            stage.setTitle("StudyTrack - Admin Dashboard");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Gagal kembali ke dashboard.");
        }
    }

    @FXML
    private void logout() {
        SessionManager.logout();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) messageLabel.getScene().getWindow();
            Scene scene = new Scene(root, 600, 400);
            stage.setTitle("StudyTrack - Login");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Gagal logout.");
        }
    }
}

