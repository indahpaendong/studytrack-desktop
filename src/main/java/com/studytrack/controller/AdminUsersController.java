package com.studytrack.controller;

import com.studytrack.dao.UserDAO;
import com.studytrack.model.User;
import com.studytrack.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class AdminUsersController {

    @FXML
    private TableView<User> usersTable;

    @FXML
    private TableColumn<User, Integer> idColumn;

    @FXML
    private TableColumn<User, String> nameColumn;

    @FXML
    private TableColumn<User, String> emailColumn;

    @FXML
    private TableColumn<User, String> roleColumn;

    @FXML
    private TableColumn<User, Boolean> activeColumn;

    @FXML
    private TextField searchField;

    @FXML
    private Button activateButton;

    @FXML
    private Button deactivateButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Label messageLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        activeColumn.setCellValueFactory(new PropertyValueFactory<>("active"));

        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = newSelection != null;
            activateButton.setDisable(!hasSelection);
            deactivateButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });

        loadUsers();
    }

    private void loadUsers() {
        List<User> users = userDAO.getAllUsers();
        String filter = searchField != null ? searchField.getText().trim().toLowerCase() : "";
        if (!filter.isEmpty()) {
            users = users.stream()
                    .filter(u -> u.getName().toLowerCase().contains(filter) || u.getEmail().toLowerCase().contains(filter) || u.getRole().toLowerCase().contains(filter))
                    .collect(Collectors.toList());
        }
        usersTable.getItems().setAll(users);
    }

    @FXML
    private void searchUsers() {
        loadUsers();
    }

    @FXML
    private void activateSelectedUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        if (userDAO.updateUserStatus(selected.getId(), true)) {
            messageLabel.setText("Akun diaktifkan.");
            loadUsers();
        } else {
            showError("Gagal mengaktifkan akun.");
        }
    }

    @FXML
    private void deactivateSelectedUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        if (userDAO.updateUserStatus(selected.getId(), false)) {
            messageLabel.setText("Akun dinonaktifkan.");
            loadUsers();
        } else {
            showError("Gagal menonaktifkan akun.");
        }
    }

    @FXML
    private void deleteSelectedUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Hapus Akun");
        alert.setHeaderText(null);
        alert.setContentText("Apakah Anda yakin ingin menghapus akun ini?");

        alert.showAndWait().ifPresent(response -> {
            if (response == javafx.scene.control.ButtonType.OK) {
                if (userDAO.deleteUser(selected.getId())) {
                    messageLabel.setText("Akun berhasil dihapus.");
                    loadUsers();
                } else {
                    showError("Gagal menghapus akun.");
                }
            }
        });
    }

    @FXML
    private void refreshList() {
        loadUsers();
        messageLabel.setText("Daftar user diperbarui.");
    }

    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/admin-dashboard.fxml"));
            Stage stage = (Stage) usersTable.getScene().getWindow();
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
            Stage stage = (Stage) usersTable.getScene().getWindow();
            Scene scene = new Scene(root, 600, 400);
            stage.setTitle("StudyTrack - Login");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Gagal logout.");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
