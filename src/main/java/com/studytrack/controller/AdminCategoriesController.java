package com.studytrack.controller;

import com.studytrack.dao.CategoryDAO;
import com.studytrack.model.Category;
import com.studytrack.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class AdminCategoriesController {

    @FXML private TableView<Category> categoryTable;
    @FXML private TableColumn<Category, Integer> idColumn;
    @FXML private TableColumn<Category, String> nameColumn;
    @FXML private TableColumn<Category, String> descriptionColumn;
    @FXML private TableColumn<Category, String> createdColumn;

    @FXML private TextField nameField;
    @FXML private TextField searchField;
    @FXML private TextArea descriptionArea;
    @FXML private Label messageLabel;

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private List<Category> allCategories;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        createdColumn.setCellValueFactory(cell -> {
            if (cell.getValue().getCreatedAt() == null) return null;
            return new javafx.beans.property.SimpleStringProperty(cell.getValue().getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        });

        categoryTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                nameField.setText(newV.getName());
                descriptionArea.setText(newV.getDescription());
            }
        });

        refreshList();
    }

    @FXML
    private void addOrUpdateCategory() {
        String name = nameField.getText().trim();
        String desc = descriptionArea.getText().trim();
        if (name.isEmpty()) {
            messageLabel.setText("Nama kategori harus diisi.");
            return;
        }

        Category selected = categoryTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            selected.setName(name);
            selected.setDescription(desc);
            if (categoryDAO.updateCategory(selected)) {
                messageLabel.setText("Kategori diperbarui.");
            } else {
                messageLabel.setText("Gagal memperbarui kategori.");
            }
        } else {
            Category c = new Category(name, desc);
            if (categoryDAO.createCategory(c)) {
                messageLabel.setText("Kategori dibuat.");
            } else {
                messageLabel.setText("Gagal membuat kategori.");
            }
        }
        refreshList();
        clearForm();
    }

    @FXML
    private void deleteCategory() {
        Category selected = categoryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Pilih kategori terlebih dahulu.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Hapus kategori ini?", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            if (categoryDAO.deleteCategory(selected.getId())) {
                messageLabel.setText("Kategori dihapus.");
            } else {
                messageLabel.setText("Gagal menghapus kategori.");
            }
            refreshList();
            clearForm();
        }
    }

    @FXML
    private void filterCategories() {
        String filter = searchField.getText().trim().toLowerCase();
        if (filter.isEmpty()) {
            categoryTable.getItems().setAll(allCategories);
            return;
        }
        List<Category> filtered = allCategories.stream()
                .filter(c -> c.getName().toLowerCase().contains(filter) || (c.getDescription() != null && c.getDescription().toLowerCase().contains(filter)))
                .collect(Collectors.toList());
        categoryTable.getItems().setAll(filtered);
    }

    @FXML
    private void refreshList() {
        allCategories = categoryDAO.getAllCategories();
        categoryTable.getItems().setAll(allCategories);
        messageLabel.setText("Daftar kategori diperbarui.");
    }

    @FXML
    private void clearForm() {
        nameField.clear();
        descriptionArea.clear();
        categoryTable.getSelectionModel().clearSelection();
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

