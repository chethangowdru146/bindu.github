package com.studenthub.controller;

import com.studenthub.dao.AttendanceDAO;
import com.studenthub.dao.StudentDAO;
import com.studenthub.model.Attendance;
import com.studenthub.model.Student;
import com.studenthub.util.JsonResponse;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.util.List;

@WebServlet("/api/attendance/*")
public class AttendanceServlet extends HttpServlet {
    private StudentDAO studentDAO;
    private AttendanceDAO attendanceDAO;
    
    @Override
    public void init() throws ServletException {
        studentDAO = new StudentDAO();
        attendanceDAO = new AttendanceDAO();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        JsonResponse jsonResponse = new JsonResponse();
        
        String pathInfo = request.getPathInfo();
        
        try {
            if ("/students".equals(pathInfo)) {
                handleGetStudents(request, response, jsonResponse);
            } else {
                jsonResponse.setSuccess(false);
                jsonResponse.setMessage("Invalid endpoint");
            }
        } catch (Exception e) {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("Server error: " + e.getMessage());
        }
        
        out.print(jsonResponse.toJson());
        out.flush();
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        JsonResponse jsonResponse = new JsonResponse();
        
        String pathInfo = request.getPathInfo();
        
        try {
            if ("/mark".equals(pathInfo)) {
                handleMarkAttendance(request, response, jsonResponse);
            } else {
                jsonResponse.setSuccess(false);
                jsonResponse.setMessage("Invalid endpoint");
            }
        } catch (Exception e) {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("Server error: " + e.getMessage());
        }
        
        out.print(jsonResponse.toJson());
        out.flush();
    }
    
    private void handleGetStudents(HttpServletRequest request, HttpServletResponse response, JsonResponse jsonResponse) {
        String dateStr = request.getParameter("date");
        String department = request.getParameter("department");
        String year = request.getParameter("year");
        
        if (dateStr == null) {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("Date is required");
            return;
        }
        
        try {
            Date date = Date.valueOf(dateStr);
            List<Student> students = studentDAO.getStudentsByDepartmentAndYear(department, year);
            
            jsonResponse.setSuccess(true);
            jsonResponse.setData("students", students);
        } catch (IllegalArgumentException e) {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("Invalid date format. Use YYYY-MM-DD");
        }
    }
    
    private void handleMarkAttendance(HttpServletRequest request, HttpServletResponse response, JsonResponse jsonResponse) {
        String studentId = request.getParameter("studentId");
        String dateStr = request.getParameter("date");
        String status = request.getParameter("status");
        String markedBy = request.getParameter("markedBy");
        
        if (studentId == null || dateStr == null || status == null || markedBy == null) {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("All fields are required");
            return;
        }
        
        try {
            Date date = Date.valueOf(dateStr);
            Attendance attendance = new Attendance(studentId, date, status, markedBy);
            
            if (attendanceDAO.markAttendance(attendance)) {
                jsonResponse.setSuccess(true);
                jsonResponse.setMessage("Attendance marked successfully");
            } else {
                jsonResponse.setSuccess(false);
                jsonResponse.setMessage("Failed to mark attendance");
            }
        } catch (IllegalArgumentException e) {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("Invalid date format");
        }
    }
}