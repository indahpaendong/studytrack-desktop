package com.studytrack;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load halaman login
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));

            Scene scene = new Scene(root, 600, 400);
            primaryStage.setTitle("StudyTrack - Login");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error: Tidak dapat memuat file FXML");
            System.err.println("Pastikan file login.fxml ada di folder resources/fxml/");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}