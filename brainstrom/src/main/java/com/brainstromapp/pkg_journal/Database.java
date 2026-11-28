package com.brainstromapp.pkg_journal;

import java.sql.*;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;

public class Database {
    // Server URL without database name to allow creating DB
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "ProjectJournal_db";
    private static final String FULL_URL = SERVER_URL + DB_NAME;
    
    private static final String USER = "root";
    private static final String PASS = "DBMS1234";

    // Automatically initializes Database and Table on app start
    public static void initializeDatabase() {
        try {
            // 1. Create Database if missing
            try (Connection conn = DriverManager.getConnection(SERVER_URL, USER, PASS);
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            }

            // 2. Create Table if missing
            try (Connection conn = DriverManager.getConnection(FULL_URL, USER, PASS);
                 Statement stmt = conn.createStatement()) {
                String createTableSQL = "CREATE TABLE IF NOT EXISTS journal_entries ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "title VARCHAR(255) NOT NULL, "
                        + "content TEXT NOT NULL, "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                        + ");";
                stmt.executeUpdate(createTableSQL);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Insert new entry into MySQL
    public static boolean saveEntry(String title, String content) {
        String sql = "INSERT INTO journal_entries (title, content) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(FULL_URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, title);
            stmt.setString(2, content);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Fetch all records and convert directly into a Swing Table Model
    public static DefaultTableModel loadEntriesToTableModel() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Title", "Content", "Date"}, 0);
        String sql = "SELECT * FROM journal_entries ORDER BY id DESC";

        try (Connection conn = DriverManager.getConnection(FULL_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("title"));
                row.add(rs.getString("content"));
                row.add(rs.getTimestamp("created_at"));
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return model;
    }
}