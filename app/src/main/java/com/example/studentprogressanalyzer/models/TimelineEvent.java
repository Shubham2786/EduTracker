package com.example.studentprogressanalyzer.models;

public class TimelineEvent {
    public enum EventType {
        TEST_SCORE, ATTENDANCE, NOTE, ALERT
    }

    private int id;
    private int studentId;
    private EventType eventType;
    private String title;
    private String description;
    private String date;
    private Object data; // Can hold Score, AttendanceRecord, TeacherNote, or RiskAlert

    public TimelineEvent() {}

    public TimelineEvent(int studentId, EventType eventType, String title, String description, String date, Object data) {
        this.studentId = studentId;
        this.eventType = eventType;
        this.title = title;
        this.description = description;
        this.date = date;
        this.data = data;
    }

    // Getters
    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public EventType getEventType() { return eventType; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public Object getData() { return data; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setDate(String date) { this.date = date; }
    public void setData(Object data) { this.data = data; }
}