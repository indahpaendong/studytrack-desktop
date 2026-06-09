package com.studytrack.model;

import java.time.LocalDate;

public class ActivityRecord {
    private int id;
    private String userName;
    private String targetSubject;
    private LocalDate activityDate;
    private int actualDuration;
    private boolean completed;
    private String notes;

    public ActivityRecord() {}

    public ActivityRecord(int id, String userName, String targetSubject, LocalDate activityDate,
                          int actualDuration, boolean completed, String notes) {
        this.id = id;
        this.userName = userName;
        this.targetSubject = targetSubject;
        this.activityDate = activityDate;
        this.actualDuration = actualDuration;
        this.completed = completed;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getTargetSubject() {
        return targetSubject;
    }

    public void setTargetSubject(String targetSubject) {
        this.targetSubject = targetSubject;
    }

    public LocalDate getActivityDate() {
        return activityDate;
    }

    public void setActivityDate(LocalDate activityDate) {
        this.activityDate = activityDate;
    }

    public int getActualDuration() {
        return actualDuration;
    }

    public void setActualDuration(int actualDuration) {
        this.actualDuration = actualDuration;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
