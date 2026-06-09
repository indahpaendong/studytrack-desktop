package com.studytrack.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActivityDAO {

    // UC-06: Input Aktivitas Harian
    public boolean saveActivity(int userId, int targetId, LocalDate date, int duration, String notes) {
        String sql = """
            INSERT INTO daily_activities (user_id, target_id, activity_date, actual_duration, notes, is_completed)
            VALUES (?, ?, ?, ?, ?, 1)
            ON DUPLICATE KEY UPDATE 
                actual_duration = VALUES(actual_duration),
                notes = VALUES(notes),
                is_completed = 1,
                updated_at = CURRENT_TIMESTAMP
            """;

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, targetId);
            ps.setDate(3, Date.valueOf(date));
            ps.setInt(4, duration);
            ps.setString(5, notes);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // UC-07: Toggle Checklist
    public boolean toggleChecklist(int userId, int targetId, LocalDate date, boolean isCompleted) {
        String sql = """
            INSERT INTO daily_activities (user_id, target_id, activity_date, is_completed)
            VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE 
                is_completed = VALUES(is_completed),
                updated_at = CURRENT_TIMESTAMP
            """;

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, targetId);
            ps.setDate(3, Date.valueOf(date));
            ps.setInt(4, isCompleted ? 1 : 0);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Ambil aktivitas hari ini untuk user tertentu
    public List<Map<String, Object>> getTodayActivities(int userId, LocalDate date) {
        List<Map<String, Object>> activities = new ArrayList<>();
        String sql = """
            SELECT da.*, t.subject, t.daily_duration as target_duration
            FROM daily_activities da
            JOIN targets t ON da.target_id = t.id
            WHERE da.user_id = ? AND da.activity_date = ?
            """;

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(date));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> activity = new HashMap<>();
                activity.put("id", rs.getInt("id"));
                activity.put("targetId", rs.getInt("target_id"));
                activity.put("subject", rs.getString("subject"));
                activity.put("actualDuration", rs.getInt("actual_duration"));
                activity.put("targetDuration", rs.getInt("target_duration"));
                activity.put("notes", rs.getString("notes"));
                activity.put("isCompleted", rs.getBoolean("is_completed"));
                activities.add(activity);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return activities;
    }

    // UC-09: Dapatkan statistik belajar
    public Map<String, Object> getLearningStats(int userId) {
        Map<String, Object> stats = new HashMap<>();

        String sql = """
            SELECT 
                COUNT(DISTINCT activity_date) as total_days,
                SUM(actual_duration) as total_minutes,
                AVG(actual_duration) as avg_duration,
                SUM(CASE WHEN is_completed = 1 THEN 1 ELSE 0 END) as completed_days
            FROM daily_activities
            WHERE user_id = ?
            """;

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                stats.put("totalDays", rs.getInt("total_days"));
                stats.put("totalMinutes", rs.getInt("total_minutes"));
                stats.put("avgDuration", rs.getDouble("avg_duration"));
                stats.put("completedDays", rs.getInt("completed_days"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return stats;
    }

    // Hitung streak belajar
    public int getCurrentStreak(int userId) {
        // Query untuk menghitung hari berturut-turut
        String sql = """
            SELECT COUNT(*) as streak FROM (
                SELECT @row := @row + 1 as row_num, activity_date
                FROM daily_activities, (SELECT @row := 0) r
                WHERE user_id = ? AND is_completed = 1
                ORDER BY activity_date DESC
            ) ranked
            WHERE DATEDIFF(CURDATE(), activity_date) = row_num - 1
            """;

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("streak");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public java.util.List<com.studytrack.model.ActivityRecord> getAllActivityRecords() {
        java.util.List<com.studytrack.model.ActivityRecord> records = new java.util.ArrayList<>();
        String sql = "SELECT da.id, u.name as user_name, t.subject as target_subject, da.activity_date, da.actual_duration, da.is_completed, da.notes " +
                "FROM daily_activities da " +
                "JOIN users u ON da.user_id = u.id " +
                "JOIN targets t ON da.target_id = t.id " +
                "ORDER BY da.activity_date DESC";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                com.studytrack.model.ActivityRecord record = new com.studytrack.model.ActivityRecord(
                        rs.getInt("id"),
                        rs.getString("user_name"),
                        rs.getString("target_subject"),
                        rs.getDate("activity_date").toLocalDate(),
                        rs.getInt("actual_duration"),
                        rs.getBoolean("is_completed"),
                        rs.getString("notes")
                );
                records.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return records;
    }
}