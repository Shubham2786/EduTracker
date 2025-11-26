package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.DialogInterface;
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

public class EditStudentActivity extends AppCompatActivity {

    private EditText nameInput, rollInput, classInput, emailInput, phoneInput, attendanceInput;
    private Button updateButton, deleteButton;
    private StudentDAO studentDAO;
    private Student student;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_student);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Edit Student");
        }

        studentDAO = new StudentDAO(this);

        // Get student from intent
        student = (Student) getIntent().getSerializableExtra("student");
        if (student == null) {
            Toast.makeText(this, "Error loading student data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Get views
        nameInput = findViewById(R.id.editStudentName);
        rollInput = findViewById(R.id.editStudentRoll);
        classInput = findViewById(R.id.editStudentClass);
        emailInput = findViewById(R.id.editStudentEmail);
        phoneInput = findViewById(R.id.editStudentPhone);
        attendanceInput = findViewById(R.id.editStudentAttendance);
        updateButton = findViewById(R.id.updateStudentButton);
        deleteButton = findViewById(R.id.deleteStudentButton);

        // Populate fields
        populateFields();

        // Update button click
        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateStudent();
            }
        });

        // Delete button click
        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete();
            }
        });
    }

    private void populateFields() {
        nameInput.setText(student.getName());
        rollInput.setText(student.getRollNumber());
        classInput.setText(student.getClassName());
        emailInput.setText(student.getEmail());
        phoneInput.setText(student.getPhone());
        attendanceInput.setText(String.valueOf(student.getAttendance()));
    }

    private void updateStudent() {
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

        // Update student object
        student.setName(name);
        student.setRollNumber(rollNumber);
        student.setClassName(className);
        student.setEmail(email);
        student.setPhone(phone);
        student.setAttendance(attendance);

        // Update in database
        int result = studentDAO.updateStudent(student);

        if (result > 0) {
            Toast.makeText(this, "Student updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update student. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete this student? All associated scores will also be deleted.")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteStudent();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteStudent() {
        int result = studentDAO.deleteStudent(student.getId());

        if (result > 0) {
            Toast.makeText(this, "Student deleted successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to delete student. Please try again.", Toast.LENGTH_SHORT).show();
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