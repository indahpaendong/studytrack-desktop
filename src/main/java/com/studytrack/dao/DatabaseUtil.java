package com.studytrack.dao;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseUtil {
    private static String url;
    private static String user;
    private static String password;

    static {
        try {
            // Load properties dari file db.properties
            InputStream input = DatabaseUtil.class.getClassLoader()
                    .getResourceAsStream("db.properties");
            Properties prop = new Properties();
            prop.load(input);

            url = prop.getProperty("db.url");
            user = prop.getProperty("db.user");
            password = prop.getProperty("db.password");

            // Load MySQL Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            initializeDatabaseSchema();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static void initializeDatabaseSchema() {
        try (Connection conn = getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();

            migrateTargetsTable(conn, metaData);
            createDailyActivitiesTable(conn, metaData);
            createCategoriesTable(conn, metaData);
            createActivityLogsTable(conn, metaData);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static boolean tableExists(DatabaseMetaData metaData, String tableName) throws SQLException {
        try (ResultSet rs = metaData.getTables(null, null, tableName, new String[]{"TABLE"})) {
            return rs.next();
        }
    }

    private static boolean columnExists(DatabaseMetaData metaData, String tableName, String columnName) throws SQLException {
        try (ResultSet rs = metaData.getColumns(null, null, tableName, columnName)) {
            return rs.next();
        }
    }

    private static void migrateTargetsTable(Connection conn, DatabaseMetaData metaData) throws SQLException {
        if (!tableExists(metaData, "targets")) {
            return;
        }

        boolean hasSubject = columnExists(metaData, "targets", "subject");
        boolean hasDailyDuration = columnExists(metaData, "targets", "daily_duration");
        boolean hasTargetName = columnExists(metaData, "targets", "target_name");
        boolean hasTargetHours = columnExists(metaData, "targets", "target_hours");

        try (Statement stmt = conn.createStatement()) {
            if (!hasSubject && hasTargetName) {
                stmt.executeUpdate("ALTER TABLE targets CHANGE target_name subject VARCHAR(100) NOT NULL");
                hasSubject = true;
            }

            if (!hasDailyDuration && hasTargetHours) {
                stmt.executeUpdate("ALTER TABLE targets ADD COLUMN daily_duration INT DEFAULT 0");
                stmt.executeUpdate("UPDATE targets SET daily_duration = ROUND(target_hours * 60)");
                stmt.executeUpdate("ALTER TABLE targets DROP COLUMN target_hours");
                hasDailyDuration = true;
            }

            if (!hasDailyDuration && !hasTargetHours) {
                stmt.executeUpdate("ALTER TABLE targets ADD COLUMN daily_duration INT DEFAULT 0");
                hasDailyDuration = true;
            }

            if (!columnExists(metaData, "targets", "description")) {
                stmt.executeUpdate("ALTER TABLE targets ADD COLUMN description TEXT");
            }

            if (!columnExists(metaData, "targets", "status")) {
                stmt.executeUpdate("ALTER TABLE targets ADD COLUMN status VARCHAR(20) DEFAULT 'active'");
            }

            if (!columnExists(metaData, "targets", "created_at")) {
                stmt.executeUpdate("ALTER TABLE targets ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
            }
        }
    }

    private static void createDailyActivitiesTable(Connection conn, DatabaseMetaData metaData) throws SQLException {
        if (tableExists(metaData, "daily_activities")) {
            return;
        }

        String sql = "CREATE TABLE daily_activities ("
                + "id INT NOT NULL AUTO_INCREMENT, "
                + "user_id INT NOT NULL, "
                + "target_id INT NOT NULL, "
                + "activity_date DATE NOT NULL, "
                + "actual_duration INT DEFAULT 0, "
                + "notes TEXT, "
                + "is_completed TINYINT(1) DEFAULT 0, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, "
                + "PRIMARY KEY (id), "
                + "UNIQUE KEY user_target_date (user_id, target_id, activity_date), "
                + "KEY target_id (target_id), "
                + "CONSTRAINT daily_activities_ibfk_1 FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE, "
                + "CONSTRAINT daily_activities_ibfk_2 FOREIGN KEY (target_id) REFERENCES targets(id) ON DELETE CASCADE"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    private static void createCategoriesTable(Connection conn, DatabaseMetaData metaData) throws SQLException {
        if (tableExists(metaData, "categories")) {
            return;
        }

        String sql = "CREATE TABLE categories ("
                + "id INT NOT NULL AUTO_INCREMENT, "
                + "name VARCHAR(100) NOT NULL, "
                + "description TEXT, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "PRIMARY KEY (id), "
                + "UNIQUE KEY name (name)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    private static void createActivityLogsTable(Connection conn, DatabaseMetaData metaData) throws SQLException {
        if (tableExists(metaData, "activity_logs")) {
            return;
        }

        String sql = "CREATE TABLE activity_logs ("
                + "id INT NOT NULL AUTO_INCREMENT, "
                + "user_id INT NOT NULL, "
                + "event_type VARCHAR(100) NOT NULL, "
                + "event_description TEXT, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "PRIMARY KEY (id), "
                + "KEY user_id (user_id), "
                + "CONSTRAINT activity_logs_ibfk_1 FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }
}
