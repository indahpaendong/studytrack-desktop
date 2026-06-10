package com.studytrack.controller;

import com.studytrack.dao.ActivityDAO;
import com.studytrack.dao.TargetDAO;
import com.studytrack.model.Target;
import com.studytrack.model.User;
import com.studytrack.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;        // ← TAMBAHKAN INI!
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private TextField subjectField;
    @FXML private TextField durationField;
    @FXML private DatePicker deadlinePicker;
    @FXML private VBox targetList;
    @FXML private TextArea notesArea;
    @FXML private TextField actualDurationField;
    @FXML private VBox checklistContainer;
    @FXML private ProgressBar progressBar;
    @FXML private Label progressLabel;
    @FXML private Label totalDaysLabel;
    @FXML private Label avgDurationLabel;
    @FXML private Label streakLabel;
    @FXML private Label achievementLabel;
    @FXML private GridPane calendarGrid;
    @FXML private Button addTargetButton;

    private TargetDAO targetDAO;
    private ActivityDAO activityDAO;
    private User currentUser;
    private Target editingTarget;

    @FXML
    public void initialize() {
        targetDAO = new TargetDAO();
        activityDAO = new ActivityDAO();
        currentUser = SessionManager.getCurrentUser();

        if (currentUser != null) {
            welcomeLabel.setText("Selamat datang, " + currentUser.getName() + "!");
            loadDashboard();
        }
    }

    private void loadDashboard() {
        loadTargets();
        loadTodayActivities();
        loadStatistics();
        loadCalendar();
    }

    // UC-04: Tambah Target
    @FXML
    private void addTarget() {
        String subject = subjectField.getText().trim();
        String durationText = durationField.getText().trim();
        LocalDate deadline = deadlinePicker.getValue();

        if (subject.isEmpty() || durationText.isEmpty() || deadline == null) {
            showAlert("Error", "Semua field harus diisi!");
            return;
        }

        try {
            int duration = Integer.parseInt(durationText);
            if (editingTarget != null) {
                editingTarget.setSubject(subject);
                editingTarget.setDailyDuration(duration);
                editingTarget.setDeadline(deadline);
                if (targetDAO.updateTarget(editingTarget)) {
                    showAlert("Success", "Target berhasil diperbarui!");
                    clearTargetForm();
                    loadTargets();
                } else {
                    showAlert("Error", "Gagal memperbarui target!");
                }
            } else {
                Target target = new Target(currentUser.getId(), subject, duration, deadline, "");
                if (targetDAO.createTarget(target)) {
                    showAlert("Success", "Target berhasil ditambahkan!");
                    clearTargetForm();
                    loadTargets();
                } else {
                    showAlert("Error", "Gagal menambahkan target!");
                }
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Durasi harus berupa angka!");
        }
    }

    private void loadTargets() {
        targetList.getChildren().clear();
        List<Target> targets = targetDAO.getTargetsByUserId(currentUser.getId());

        for (Target target : targets) {
            VBox targetBox = createTargetItem(target);
            targetList.getChildren().add(targetBox);
        }
    }

    private VBox createTargetItem(Target target) {
        // VBox utama dengan class CSS
        VBox box = new VBox(10);
        box.getStyleClass().add("target-item");

        // Label Nama Subject
        Label subjectLabel = new Label(target.getSubject());
        subjectLabel.getStyleClass().add("target-name");

        // Label Detail (Durasi & Deadline)
        Label detailLabel = new Label(
                target.getDailyDuration() + " mnt/hari | " + target.getDeadline()
        );
        detailLabel.getStyleClass().add("target-duration");

        // Tombol Edit
        Button editButton = new Button("Edit");
        editButton.getStyleClass().add("button-edit");
        editButton.setOnAction(e -> editTarget(target));

        // Tombol Hapus
        Button deleteButton = new Button("Hapus");
        deleteButton.getStyleClass().add("button-delete");
        deleteButton.setOnAction(e -> deleteTarget(target.getId()));

        // Container Tombol
        HBox buttonBox = new HBox(10, editButton, deleteButton);
        box.getChildren().addAll(subjectLabel, detailLabel, buttonBox);

        return box;
    }

    // UC-06: Catat Aktivitas
    @FXML
    private void logActivity() {
        String durationText = actualDurationField.getText().trim();
        String notes = notesArea.getText().trim();

        if (durationText.isEmpty()) {
            showAlert("Error", "Masukkan durasi belajar!");
            return;
        }

        try {
            int duration = Integer.parseInt(durationText);

            // Ambil target pertama yang aktif (untuk simplifikasi)
            List<Target> targets = targetDAO.getTargetsByUserId(currentUser.getId());
            if (targets.isEmpty()) {
                showAlert("Error", "Buat target belajar terlebih dahulu!");
                return;
            }

            Target target = targets.get(0);

            if (activityDAO.saveActivity(currentUser.getId(), target.getId(),
                    LocalDate.now(), duration, notes)) {
                showAlert("Success", "Aktivitas berhasil dicatat!");
                actualDurationField.clear();
                notesArea.clear();
                loadTodayActivities();
                loadStatistics();
            } else {
                showAlert("Error", "Gagal mencatat aktivitas!");
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Durasi harus berupa angka!");
        }
    }

    private void loadTodayActivities() {
        checklistContainer.getChildren().clear();
        List<Map<String, Object>> activities = activityDAO.getTodayActivities(
                currentUser.getId(), LocalDate.now()
        );

        for (Map<String, Object> activity : activities) {
            CheckBox checkBox = new CheckBox((String) activity.get("subject"));
            checkBox.setSelected((Boolean) activity.get("isCompleted"));

            Label durationLabel = new Label(
                    "Target: " + activity.get("targetDuration") + " | Aktual: " + activity.get("actualDuration")
            );
            durationLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: gray;");

            checkBox.setOnAction(e -> toggleChecklist((Integer) activity.get("targetId")));

            checklistContainer.getChildren().addAll(checkBox, durationLabel);
        }
    }

    private void toggleChecklist(int targetId) {
        activityDAO.toggleChecklist(currentUser.getId(), targetId, LocalDate.now(), true);
        loadStatistics();
    }

    // UC-09: Load Statistik
    private void loadStatistics() {
        Map<String, Object> stats = activityDAO.getLearningStats(currentUser.getId());
        int streak = activityDAO.getCurrentStreak(currentUser.getId());

        // Set Total Hari
        totalDaysLabel.setText(String.valueOf(stats.getOrDefault("totalDays", 0)));

        // Set Rata-rata Durasi
        Double avgObj = (Double) stats.getOrDefault("avgDuration", 0.0);
        double avg = (avgObj != null) ? avgObj : 0.0;
        avgDurationLabel.setText(String.format("%.0f menit", avg));

        // Set Streak
        streakLabel.setText(streak + " hari");

        // ✅ PERBAIKAN UTAMA: Hitung Persentase Aman
        Integer completedObj = (Integer) stats.getOrDefault("completedDays", 0);
        Integer totalObj = (Integer) stats.getOrDefault("totalDays", 0);

        int completed = (completedObj != null) ? completedObj : 0;
        int total = (totalObj != null) ? totalObj : 0;

        // Cek jika total > 0 sebelum membagi, agar tidak NaN
        double percentage = (total > 0) ? (completed * 100.0) / total : 0;

        achievementLabel.setText(String.format("%.0f%%", percentage));
        progressBar.setProgress(percentage / 100.0);
        progressLabel.setText(String.format("%.0f%%", percentage));
    }

    // UC-10: Load Kalender
    private void loadCalendar() {
        calendarGrid.getChildren().clear();
        YearMonth currentMonth = YearMonth.now();

        // Header bulan
        Label monthLabel = new Label(currentMonth.toString());
        monthLabel.setStyle("-fx-font-weight: bold;");
        GridPane.setConstraints(monthLabel, 0, 0, 7, 1);
        calendarGrid.getChildren().add(monthLabel);

        // Buat kalender sederhana
        int dayOfMonth = 1;
        int row = 1;
        int col = 0;

        while (dayOfMonth <= currentMonth.lengthOfMonth()) {
            Button dayButton = new Button(String.valueOf(dayOfMonth));
            dayButton.setPrefSize(40, 40);

            // Cek apakah ada aktivitas di hari ini
            LocalDate date = LocalDate.of(currentMonth.getYear(), currentMonth.getMonth(), dayOfMonth);
            List<Map<String, Object>> activities = activityDAO.getTodayActivities(currentUser.getId(), date);

            if (!activities.isEmpty()) {
                dayButton.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white;");
            } else {
                dayButton.setStyle("-fx-background-color: #ecf0f1;");
            }

            GridPane.setConstraints(dayButton, col, row);
            calendarGrid.getChildren().add(dayButton);

            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
            dayOfMonth++;
        }
    }

    private void editTarget(Target target) {
        editingTarget = target;
        subjectField.setText(target.getSubject());
        durationField.setText(String.valueOf(target.getDailyDuration()));
        deadlinePicker.setValue(target.getDeadline());
        addTargetButton.setText("Perbarui Target");
    }

    private void deleteTarget(int targetId) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText(null);
        confirm.setContentText("Yakin ingin menghapus target ini?");

        if (confirm.showAndWait().filter(response -> response == ButtonType.OK).isPresent()) {
            if (targetDAO.deleteTarget(targetId)) {
                showAlert("Success", "Target berhasil dihapus!");
                if (editingTarget != null && editingTarget.getId() == targetId) {
                    clearTargetForm();
                }
                loadTargets();
            } else {
                showAlert("Error", "Gagal menghapus target!");
            }
        }
    }

    private void clearTargetForm() {
        editingTarget = null;
        subjectField.clear();
        durationField.clear();
        deadlinePicker.setValue(null);
        addTargetButton.setText("+ Tambah Target");
    }

    @FXML
    private void showDashboard() {
        loadDashboard();
    }

    @FXML
    private void showProfile() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/profile.fxml"));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("StudyTrack - Profil Saya");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void logout() {
        SessionManager.logout();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("StudyTrack - Login");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}