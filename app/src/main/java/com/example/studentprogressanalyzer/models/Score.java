package com.example.studentprogressanalyzer.models;

public class Score {
    private int id;
    private int studentId;
    private String subject;
    private int score;
    private String date;
    private String testName;

    public Score() {
    }

    public Score(int id, int studentId, String subject, int score, String date, String testName) {
        this.id = id;
        this.studentId = studentId;
        this.subject = subject;
        this.score = score;
        this.date = date;
        this.testName = testName;
    }

    public Score(int studentId, String subject, int score, String date, String testName) {
        this.studentId = studentId;
        this.subject = subject;
        this.score = score;
        this.date = date;
        this.testName = testName;
    }

    // Getters
    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public String getSubject() { return subject; }
    public int getScore() { return score; }
    public String getDate() { return date; }
    public String getTestName() { return testName; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setScore(int score) { this.score = score; }
    public void setDate(String date) { this.date = date; }
    public void setTestName(String testName) { this.testName = testName; }
}
