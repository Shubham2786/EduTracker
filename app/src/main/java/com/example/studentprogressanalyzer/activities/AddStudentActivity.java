package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.utils.ValidationHelper;

public class AddStudentActivity extends AppCompatActivity {

    private EditText nameInput, rollInput, classInput, emailInput, phoneInput, attendanceInput;
    private Button saveButton, cancelButton;
    private StudentDAO studentDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add New Student");
        }

        studentDAO = new StudentDAO(this);

        // Get views
        nameInput = findViewById(R.id.addStudentName);
        rollInput = findViewById(R.id.addStudentRoll);
        classInput = findViewById(R.id.addStudentClass);
        emailInput = findViewById(R.id.addStudentEmail);
        phoneInput = findViewById(R.id.addStudentPhone);
        attendanceInput = findViewById(R.id.addStudentAttendance);
        saveButton = findViewById(R.id.saveStudentButton);
        cancelButton = findViewById(R.id.cancelStudentButton);

        // Set default attendance
        attendanceInput.setText("85");

        // Save button click
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveStudent();
            }
        });

        // Cancel button click
        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void saveStudent() {
        String name = nameInput.getText().toString().trim();
        String rollNumber = rollInput.getText().toString().trim();
        String className = classInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String attendanceStr = attendanceInput.getText().toString().trim();

        // Validate inputs
        if (!ValidationHelper.validateEditText(nameInput, "Name is required")) {
            return;
        }

        if (!ValidationHelper.validateEditText(rollInput, "Roll number is required")) {
            return;
        }

        if (!ValidationHelper.validateEditText(classInput, "Class is required")) {
            return;
        }

        // Validate email if provided
        if (!ValidationHelper.isEmpty(email) && !ValidationHelper.isValidEmail(email)) {
            emailInput.setError("Invalid email format");
            emailInput.requestFocus();
            return;
        }

        // Validate phone if provided
        if (!ValidationHelper.validatePhone(phoneInput)) {
            return;
        }

        // Check if roll number already exists
        if (studentDAO.isRollNumberExists(rollNumber)) {
            rollInput.setError("Roll number already exists");
            rollInput.requestFocus();
            return;
        }

        // Parse attendance
        int attendance = 85;
        if (!ValidationHelper.isEmpty(attendanceStr)) {
            try {
                attendance = Integer.parseInt(attendanceStr);
                if (!ValidationHelper.isValidAttendance(attendance)) {
                    attendanceInput.setError("Attendance must be between 0-100");
                    attendanceInput.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                attendanceInput.setError("Invalid attendance value");
                attendanceInput.requestFocus();
                return;
            }
        }

        // Create student object
        Student student = new Student(name, rollNumber, className, email, phone);
        student.setAttendance(attendance);

        // Save to database
        long result = studentDAO.addStudent(student);

        if (result > 0) {
            Toast.makeText(this, "Student added successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to add student. Please try again.", Toast.LENGTH_SHORT).show();
        }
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
