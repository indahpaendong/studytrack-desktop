package com.studytrack.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Target {
    private int id;
    private int userId;
    private String subject;
    private int dailyDuration; // dalam menit
    private LocalDate deadline;
    private String description;
    private String status;
    private LocalDateTime createdAt;

    // Constructor kosong
    public Target() {}

    // Constructor untuk create target
    public Target(int userId, String subject, int dailyDuration, LocalDate deadline, String description) {
        this.userId = userId;
        this.subject = subject;
        this.dailyDuration = dailyDuration;
        this.deadline = deadline;
        this.description = description;
        this.status = "active";
    }

    // Getters dan Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public int getDailyDuration() { return dailyDuration; }
    public void setDailyDuration(int dailyDuration) { this.dailyDuration = dailyDuration; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}