package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.database.UserDAO;
import com.example.studentprogressanalyzer.models.User;
import com.example.studentprogressanalyzer.utils.ValidationHelper;

public class RegisterActivity extends AppCompatActivity {

    private EditText nameInput, emailInput, passwordInput, confirmPasswordInput;
    private RadioGroup roleGroup;
    private RadioButton teacherRole, adminRole;
    private Button registerButton;
    private TextView loginLink;
    private UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize
        userDAO = new UserDAO(this);

        // Get views
        nameInput = findViewById(R.id.registerName);
        emailInput = findViewById(R.id.registerEmail);
        passwordInput = findViewById(R.id.registerPassword);
        confirmPasswordInput = findViewById(R.id.registerConfirmPassword);
        roleGroup = findViewById(R.id.roleGroup);
        teacherRole = findViewById(R.id.roleTeacher);
        adminRole = findViewById(R.id.roleAdmin);
        registerButton = findViewById(R.id.registerButton);
        loginLink = findViewById(R.id.loginLink);

        // Set default role
        teacherRole.setChecked(true);

        // Register button click
        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });

        // Login link click
        loginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void registerUser() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();

        // Validate inputs
        if (!ValidationHelper.validateEditText(nameInput, "Name is required")) {
            return;
        }

        if (!ValidationHelper.validateEmail(emailInput)) {
            return;
        }

        if (!ValidationHelper.validatePassword(passwordInput)) {
            return;
        }

        if (ValidationHelper.isEmpty(confirmPassword)) {
            confirmPasswordInput.setError("Please confirm password");
            confirmPasswordInput.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordInput.setError("Passwords do not match");
            confirmPasswordInput.requestFocus();
            return;
        }

        // Check if email already exists
        if (userDAO.isEmailExists(email)) {
            emailInput.setError("Email already registered");
            emailInput.requestFocus();
            return;
        }

        // Get selected role
        String role = teacherRole.isChecked() ? "teacher" : "admin";

        // Create user object
        User user = new User(name, email, password, role);

        // Register user
        long result = userDAO.registerUser(user);

        if (result > 0) {
            Toast.makeText(this, "Registration successful! Please login.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}