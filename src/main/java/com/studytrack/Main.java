package com.studytrack;

import com.studytrack.util.DatabaseManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {

            // Inisialisasi database SQLite
            System.out.println("=== INIT DATABASE ===");
            DatabaseManager.initDatabase();

            // Load halaman login
            Parent root = FXMLLoader.load(
                    getClass().getResource("/fxml/login.fxml")
            );

            Scene scene = new Scene(root, 600, 400);

            primaryStage.setTitle("StudyTrack - Login");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();

        } catch (Exception e) {
            System.err.println("❌ Gagal menjalankan aplikasi:");
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
        // Tutup koneksi database saat aplikasi ditutup
        DatabaseManager.closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}