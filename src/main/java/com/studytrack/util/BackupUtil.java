package com.studytrack.util;

import com.studytrack.dao.DatabaseUtil;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

public class BackupUtil {

    public static boolean exportBackup(Path filePath) {
        try (Connection conn = DatabaseUtil.getConnection();
             BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            writer.write("-- StudyTrack backup\n");
            writer.write("SET FOREIGN_KEY_CHECKS=0;\n\n");
            exportTable(conn, writer, "users");
            exportTable(conn, writer, "targets");
            exportTable(conn, writer, "daily_activities");
            exportTable(conn, writer, "categories");
            writer.write("SET FOREIGN_KEY_CHECKS=1;\n");
            return true;
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static void exportTable(Connection conn, BufferedWriter writer, String tableName) throws SQLException, IOException {
        writer.write("TRUNCATE TABLE `" + tableName + "`;\n");
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM `" + tableName + "`")) {
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            while (rs.next()) {
                StringBuilder row = new StringBuilder();
                row.append("INSERT INTO `").append(tableName).append("` (");
                for (int i = 1; i <= columnCount; i++) {
                    row.append("`" + metaData.getColumnName(i) + "`");
                    if (i < columnCount) row.append(", ");
                }
                row.append(") VALUES (");
                for (int i = 1; i <= columnCount; i++) {
                    Object value = rs.getObject(i);
                    if (value == null) {
                        row.append("NULL");
                    } else {
                        String escaped = value.toString().replace("'", "''");
                        row.append("'").append(escaped).append("'");
                    }
                    if (i < columnCount) row.append(", ");
                }
                row.append(");\n");
                writer.write(row.toString());
            }
            writer.write("\n");
        }
    }

    public static boolean restoreBackup(Path filePath) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = Files.readString(filePath, StandardCharsets.UTF_8);
            String[] statements = sql.split(";\\s*\n");
            try (Statement stmt = conn.createStatement()) {
                for (String statement : statements) {
                    statement = statement.trim();
                    if (statement.isEmpty() || statement.startsWith("--")) {
                        continue;
                    }
                    stmt.execute(statement);
                }
            }
            return true;
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
