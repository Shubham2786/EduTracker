package com.example.studentprogressanalyzer.models;

public class AttendanceSummary {
    private int studentId;
    private String studentName;
    private String rollNumber;
    private int totalClasses;
    private int presentCount;
    private int absentCount;
    private int lateCount;
    private double attendancePercentage;
    private String trend; // IMPROVING, CONSTANT, DROPPING
    private String lastUpdated;

    public AttendanceSummary() {}

    public AttendanceSummary(int studentId, String studentName, String rollNumber) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.rollNumber = rollNumber;
    }

    public void calculatePercentage() {
        if (totalClasses > 0) {
            attendancePercentage = (presentCount * 100.0) / totalClasses;
        }
    }

    // Getters
    public int getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getRollNumber() { return rollNumber; }
    public int getTotalClasses() { return totalClasses; }
    public int getPresentCount() { return presentCount; }
    public int getAbsentCount() { return absentCount; }
    public int getLateCount() { return lateCount; }
    public double getAttendancePercentage() { return attendancePercentage; }
    public String getTrend() { return trend; }
    public String getLastUpdated() { return lastUpdated; }

    // Setters
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public void setTotalClasses(int totalClasses) { this.totalClasses = totalClasses; }
    public void setPresentCount(int presentCount) { this.presentCount = presentCount; }
    public void setAbsentCount(int absentCount) { this.absentCount = absentCount; }
    public void setLateCount(int lateCount) { this.lateCount = lateCount; }
    public void setAttendancePercentage(double attendancePercentage) { this.attendancePercentage = attendancePercentage; }
    public void setTrend(String trend) { this.trend = trend; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
}