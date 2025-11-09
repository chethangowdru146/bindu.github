package com.studenthub.dao;

import com.studenthub.model.Attendance;
import com.studenthub.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {
    
    public boolean markAttendance(Attendance attendance) {
        String sql = "INSERT INTO attendance (student_id, date, status, marked_by) VALUES (?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE status = ?, marked_by = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, attendance.getStudentId());
            stmt.setDate(2, attendance.getDate());
            stmt.setString(3, attendance.getStatus());
            stmt.setString(4, attendance.getMarkedBy());
            stmt.setString(5, attendance.getStatus());
            stmt.setString(6, attendance.getMarkedBy());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    public List<Attendance> getAttendanceByDate(java.sql.Date date) {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT a.*, s.full_name FROM attendance a " +
                    "JOIN students s ON a.student_id = s.student_id " +
                    "WHERE a.date = ? ORDER BY s.full_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, date);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Attendance attendance = extractAttendanceFromResultSet(rs);
                attendanceList.add(attendance);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return attendanceList;
    }
    
    public double getStudentAttendancePercentage(String studentId) {
        String sql = "SELECT " +
                    "COUNT(*) as total_days, " +
                    "SUM(CASE WHEN status = 'present' THEN 1 ELSE 0 END) as present_days " +
                    "FROM attendance WHERE student_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int totalDays = rs.getInt("total_days");
                int presentDays = rs.getInt("present_days");
                
                if (totalDays > 0) {
                    return (presentDays * 100.0) / totalDays;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0.0;
    }
    
    public double getOverallAttendancePercentage() {
        String sql = "SELECT " +
                    "COUNT(*) as total_records, " +
                    "SUM(CASE WHEN status = 'present' THEN 1 ELSE 0 END) as present_records " +
                    "FROM attendance";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                int totalRecords = rs.getInt("total_records");
                int presentRecords = rs.getInt("present_records");
                
                if (totalRecords > 0) {
                    return (presentRecords * 100.0) / totalRecords;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0.0;
    }
    
    public int getLowAttendanceCount(double threshold) {
        String sql = "SELECT COUNT(DISTINCT student_id) as low_attendance_count FROM (" +
                    "SELECT student_id, " +
                    "SUM(CASE WHEN status = 'present' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) as attendance_percentage " +
                    "FROM attendance GROUP BY student_id HAVING attendance_percentage < ?" +
                    ") as attendance_stats";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDouble(1, threshold);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("low_attendance_count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }
    
    private Attendance extractAttendanceFromResultSet(ResultSet rs) throws SQLException {
        Attendance attendance = new Attendance();
        attendance.setId(rs.getInt("id"));
        attendance.setStudentId(rs.getString("student_id"));
        attendance.setDate(rs.getDate("date"));
        attendance.setStatus(rs.getString("status"));
        attendance.setMarkedBy(rs.getString("marked_by"));
        attendance.setCreatedAt(rs.getString("created_at"));
        return attendance;
    }
}