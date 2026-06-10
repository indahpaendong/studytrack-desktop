package com.studytrack.dao;

import com.studytrack.model.User;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.*;

public class UserDAO {

    // UC-01: Registrasi Akun
    public boolean register(User user) {
        String sql = "INSERT INTO users (`name`, `email`, `password_hash`, `role`) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            // Hash password agar aman
            String hashedPassword = BCrypt.hashpw(user.getPasswordHash(), BCrypt.gensalt());
            ps.setString(3, hashedPassword);
            ps.setString(4, "user");

                // Debug logging to help diagnose SQL issues
                System.out.println("[DEBUG] Register - SQL: " + sql);
                System.out.println("[DEBUG] Register - params: name=" + user.getName() + ", email=" + user.getEmail());

                // Build expanded SQL string (escaped) for diagnostic purposes
                String debugExpanded = String.format("INSERT INTO users (`name`, `email`, `password_hash`, `role`) VALUES ('%s', '%s', '%s', '%s')",
                    escapeSql(user.getName()), escapeSql(user.getEmail()), escapeSql(hashedPassword), "user");
                System.out.println("[DEBUG] Register - expanded SQL: " + debugExpanded);

                int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("[ERROR] Registration failed. SQL: " + sql);
            e.printStackTrace();
            return false;
        }
    }

    // Very small helper to escape single quotes for diagnostic SQL building only
    private String escapeSql(String s) {
        if (s == null) return "";
        return s.replace("'", "''");
    }

    // UC-02: Login
    // UC-02: Login
    public User login(String email, String password) {
        String sql = "SELECT * FROM users WHERE email = ? AND is_active = 1";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");

                // ✅ PERBAIKAN: Konversi prefix hash agar kompatibel dengan jBCrypt Java
                if (storedHash != null && storedHash.startsWith("$2y$")) {
                    storedHash = "$2a$" + storedHash.substring(4);
                } else if (storedHash != null && storedHash.startsWith("$2b$")) {
                    storedHash = "$2a$" + storedHash.substring(4);
                }
                // ✅ AKHIR PERBAIKAN

                // Cek kecocokan password
                if (BCrypt.checkpw(password, storedHash)) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("role"),
                            true // isActive
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Login gagal
    }

    public java.util.List<User> getAllUsers() {
        java.util.List<User> users = new java.util.ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User user = new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getBoolean("is_active")
                );
                user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getBoolean("is_active")
                );
                user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateProfile(User user) {
        StringBuilder sqlBuilder = new StringBuilder("UPDATE users SET name = ?, email = ?");
        boolean hasPassword = user.getPasswordHash() != null && !user.getPasswordHash().trim().isEmpty();
        if (hasPassword) {
            sqlBuilder.append(", password_hash = ?");
        }
        sqlBuilder.append(" WHERE id = ?");

        try (Connection conn = DatabaseUtil.getConnection();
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
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, isActive);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
