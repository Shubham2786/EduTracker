package com.example.studentprogressanalyzer.utils;

import android.content.Context;

public class RoleManager {
    private SessionManager sessionManager;
    
    public RoleManager(Context context) {
        this.sessionManager = new SessionManager(context);
    }
    
    public boolean isAdmin() {
        return "admin".equals(sessionManager.getUserRole());
    }
    
    public boolean isTeacher() {
        return "teacher".equals(sessionManager.getUserRole());
    }
    
    // Admin-only permissions
    public boolean canManageUsers() {
        return isAdmin();
    }
    
    public boolean canDeleteStudents() {
        return isAdmin();
    }
    
    public boolean canViewAllClasses() {
        return isAdmin();
    }
    
    public boolean canManageSystemSettings() {
        return isAdmin();
    }
    
    public boolean canExportAllData() {
        return isAdmin();
    }
    
    public boolean canViewTeacherPerformance() {
        return isAdmin();
    }
    
    // Teacher permissions
    public boolean canAddStudents() {
        return isTeacher() || isAdmin();
    }
    
    public boolean canEditStudents() {
        return isTeacher() || isAdmin();
    }
    
    public boolean canAddScores() {
        return isTeacher() || isAdmin();
    }
    
    public boolean canAddNotes() {
        return isTeacher() || isAdmin();
    }
}