package com.studytrack.dao;

import com.studytrack.model.Target;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TargetDAO {

    // UC-04: Buat Target Baru
    public boolean createTarget(Target target) {
        // Validasi: Deadline tidak boleh di masa lalu
        if (target.getDeadline().isBefore(LocalDate.now())) {
            return false;
        }

        String sql = "INSERT INTO targets (user_id, subject, daily_duration, deadline, description, status) VALUES (?, ?, ?, ?, ?, 'active')";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, target.getUserId());
            ps.setString(2, target.getSubject());
            ps.setInt(3, target.getDailyDuration());
            ps.setDate(4, Date.valueOf(target.getDeadline()));
            ps.setString(5, target.getDescription());

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateTarget(Target target) {
        if (target.getDeadline().isBefore(LocalDate.now())) {
            return false;
        }

        String sql = "UPDATE targets SET subject = ?, daily_duration = ?, deadline = ?, description = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, target.getSubject());
            ps.setInt(2, target.getDailyDuration());
            ps.setDate(3, Date.valueOf(target.getDeadline()));
            ps.setString(4, target.getDescription());
            ps.setInt(5, target.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Mengambil semua target milik user tertentu (Untuk Dashboard)
    public List<Target> getTargetsByUserId(int userId) {
        List<Target> targets = new ArrayList<>();
        String sql = "SELECT * FROM targets WHERE user_id = ? ORDER BY deadline ASC";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Target t = new Target();
                t.setId(rs.getInt("id"));
                t.setUserId(rs.getInt("user_id"));
                t.setSubject(rs.getString("subject"));
                t.setDailyDuration(rs.getInt("daily_duration"));
                t.setDeadline(rs.getDate("deadline").toLocalDate());
                t.setDescription(rs.getString("description"));
                t.setStatus(rs.getString("status"));
                targets.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return targets;
    }

    // UC-05: Hapus Target
    public boolean deleteTarget(int targetId) {
        String sql = "DELETE FROM targets WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, targetId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}