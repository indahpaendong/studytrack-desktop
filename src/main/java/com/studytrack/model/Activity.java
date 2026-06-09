package com.studytrack.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Activity {
    private int id;
    private int userId;
    private int targetId;
    private LocalDate activityDate;
    private int actualDuration; // dalam menit
    private String notes;
    private boolean isCompleted;
    private LocalDateTime updatedAt;

    // Constructor kosong
    public Activity() {}

    // Constructor untuk create activity
    public Activity(int userId, int targetId, LocalDate activityDate, int actualDuration, String notes) {
        this.userId = userId;
        this.targetId = targetId;
        this.activityDate = activityDate;
        this.actualDuration = actualDuration;
        this.notes = notes;
        this.isCompleted = false;
    }

    // Constructor lengkap
    public Activity(int id, int userId, int targetId, LocalDate activityDate, int actualDuration,
                    String notes, boolean isCompleted, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.targetId = targetId;
        this.activityDate = activityDate;
        this.actualDuration = actualDuration;
        this.notes = notes;
        this.isCompleted = isCompleted;
        this.updatedAt = updatedAt;
    }

    // Getters dan Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getTargetId() { return targetId; }
    public void setTargetId(int targetId) { this.targetId = targetId; }

    public LocalDate getActivityDate() { return activityDate; }
    public void setActivityDate(LocalDate activityDate) { this.activityDate = activityDate; }

    public int getActualDuration() { return actualDuration; }
    public void setActualDuration(int actualDuration) { this.actualDuration = actualDuration; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
