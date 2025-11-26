package com.example.studentprogressanalyzer.models;

public class AttendanceRecord {
    public enum Status {
        PRESENT, ABSENT, LATE
    }

    private int id;
    private int studentId;
    private String date;
    private Status status;
    private String remarks;
    private String reason;
    private long timestamp;
    private int markedBy;
    private String previousStatus;
    private boolean isEdited;

    public AttendanceRecord() {}

    public AttendanceRecord(int studentId, String date, Status status, String remarks) {
        this.studentId = studentId;
        this.date = date;
        this.status = status;
        this.remarks = remarks;
        this.timestamp = System.currentTimeMillis();
        this.isEdited = false;
    }
    
    public AttendanceRecord(int studentId, String date, Status status, String remarks, String reason, int markedBy) {
        this.studentId = studentId;
        this.date = date;
        this.status = status;
        this.remarks = remarks;
        this.reason = reason;
        this.markedBy = markedBy;
        this.timestamp = System.currentTimeMillis();
        this.isEdited = false;
    }

    // Getters
    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public String getDate() { return date; }
    public Status getStatus() { return status; }
    public String getRemarks() { return remarks; }
    public String getReason() { return reason; }
    public long getTimestamp() { return timestamp; }
    public int getMarkedBy() { return markedBy; }
    public String getPreviousStatus() { return previousStatus; }
    public boolean isEdited() { return isEdited; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public void setDate(String date) { this.date = date; }
    public void setStatus(Status status) { this.status = status; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public void setReason(String reason) { this.reason = reason; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public void setMarkedBy(int markedBy) { this.markedBy = markedBy; }
    public void setPreviousStatus(String previousStatus) { this.previousStatus = previousStatus; }
    public void setEdited(boolean edited) { isEdited = edited; }
}