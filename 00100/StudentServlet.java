package com.studenthub.controller;

import com.studenthub.dao.AttendanceDAO;
import com.studenthub.dao.MarksDAO;
import com.studenthub.dao.StudentDAO;
import com.studenthub.model.Student;
import com.studenthub.util.JsonResponse;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/student/*")
public class StudentServlet extends HttpServlet {
    private StudentDAO studentDAO;
    private AttendanceDAO attendanceDAO;
    private MarksDAO marksDAO;
    
    @Override
    public void init() throws ServletException {
        studentDAO = new StudentDAO();
        attendanceDAO = new AttendanceDAO();
        marksDAO = new MarksDAO();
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
            if ("/dashboard".equals(pathInfo)) {
                handleGetDashboard(request, response, jsonResponse);
            } else if ("/list".equals(pathInfo)) {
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
    
    private void handleGetDashboard(HttpServletRequest request, HttpServletResponse response, JsonResponse jsonResponse) {
        String studentId = request.getParameter("studentId");
        
        if (studentId == null) {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("Student ID is required");
            return;
        }
        
        double attendancePercentage = attendanceDAO.getStudentAttendancePercentage(studentId);
        double gpa = marksDAO.getStudentGPA(studentId);
        int subjectsCount = marksDAO.getSubjectsCount(studentId);
        
        Map<String, Object> dashboardData = new HashMap<>();
        dashboardData.put("attendancePercentage", Math.round(attendancePercentage * 100.0) / 100.0);
        dashboardData.put("gpa", Math.round(gpa * 100.0) / 100.0);
        dashboardData.put("subjectsCount", subjectsCount);
        
        // Sample chart data
        Map<String, Object> charts = new HashMap<>();
        
        Map<String, Object> performanceChart = new HashMap<>();
        performanceChart.put("labels", new String[]{"Sem 1", "Sem 2", "Sem 3"});
        performanceChart.put("data", new double[]{3.2, 3.5, 3.8});
        charts.put("performance", performanceChart);
        
        Map<String, Object> attendanceChart = new HashMap<>();
        attendanceChart.put("labels", new String[]{"Jan", "Feb", "Mar", "Apr"});
        attendanceChart.put("data", new double[]{85, 90, 88, 92});
        charts.put("attendance", attendanceChart);
        
        jsonResponse.setSuccess(true);
        jsonResponse.setData("dashboard", dashboardData);
        jsonResponse.setData("charts", charts);
    }
    
    private void handleGetStudents(HttpServletRequest request, HttpServletResponse response, JsonResponse jsonResponse) {
        String department = request.getParameter("department");
        String year = request.getParameter("year");
        
        List<Student> students = studentDAO.getStudentsByDepartmentAndYear(department, year);
        
        jsonResponse.setSuccess(true);
        jsonResponse.setData("students", students);
    }
}