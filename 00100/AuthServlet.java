package com.studenthub.controller;

import com.studenthub.dao.UserDAO;
import com.studenthub.model.User;
import com.studenthub.util.JsonResponse;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {
    private UserDAO userDAO;
    
    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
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
            if ("/login".equals(pathInfo)) {
                handleLogin(request, response, jsonResponse);
            } else if ("/register".equals(pathInfo)) {
                handleRegister(request, response, jsonResponse);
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
    
    private void handleLogin(HttpServletRequest request, HttpServletResponse response, JsonResponse jsonResponse) {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        if (username == null || password == null) {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("Username and password are required");
            return;
        }
        
        User user = userDAO.authenticate(username, password);
        
        if (user != null) {
            jsonResponse.setSuccess(true);
            jsonResponse.setMessage("Login successful");
            jsonResponse.setData("user", user);
        } else {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("Invalid username or password");
        }
    }
    
    private void handleRegister(HttpServletRequest request, HttpServletResponse response, JsonResponse jsonResponse) {
        String accountType = request.getParameter("accountType");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String department = request.getParameter("department");
        String year = request.getParameter("year");
        
        // Validation
        if (accountType == null || fullName == null || email == null || username == null || password == null) {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("All fields are required");
            return;
        }
        
        if (userDAO.usernameExists(username)) {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("Username already exists");
            return;
        }
        
        if (userDAO.emailExists(email)) {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("Email already exists");
            return;
        }
        
        User user = new User(accountType, fullName, email, username, password);
        user.setDepartment(department);
        user.setYear(year);
        
        if (userDAO.register(user)) {
            jsonResponse.setSuccess(true);
            jsonResponse.setMessage("Registration successful");
        } else {
            jsonResponse.setSuccess(false);
            jsonResponse.setMessage("Registration failed");
        }
    }
}