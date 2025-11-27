package com.example.studentprogressanalyzer.models;

import java.io.Serializable;

public class Alert implements Serializable {
    
    public enum AlertType {
        LOW_ATTENDANCE,
        PERFORMANCE_DROP,
        FAILING_SUBJECT,
        MISSING_TEST,
        AT_RISK
    }
    
    public enum Severity {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }
    
    private int id;
    private int studentId;
    private String studentName;
    private AlertType type;
    private Severity severity;
    private String message;
    private String details;
    private String date;
    private boolean resolved;
    
    public Alert() {}
    
    public Alert(int studentId, String studentName, AlertType type, Severity severity, String message) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.type = type;
        this.severity = severity;
        this.message = message;
        this.resolved = false;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    
    public AlertType getType() { return type; }
    public void setType(AlertType type) { this.type = type; }
    
    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    
    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }
    
    public String getTypeLabel() {
        switch (type) {
            case LOW_ATTENDANCE: return "Low Attendance";
            case PERFORMANCE_DROP: return "Performance Drop";
            case FAILING_SUBJECT: return "Failing Subject";
            case MISSING_TEST: return "Missing Test";
            case AT_RISK: return "At Risk";
            default: return "Alert";
        }
    }
    
    public int getSeverityColor() {
        switch (severity) {
            case LOW: return 0xFF4CAF50;
            case MEDIUM: return 0xFFFF9800;
            case HIGH: return 0xFFFF5722;
            case CRITICAL: return 0xFFF44336;
            default: return 0xFF9E9E9E;
        }
    }
}
