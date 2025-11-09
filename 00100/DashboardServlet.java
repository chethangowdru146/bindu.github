package com.studenthub.controller;

import com.studenthub.dao.AttendanceDAO;
import com.studenthub.dao.StudentDAO;
import com.studenthub.util.JsonResponse;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/dashboard/*")
public class DashboardServlet extends HttpServlet {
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
            if ("/stats".equals(pathInfo)) {
                handleGetStats(request, response, jsonResponse);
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
    
    private void handleGetStats(HttpServletRequest request, HttpServletResponse response, JsonResponse jsonResponse) {
        Map<String, Object> stats = new HashMap<>();
        
        // Get statistics
        int totalStudents = studentDAO.getTotalStudents();
        double avgAttendance = attendanceDAO.getOverallAttendancePercentage();
        double avgGPA = studentDAO.getAverageGPA();
        int lowAttendanceCount = attendanceDAO.getLowAttendanceCount(75.0); // 75% threshold
        
        stats.put("totalStudents", totalStudents);
        stats.put("avgAttendance", Math.round(avgAttendance * 100.0) / 100.0);
        stats.put("avgGPA", Math.round(avgGPA * 100.0) / 100.0);
        stats.put("lowAttendanceCount", lowAttendanceCount);
        
        // Sample chart data (in real application, this would come from database)
        Map<String, Object> charts = new HashMap<>();
        
        Map<String, Object> attendanceChart = new HashMap<>();
        attendanceChart.put("present", 70);
        attendanceChart.put("absent", 30);
        charts.put("attendance", attendanceChart);
        
        Map<String, Object> departmentChart = new HashMap<>();
        departmentChart.put("labels", new String[]{"CSE", "ECE", "ME", "CE"});
        departmentChart.put("data", new int[]{50, 45, 40, 35});
        charts.put("departments", departmentChart);
        
        jsonResponse.setSuccess(true);
        jsonResponse.setData("stats", stats);
        jsonResponse.setData("charts", charts);
    }
}