package com.example.todoapp.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
    private static final String DB_URL = "jdbc:sqlite:" + System.getProperty("user.home") + "/.taskmaster/tasks.db";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void init() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS tasks (" +
                    "id TEXT PRIMARY KEY," +
                    "title TEXT NOT NULL," +
                    "description TEXT," +
                    "due_date TEXT," + // ISO-8601 date
                    "priority TEXT," +
                    "status TEXT," +
                    "completed_at TEXT" +
                    ");";
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize SQLite database", e);
        }
    }
}
