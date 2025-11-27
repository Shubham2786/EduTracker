package com.example.studentprogressanalyzer.models;

import java.io.Serializable;

public class TeacherAssignment implements Serializable {
    private int id;
    private int teacherId;
    private String academicYear;
    private String division;
    private String batch;
    private String subject;
    private boolean isCoordinator;
    
    public TeacherAssignment() {}
    
    public TeacherAssignment(int teacherId, String academicYear, String division, String batch) {
        this.teacherId = teacherId;
        this.academicYear = academicYear;
        this.division = division;
        this.batch = batch;
        this.isCoordinator = false;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }
    
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    
    public String getDivision() { return division; }
    public void setDivision(String division) { this.division = division; }
    
    public String getBatch() { return batch; }
    public void setBatch(String batch) { this.batch = batch; }
    
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    
    public boolean isCoordinator() { return isCoordinator; }
    public void setCoordinator(boolean coordinator) { isCoordinator = coordinator; }
    
    public String getDisplayName() {
        String display = academicYear + " - " + division;
        if (batch != null && !batch.isEmpty()) display += " - Batch " + batch;
        if (subject != null && !subject.isEmpty()) display += " - " + subject;
        if (isCoordinator) display += " (Class Coordinator)";
        return display;
    }
}
