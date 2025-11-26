package com.example.studentprogressanalyzer.models;

public class RiskAlert {
    public enum AlertType {
        LOW_ATTENDANCE, DECLINING_PERFORMANCE, POOR_GRADE
    }

    public enum Severity {
        LOW, MEDIUM, HIGH
    }

    private int id;
    private int studentId;
    private AlertType alertType;
    private Severity severity;
    private String message;
    private String date;
    private boolean isResolved;

    public RiskAlert() {}

    public RiskAlert(int studentId, AlertType alertType, Severity severity, String message, String date) {
        this.studentId = studentId;
        this.alertType = alertType;
        this.severity = severity;
        this.message = message;
        this.date = date;
        this.isResolved = false;
    }

    // Getters
    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public AlertType getAlertType() { return alertType; }
    public Severity getSeverity() { return severity; }
    public String getMessage() { return message; }
    public String getDate() { return date; }
    public boolean isResolved() { return isResolved; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public void setAlertType(AlertType alertType) { this.alertType = alertType; }
    public void setSeverity(Severity severity) { this.severity = severity; }
    public void setMessage(String message) { this.message = message; }
    public void setDate(String date) { this.date = date; }
    public void setResolved(boolean resolved) { isResolved = resolved; }
}