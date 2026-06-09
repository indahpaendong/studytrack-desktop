package com.studytrack.controller;

import com.studytrack.dao.UserDAO;
import com.studytrack.model.User;
import com.studytrack.util.SessionManager;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.scene.input.KeyEvent;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.List;

public class AdminUsersController {

    @FXML private Label infoLabel;
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> idCol;
    @FXML private TableColumn<User, String> nameCol;
    @FXML private TableColumn<User, String> emailCol;
    @FXML private TableColumn<User, String> roleCol;
    @FXML private TableColumn<User, String> statusCol;
    @FXML private TableColumn<User, User> actionsCol;
    @FXML private TextField searchField;
    @FXML private Button activateButton;
    @FXML private Button deactivateButton;
    @FXML private Button deleteButton;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        nameCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getName()));
        emailCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEmail()));
        roleCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getRole()));
        statusCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().isActive() ? "Active" : "Inactive"));

        if (actionsCol == null) {
            actionsCol = (TableColumn<User, User>) usersTable.getColumns().stream()
                    .filter(col -> "Aksi".equals(col.getText()))
                    .findFirst()
                    .orElse(null);
            if (actionsCol == null) {
                System.err.println("[ERROR] actionsCol injection failed and fallback lookup could not find column.");
            }
        }

        if (actionsCol != null) {
            actionsCol.setCellFactory(col -> new TableCell<>() {
                private final Button toggleBtn = new Button();
                private final Button deleteBtn = new Button("Hapus");
                private final HBox box = new HBox(8, toggleBtn, deleteBtn);

                {
                    toggleBtn.setOnAction(e -> {
                        User user = getTableView().getItems().get(getIndex());
                        boolean newStatus = !user.isActive();
                        if (userDAO.updateUserStatus(user.getId(), newStatus)) {
                            user.setActive(newStatus);
                            refreshTable();
                        } else {
                            showAlert("Error", "Gagal mengubah status pengguna.");
                        }
                    });

                    deleteBtn.setOnAction(e -> {
                        User user = getTableView().getItems().get(getIndex());
                        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Hapus akun ini?", ButtonType.OK, ButtonType.CANCEL);
                        confirm.setHeaderText(null);
                        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                            if (userDAO.deleteUser(user.getId())) {
                                refreshTable();
                            } else {
                                showAlert("Error", "Gagal menghapus pengguna.");
                            }
                        }
                    });
                }

                @Override
                protected void updateItem(User user, boolean empty) {
                    super.updateItem(user, empty);
                    if (empty || user == null) {
                        setGraphic(null);
                    } else {
                        toggleBtn.setText(user.isActive() ? "Nonaktifkan" : "Aktifkan");
                        setGraphic(box);
                    }
                }
            });
        }

        loadUsers();

        // Enable/disable action buttons based on selection
        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            boolean has = newSel != null;
            activateButton.setDisable(!has);
            deactivateButton.setDisable(!has);
            deleteButton.setDisable(!has);
        });
    }

    private void loadUsers() {
        List<User> users = userDAO.getAllUsers();
        usersTable.getItems().setAll(users);
        infoLabel.setText("Total pengguna: " + users.size());
    }

    private void refreshTable() {
        int sel = usersTable.getSelectionModel().getSelectedIndex();
        loadUsers();
        if (sel >= 0 && sel < usersTable.getItems().size()) usersTable.getSelectionModel().select(sel);
    }

    @FXML
    private void refreshList() {
        loadUsers();
    }

    @FXML
    private void searchUsers() {
        String q = (searchField != null) ? searchField.getText().trim().toLowerCase() : "";
        if (q.isEmpty()) {
            loadUsers();
            return;
        }
        java.util.List<User> all = userDAO.getAllUsers();
        java.util.List<User> filtered = new java.util.ArrayList<>();
        for (User u : all) {
            if ((u.getName() != null && u.getName().toLowerCase().contains(q)) ||
                (u.getEmail() != null && u.getEmail().toLowerCase().contains(q)) ||
                (u.getRole() != null && u.getRole().toLowerCase().contains(q))) {
                filtered.add(u);
            }
        }
        usersTable.getItems().setAll(filtered);
        infoLabel.setText("Total pengguna: " + filtered.size());
    }

    @FXML
    private void searchUsers(KeyEvent e) {
        searchUsers();
    }

    @FXML
    private void activateSelectedUser() {
        User sel = usersTable.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (userDAO.updateUserStatus(sel.getId(), true)) {
            sel.setActive(true);
            refreshTable();
        } else {
            showAlert("Error", "Gagal mengaktifkan pengguna.");
        }
    }

    @FXML
    private void deactivateSelectedUser() {
        User sel = usersTable.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (userDAO.updateUserStatus(sel.getId(), false)) {
            sel.setActive(false);
            refreshTable();
        } else {
            showAlert("Error", "Gagal menonaktifkan pengguna.");
        }
    }

    @FXML
    private void deleteSelectedUser() {
        User sel = usersTable.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Hapus akun ini?", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            if (userDAO.deleteUser(sel.getId())) {
                refreshTable();
            } else {
                showAlert("Error", "Gagal menghapus pengguna.");
            }
        }
    }

    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/admin-dashboard.fxml"));
            Stage stage = (Stage) infoLabel.getScene().getWindow();
            Scene scene = new Scene(root, 900, 600);
            stage.setTitle("StudyTrack - Admin Dashboard");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void logout() {
        SessionManager.logout();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) infoLabel.getScene().getWindow();
            Scene scene = new Scene(root, 600, 400);
            stage.setTitle("StudyTrack - Login");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}

