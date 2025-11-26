package com.example.studentprogressanalyzer.models;

import java.io.Serializable;

public class User implements Serializable {
    private int id;
    private String name;
    private String email;
    private String password;
    private String role; // "teacher" or "admin"
    private String employeeId;
    private String department;
    private String designation;
    private String phone;
    private String profilePicture;
    private String defaultYear;
    private String defaultDivision;
    private String defaultBatch;

    public User() {
    }

    public User(int id, String name, String email, String password, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public User(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getEmployeeId() { return employeeId; }
    public String getDepartment() { return department; }
    public String getDesignation() { return designation; }
    public String getPhone() { return phone; }
    public String getProfilePicture() { return profilePicture; }
    public String getDefaultYear() { return defaultYear; }
    public String getDefaultDivision() { return defaultDivision; }
    public String getDefaultBatch() { return defaultBatch; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public void setDepartment(String department) { this.department = department; }
    public void setDesignation(String designation) { this.designation = designation; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }
    public void setDefaultYear(String defaultYear) { this.defaultYear = defaultYear; }
    public void setDefaultDivision(String defaultDivision) { this.defaultDivision = defaultDivision; }
    public void setDefaultBatch(String defaultBatch) { this.defaultBatch = defaultBatch; }
}