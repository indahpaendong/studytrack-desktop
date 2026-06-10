package com.studytrack.dao;

import com.studytrack.model.User;
import com.studytrack.util.DatabaseManager;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // UC-01: Registrasi Akun
    public boolean register(User user) {
        String sql = "INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            String hashedPassword = BCrypt.hashpw(user.getPasswordHash(), BCrypt.gensalt());
            ps.setString(3, hashedPassword);
            ps.setString(4, "user");

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("[ERROR] Registration failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // UC-02: Login
    public User login(String email, String password) {
        String sql = "SELECT * FROM users WHERE email = ? AND is_active = 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");

                // Konversi prefix hash agar kompatibel dengan jBCrypt Java
                if (storedHash != null && storedHash.startsWith("$2y$")) {
                    storedHash = "$2a$" + storedHash.substring(4);
                } else if (storedHash != null && storedHash.startsWith("$2b$")) {
                    storedHash = "$2a$" + storedHash.substring(4);
                }

                if (BCrypt.checkpw(password, storedHash)) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("role"),
                            rs.getInt("is_active") == 1
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User user = new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getInt("is_active") == 1
                );
                // ✅ Fix SQLite: pakai getString bukan getTimestamp
                String createdAt = rs.getString("created_at");
                if (createdAt != null) {
                    user.setCreatedAt(LocalDateTime.parse(createdAt.replace(" ", "T")));
                }
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getInt("is_active") == 1
                );
                // ✅ Fix SQLite: pakai getString bukan getTimestamp
                String createdAt = rs.getString("created_at");
                if (createdAt != null) {
                    user.setCreatedAt(LocalDateTime.parse(createdAt.replace(" ", "T")));
                }
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateProfile(User user) {
        StringBuilder sqlBuilder = new StringBuilder("UPDATE users SET name = ?, email = ?");
        boolean hasPassword = user.getPasswordHash() != null
                && !user.getPasswordHash().trim().isEmpty();
        if (hasPassword) {
            sqlBuilder.append(", password_hash = ?");
        }
        sqlBuilder.append(" WHERE id = ?");

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlBuilder.toString())) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            int index = 3;
            if (hasPassword) {
                ps.setString(index++, BCrypt.hashpw(user.getPasswordHash(), BCrypt.gensalt()));
            }
            ps.setInt(index, user.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateUserStatus(int userId, boolean isActive) {
        String sql = "UPDATE users SET is_active = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, isActive ? 1 : 0);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}