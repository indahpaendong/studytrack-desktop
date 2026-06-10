package com.studytrack.util;

import java.io.File;
import java.sql.*;

public class DatabaseManager {

    // Database akan dibuat di folder yang sama dengan aplikasi
    private static final String DB_PATH = System.getProperty("user.home")
            + File.separator + "StudyTrack" + File.separator + "studytrack.db";
    private static final String DB_URL  = "jdbc:sqlite:" + DB_PATH;
    private static Connection conn;

    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            conn = DriverManager.getConnection(DB_URL);
            // Aktifkan foreign keys
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
        }
        return conn;
    }

    public static void initDatabase() {
        // Buat folder jika belum ada
        new File(System.getProperty("user.home") + File.separator + "StudyTrack").mkdirs();
        try {
            createTables();
            insertDefaultAdmin();
            System.out.println("✅ Database SQLite siap: " + DB_PATH);
        } catch (SQLException e) {
            System.err.println("❌ Gagal init database: " + e.getMessage());
        }
    }

    private static void createTables() throws SQLException {
        String users = """
            CREATE TABLE IF NOT EXISTS users (
                id            INTEGER PRIMARY KEY AUTOINCREMENT,
                name          TEXT    NOT NULL,
                email         TEXT    UNIQUE NOT NULL,
                password_hash TEXT    NOT NULL,
                role          TEXT    DEFAULT 'user',
                photo_path    TEXT,
                created_at    TEXT    DEFAULT (datetime('now')),
                is_active     INTEGER DEFAULT 1
            )
        """;

        String targets = """
            CREATE TABLE IF NOT EXISTS targets (
                id       INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id  INTEGER,
                subject  TEXT    NOT NULL,
                duration INTEGER NOT NULL,
                deadline TEXT
            )
        """;

        String sessions = """
            CREATE TABLE IF NOT EXISTS sessions (
                id              INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id         INTEGER,
                subject         TEXT    NOT NULL,
                target_duration INTEGER NOT NULL,
                actual_duration INTEGER DEFAULT 0,
                date            TEXT    NOT NULL,
                notes           TEXT,
                completed       INTEGER DEFAULT 0
            )
        """;

        String categories = """
            CREATE TABLE IF NOT EXISTS categories (
                id      INTEGER PRIMARY KEY AUTOINCREMENT,
                name    TEXT NOT NULL,
                user_id INTEGER
            )
        """;

        String activityLogs = """
            CREATE TABLE IF NOT EXISTS activity_logs (
                id         INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id    INTEGER,
                action     TEXT,
                created_at TEXT DEFAULT (datetime('now'))
            )
        """;

        String dailyActivities = """
            CREATE TABLE IF NOT EXISTS daily_activities (
                id       INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id  INTEGER,
                date     TEXT,
                notes    TEXT,
                duration INTEGER DEFAULT 0
            )
        """;

        try (Statement stmt = getConnection().createStatement()) {
            stmt.execute(users);
            stmt.execute(targets);
            stmt.execute(sessions);
            stmt.execute(categories);
            stmt.execute(activityLogs);
            stmt.execute(dailyActivities);
        }
    }

    // Buat akun admin default jika belum ada
    private static void insertDefaultAdmin() throws SQLException {
        String check = "SELECT COUNT(*) FROM users WHERE role = 'admin'";
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs   = stmt.executeQuery(check)) {
            if (rs.next() && rs.getInt(1) == 0) {
                // Hash BCrypt untuk password "admin123"
                String hash = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWq";
                String sql  = "INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
                    ps.setString(1, "Admin StudyTrack");
                    ps.setString(2, "admin@studytrack.com");
                    ps.setString(3, hash);
                    ps.setString(4, "admin");
                    ps.executeUpdate();
                    System.out.println("✅ Admin default dibuat.");
                }
            }
        }
    }

    public static void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean testConnection() {
        try {
            getConnection();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
}