package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.database.UserDAO;
import com.example.studentprogressanalyzer.database.TeacherAssignmentDAO;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.models.User;
import com.example.studentprogressanalyzer.models.TeacherAssignment;
import com.example.studentprogressanalyzer.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;

public class TeacherProfileActivity extends AppCompatActivity {
    
    private TextInputEditText nameEdit, employeeIdEdit, phoneEdit, emailEdit;
    private Spinner departmentSpinner, designationSpinner;
    private MaterialButton saveButton, changePasswordButton;
    private TextView assignmentsText, workSummaryText, roleText, noAssignmentsText;
    private LinearLayout assignmentsContainer;
    
    private SessionManager sessionManager;
    private UserDAO userDAO;
    private TeacherAssignmentDAO assignmentDAO;
    private StudentDAO studentDAO;
    private User currentUser;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_profile);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Teacher Profile");
        }
        
        initViews();
        loadProfile();
    }
    
    private void initViews() {
        nameEdit = findViewById(R.id.nameEdit);
        employeeIdEdit = findViewById(R.id.employeeIdEdit);
        phoneEdit = findViewById(R.id.phoneEdit);
        emailEdit = findViewById(R.id.emailEdit);
        departmentSpinner = findViewById(R.id.departmentSpinner);
        designationSpinner = findViewById(R.id.designationSpinner);
        saveButton = findViewById(R.id.saveButton);
        changePasswordButton = findViewById(R.id.changePasswordButton);
        assignmentsText = findViewById(R.id.assignmentsText);
        workSummaryText = findViewById(R.id.workSummaryText);
        roleText = findViewById(R.id.roleText);
        assignmentsContainer = findViewById(R.id.assignmentsContainer);
        noAssignmentsText = findViewById(R.id.noAssignmentsText);
        
        sessionManager = new SessionManager(this);
        userDAO = new UserDAO(this);
        assignmentDAO = new TeacherAssignmentDAO(this);
        studentDAO = new StudentDAO(this);
        
        setupSpinners();
        setupButtons();
    }
    
    private void setupSpinners() {
        String[] departments = {
            "Computer Engineering", "Information Technology", "Electronics Engineering",
            "Electronics & Telecommunication Engineering", "Electrical Engineering",
            "Mechanical Engineering", "Civil Engineering", "Instrumentation Engineering",
            "Chemical Engineering", "Artificial Intelligence & Data Science",
            "Artificial Intelligence & Machine Learning", "Robotics & Automation",
            "Biomedical Engineering", "Production Engineering", "Mechatronics Engineering",
            "Mining Engineering"
        };
        
        String[] designations = {
            "Assistant Professor", "Associate Professor", "Professor", "Lecturer",
            "Senior Lecturer", "Head of Department (HOD)", "Adjunct Faculty",
            "Visiting Faculty", "Teaching Assistant"
        };
        
        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, departments);
        deptAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        departmentSpinner.setAdapter(deptAdapter);
        
        ArrayAdapter<String> desigAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, designations);
        desigAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        designationSpinner.setAdapter(desigAdapter);
    }
    
    private void setupButtons() {
        saveButton.setOnClickListener(v -> saveProfile());
        changePasswordButton.setOnClickListener(v -> showChangePasswordDialog());
    }
    
    private void loadProfile() {
        int userId = sessionManager.getUserId();
        currentUser = userDAO.getUserById(userId);
        
        if (currentUser != null) {
            nameEdit.setText(currentUser.getName());
            employeeIdEdit.setText(currentUser.getEmployeeId());
            phoneEdit.setText(currentUser.getPhone());
            emailEdit.setText(currentUser.getEmail());
            emailEdit.setEnabled(false);
            roleText.setText("Role: " + currentUser.getRole().toUpperCase());
            
            if (currentUser.getDepartment() != null) {
                @SuppressWarnings("unchecked")
                ArrayAdapter<String> deptAdapter = (ArrayAdapter<String>)departmentSpinner.getAdapter();
                int deptPos = deptAdapter.getPosition(currentUser.getDepartment());
                if (deptPos >= 0) departmentSpinner.setSelection(deptPos);
            }
            if (currentUser.getDesignation() != null) {
                @SuppressWarnings("unchecked")
                ArrayAdapter<String> desigAdapter = (ArrayAdapter<String>)designationSpinner.getAdapter();
                int desigPos = desigAdapter.getPosition(currentUser.getDesignation());
                if (desigPos >= 0) designationSpinner.setSelection(desigPos);
            }
            
            loadAssignments();
            loadWorkSummary();
        }
    }
    
    private void loadAssignments() {
        ArrayList<TeacherAssignment> assignments = assignmentDAO.getTeacherAssignments(currentUser.getId());
        assignmentsContainer.removeAllViews();
        
        if (assignments.isEmpty()) {
            noAssignmentsText.setVisibility(View.VISIBLE);
            assignmentsContainer.setVisibility(View.GONE);
        } else {
            noAssignmentsText.setVisibility(View.GONE);
            assignmentsContainer.setVisibility(View.VISIBLE);
            
            for (TeacherAssignment assignment : assignments) {
                TextView assignmentText = new TextView(this);
                assignmentText.setText("• " + assignment.getDisplayName());
                assignmentText.setTextSize(14);
                assignmentText.setPadding(0, 8, 0, 8);
                assignmentsContainer.addView(assignmentText);
            }
        }
        
        assignmentsText.setText("Teaching Assignments (" + assignments.size() + ")");
    }
    
    private void loadWorkSummary() {
        ArrayList<TeacherAssignment> assignments = assignmentDAO.getTeacherAssignments(currentUser.getId());
        int totalStudents = 0;
        
        for (TeacherAssignment assignment : assignments) {
            // Count students for each assignment
            ArrayList<com.example.studentprogressanalyzer.models.Student> students = 
                studentDAO.getAllStudents();
            for (com.example.studentprogressanalyzer.models.Student s : students) {
                if (assignment.getAcademicYear().equals(s.getAcademicYear()) &&
                    assignment.getDivision().equals(s.getDivision())) {
                    totalStudents++;
                }
            }
        }
        
        String summary = "Total Students: " + totalStudents + "\n" +
                        "Classes Managed: " + assignments.size();
        workSummaryText.setText(summary);
    }
    
    private void saveProfile() {
        currentUser.setName(nameEdit.getText().toString().trim());
        currentUser.setEmployeeId(employeeIdEdit.getText().toString().trim());
        currentUser.setDepartment(departmentSpinner.getSelectedItem().toString());
        currentUser.setDesignation(designationSpinner.getSelectedItem().toString());
        currentUser.setPhone(phoneEdit.getText().toString().trim());
        
        if (userDAO.updateUser(currentUser) > 0) {
            Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show();
        }
    }
    

    
    private void showChangePasswordDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        
        EditText oldPasswordEdit = dialogView.findViewById(R.id.oldPasswordEdit);
        EditText newPasswordEdit = dialogView.findViewById(R.id.newPasswordEdit);
        EditText confirmPasswordEdit = dialogView.findViewById(R.id.confirmPasswordEdit);
        
        builder.setView(dialogView)
               .setTitle("Change Password")
               .setPositiveButton("Change", (dialog, which) -> {
                   String oldPass = oldPasswordEdit.getText().toString();
                   String newPass = newPasswordEdit.getText().toString();
                   String confirmPass = confirmPasswordEdit.getText().toString();
                   
                   if (!oldPass.equals(currentUser.getPassword())) {
                       Toast.makeText(this, "Old password incorrect", Toast.LENGTH_SHORT).show();
                   } else if (!newPass.equals(confirmPass)) {
                       Toast.makeText(this, "Passwords don't match", Toast.LENGTH_SHORT).show();
                   } else if (newPass.length() < 6) {
                       Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                   } else {
                       if (userDAO.updatePassword(currentUser.getId(), newPass) > 0) {
                           Toast.makeText(this, "Password changed successfully", Toast.LENGTH_SHORT).show();
                       }
                   }
               })
               .setNegativeButton("Cancel", null)
               .show();
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
