package com.studenthub.util;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/student_hub";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "password";
    
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
    
    // Initialize database tables
    public static void initializeDatabase() {
        String[] createTables = {
            // Users table
            "CREATE TABLE IF NOT EXISTS users (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "account_type VARCHAR(20) NOT NULL, " +
            "full_name VARCHAR(100) NOT NULL, " +
            "email VARCHAR(100) UNIQUE NOT NULL, " +
            "username VARCHAR(50) UNIQUE NOT NULL, " +
            "password VARCHAR(255) NOT NULL, " +
            "department VARCHAR(50), " +
            "year VARCHAR(10), " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",

            // Students table
            "CREATE TABLE IF NOT EXISTS students (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "student_id VARCHAR(20) UNIQUE NOT NULL, " +
            "full_name VARCHAR(100) NOT NULL, " +
            "email VARCHAR(100) UNIQUE NOT NULL, " +
            "department VARCHAR(50) NOT NULL, " +
            "year VARCHAR(10) NOT NULL, " +
            "gpa DECIMAL(3,2) DEFAULT 0.0, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",

            // Attendance table
            "CREATE TABLE IF NOT EXISTS attendance (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "student_id VARCHAR(20) NOT NULL, " +
            "date DATE NOT NULL, " +
            "status VARCHAR(10) NOT NULL, " +
            "marked_by VARCHAR(50) NOT NULL, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "UNIQUE KEY unique_attendance (student_id, date))",

            // Marks table
            "CREATE TABLE IF NOT EXISTS marks (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "student_id VARCHAR(20) NOT NULL, " +
            "subject VARCHAR(100) NOT NULL, " +
            "marks DECIMAL(5,2) NOT NULL, " +
            "entered_by VARCHAR(50) NOT NULL, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
        };

        try (Connection conn = getConnection()) {
            for (String sql : createTables) {
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.execute();
                }
            }
            
            // Insert sample data
            insertSampleData(conn);
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private static void insertSampleData(Connection conn) throws SQLException {
        // Check if sample data already exists
        String checkSql = "SELECT COUNT(*) FROM users";
        try (PreparedStatement stmt = conn.prepareStatement(checkSql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                // Insert sample admin user
                String insertAdmin = "INSERT INTO users (account_type, full_name, email, username, password) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement adminStmt = conn.prepareStatement(insertAdmin)) {
                    adminStmt.setString(1, "admin");
                    adminStmt.setString(2, "System Administrator");
                    adminStmt.setString(3, "admin@sspt.edu.in");
                    adminStmt.setString(4, "admin");
                    adminStmt.setString(5, "admin123"); // In production, use hashed passwords
                    adminStmt.execute();
                }
                
                // Insert sample students
                String[] studentData = {
                    "INSERT INTO students (student_id, full_name, email, department, year, gpa) VALUES ('485CS23001', 'Rahul Kumar', 'rahul@sspt.edu.in', 'CSE', '2', 3.8)",
                    "INSERT INTO students (student_id, full_name, email, department, year, gpa) VALUES ('485CS23002', 'Priya Sharma', 'priya@sspt.edu.in', 'CSE', '2', 3.6)",
                    "INSERT INTO students (student_id, full_name, email, department, year, gpa) VALUES ('485EC23001', 'Amit Singh', 'amit@sspt.edu.in', 'ECE', '2', 3.4)",
                    "INSERT INTO students (student_id, full_name, email, department, year, gpa) VALUES ('485ME23001', 'Sneha Patel', 'sneha@sspt.edu.in', 'ME', '1', 3.2)"
                };
                
                for (String sql : studentData) {
                    try (PreparedStatement studentStmt = conn.prepareStatement(sql)) {
                        studentStmt.execute();
                    }
                }
                
                // Insert sample student users
                String insertUser = "INSERT INTO users (account_type, full_name, email, username, password, department, year) VALUES (?, ?, ?, ?, ?, ?, ?)";
                String[][] users = {
                    {"student", "Rahul Kumar", "rahul@sspt.edu.in", "rahul", "student123", "CSE", "2"},
                    {"student", "Priya Sharma", "priya@sspt.edu.in", "priya", "student123", "CSE", "2"},
                    {"student", "Amit Singh", "amit@sspt.edu.in", "amit", "student123", "ECE", "2"},
                    {"student", "Sneha Patel", "sneha@sspt.edu.in", "sneha", "student123", "ME", "1"}
                };
                
                for (String[] user : users) {
                    try (PreparedStatement userStmt = conn.prepareStatement(insertUser)) {
                        for (int i = 0; i < user.length; i++) {
                            userStmt.setString(i + 1, user[i]);
                        }
                        userStmt.execute();
                    }
                }
            }
        }
    }
}