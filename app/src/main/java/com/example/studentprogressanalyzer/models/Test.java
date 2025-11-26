package com.example.studentprogressanalyzer.models;

public class Test {
    public enum Status {
        SCHEDULED, COMPLETED, CANCELLED
    }

    private int id;
    private String testName;
    private String subject;
    private String className;
    private String scheduledDate;
    private String description;
    private int maxMarks;
    private Status status;
    private int teacherId;

    public Test() {}

    public Test(String testName, String subject, String className, String scheduledDate, 
                String description, int maxMarks, int teacherId) {
        this.testName = testName;
        this.subject = subject;
        this.className = className;
        this.scheduledDate = scheduledDate;
        this.description = description;
        this.maxMarks = maxMarks;
        this.teacherId = teacherId;
        this.status = Status.SCHEDULED;
    }

    // Getters
    public int getId() { return id; }
    public String getTestName() { return testName; }
    public String getSubject() { return subject; }
    public String getClassName() { return className; }
    public String getScheduledDate() { return scheduledDate; }
    public String getDescription() { return description; }
    public int getMaxMarks() { return maxMarks; }
    public Status getStatus() { return status; }
    public int getTeacherId() { return teacherId; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTestName(String testName) { this.testName = testName; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setClassName(String className) { this.className = className; }
    public void setScheduledDate(String scheduledDate) { this.scheduledDate = scheduledDate; }
    public void setDescription(String description) { this.description = description; }
    public void setMaxMarks(int maxMarks) { this.maxMarks = maxMarks; }
    public void setStatus(Status status) { this.status = status; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }
}