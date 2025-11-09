package com.studenthub.model;

import java.sql.Date;

public class Marks {
    private int id;
    private String studentId;
    private String subject;
    private double marks;
    private String enteredBy;
    private Date createdAt;
    
    // Constructors
    public Marks() {}
    
    public Marks(String studentId, String subject, double marks, String enteredBy) {
        this.studentId = studentId;
        this.subject = subject;
        this.marks = marks;
        this.enteredBy = enteredBy;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    
    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }
    
    public String getEnteredBy() { return enteredBy; }
    public void setEnteredBy(String enteredBy) { this.enteredBy = enteredBy; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}