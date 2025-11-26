package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.database.UserDAO;
import com.example.studentprogressanalyzer.models.User;
import com.example.studentprogressanalyzer.utils.SessionManager;
import com.example.studentprogressanalyzer.utils.ValidationHelper;

public class ProfileActivity extends AppCompatActivity {

    private TextView roleText;
    private EditText nameInput, emailInput;
    private Button updateButton;
    private UserDAO userDAO;
    private SessionManager sessionManager;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Edit Profile");
        }

        userDAO = new UserDAO(this);
        sessionManager = new SessionManager(this);

        // Get views
        roleText = findViewById(R.id.profileRole);
        nameInput = findViewById(R.id.profileName);
        emailInput = findViewById(R.id.profileEmail);
        updateButton = findViewById(R.id.updateProfileButton);

        // Load user data
        loadUserData();

        // Update button click
        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateProfile();
            }
        });
    }

    private void loadUserData() {
        int userId = sessionManager.getUserId();
        currentUser = userDAO.getUserById(userId);

        if (currentUser != null) {
            nameInput.setText(currentUser.getName());
            emailInput.setText(currentUser.getEmail());
            roleText.setText("Role: " + currentUser.getRole().toUpperCase());
        }
    }

    private void updateProfile() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();

        // Validate inputs
        if (!ValidationHelper.validateEditText(nameInput, "Name is required")) {
            return;
        }

        if (!ValidationHelper.validateEmail(emailInput)) {
            return;
        }

        // Update user object
        currentUser.setName(name);
        currentUser.setEmail(email);

        // Update in database
        int result = userDAO.updateUser(currentUser);

        if (result > 0) {
            // Update session
            sessionManager.createLoginSession(
                    currentUser.getId(),
                    currentUser.getName(),
                    currentUser.getEmail(),
                    currentUser.getRole()
            );

            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update profile. Please try again.", Toast.LENGTH_SHORT).show();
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
