package com.studytrack.controller;

import com.studytrack.dao.ActivityDAO;
import com.studytrack.model.ActivityRecord;
import com.studytrack.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class AdminActivitiesController {

    @FXML
    private TableView<ActivityRecord> activityTable;

    @FXML
    private TableColumn<ActivityRecord, Integer> idColumn;

    @FXML
    private TableColumn<ActivityRecord, String> userColumn;

    @FXML
    private TableColumn<ActivityRecord, String> targetColumn;

    @FXML
    private TableColumn<ActivityRecord, LocalDate> dateColumn;

    @FXML
    private TableColumn<ActivityRecord, Integer> durationColumn;

    @FXML
    private TableColumn<ActivityRecord, Boolean> completedColumn;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private TextField searchField;

    @FXML
    private Label messageLabel;

    private final ActivityDAO activityDAO = new ActivityDAO();
    private List<ActivityRecord> allRecords;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        userColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));
        targetColumn.setCellValueFactory(new PropertyValueFactory<>("targetSubject"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("activityDate"));
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("actualDuration"));
        completedColumn.setCellValueFactory(new PropertyValueFactory<>("completed"));
        allRecords = activityDAO.getAllActivityRecords();
        activityTable.getItems().setAll(allRecords);
    }

    @FXML
    private void filterActivities() {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        String filter = searchField.getText().trim().toLowerCase();

        List<ActivityRecord> filtered = allRecords.stream()
                .filter(record -> {
                    boolean matchesDate = true;
                    if (start != null) {
                        matchesDate = !record.getActivityDate().isBefore(start);
                    }
                    if (matchesDate && end != null) {
                        matchesDate = !record.getActivityDate().isAfter(end);
                    }
                    boolean matchesText = filter.isEmpty() ||
                            record.getUserName().toLowerCase().contains(filter) ||
                            record.getTargetSubject().toLowerCase().contains(filter) ||
                            record.getNotes().toLowerCase().contains(filter);
                    return matchesDate && matchesText;
                })
                .collect(Collectors.toList());

        activityTable.getItems().setAll(filtered);
    }

    @FXML
    private void refreshList() {
        allRecords = activityDAO.getAllActivityRecords();
        activityTable.getItems().setAll(allRecords);
        messageLabel.setText("Daftar aktivitas diperbarui.");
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
