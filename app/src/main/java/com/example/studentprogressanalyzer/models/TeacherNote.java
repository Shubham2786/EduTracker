package com.example.studentprogressanalyzer.models;

public class TeacherNote {
    public enum NoteType {
        GENERAL, BEHAVIOR, ACADEMIC, ALERT
    }

    private int id;
    private int studentId;
    private int teacherId;
    private String content;
    private String date;
    private NoteType noteType;

    public TeacherNote() {}

    public TeacherNote(int studentId, int teacherId, String content, String date, NoteType noteType) {
        this.studentId = studentId;
        this.teacherId = teacherId;
        this.content = content;
        this.date = date;
        this.noteType = noteType;
    }

    // Getters
    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getTeacherId() { return teacherId; }
    public String getContent() { return content; }
    public String getDate() { return date; }
    public NoteType getNoteType() { return noteType; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }
    public void setContent(String content) { this.content = content; }
    public void setDate(String date) { this.date = date; }
    public void setNoteType(NoteType noteType) { this.noteType = noteType; }
}