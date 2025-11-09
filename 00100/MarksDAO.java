package com.studenthub.dao;

import com.studenthub.model.Marks;
import com.studenthub.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MarksDAO {
    
    public boolean saveMarks(Marks marks) {
        String sql = "INSERT INTO marks (student_id, subject, marks, entered_by) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, marks.getStudentId());
            stmt.setString(2, marks.getSubject());
            stmt.setDouble(3, marks.getMarks());
            stmt.setString(4, marks.getEnteredBy());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    public List<Marks> getMarksByStudent(String studentId) {
        List<Marks> marksList = new ArrayList<>();
        String sql = "SELECT * FROM marks WHERE student_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                marksList.add(extractMarksFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return marksList;
    }
    
    public double getStudentGPA(String studentId) {
        String sql = "SELECT AVG(marks) as avg_marks FROM marks WHERE student_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                double avgMarks = rs.getDouble("avg_marks");
                // Convert average marks to GPA (simplified conversion)
                if (avgMarks >= 90) return 4.0;
                if (avgMarks >= 80) return 3.5;
                if (avgMarks >= 70) return 3.0;
                if (avgMarks >= 60) return 2.5;
                if (avgMarks >= 50) return 2.0;
                if (avgMarks >= 40) return 1.5;
                return 0.0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0.0;
    }
    
    public int getSubjectsCount(String studentId) {
        String sql = "SELECT COUNT(DISTINCT subject) as subject_count FROM marks WHERE student_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("subject_count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }
    
    private Marks extractMarksFromResultSet(ResultSet rs) throws SQLException {
        Marks marks = new Marks();
        marks.setId(rs.getInt("id"));
        marks.setStudentId(rs.getString("student_id"));
        marks.setSubject(rs.getString("subject"));
        marks.setMarks(rs.getDouble("marks"));
        marks.setEnteredBy(rs.getString("entered_by"));
        marks.setCreatedAt(rs.getDate("created_at"));
        return marks;
    }
}