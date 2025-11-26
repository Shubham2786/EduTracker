package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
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

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private Button loginButton;
    private TextView registerLink;
    private UserDAO userDAO;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize
        userDAO = new UserDAO(this);
        sessionManager = new SessionManager(this);

        // Get views
        emailInput = findViewById(R.id.loginEmail);
        passwordInput = findViewById(R.id.loginPassword);
        loginButton = findViewById(R.id.loginButton);
        registerLink = findViewById(R.id.registerLink);

        // Login button click
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        // Register link click
        registerLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }

    private void loginUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        // Validate inputs
        if (!ValidationHelper.validateEmail(emailInput)) {
            return;
        }

        if (!ValidationHelper.validatePassword(passwordInput)) {
            return;
        }

        // Attempt login
        User user = userDAO.loginUser(email, password);

        if (user != null) {
            // Login successful
            sessionManager.createLoginSession(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole()
            );

            Toast.makeText(this, "Welcome back, " + user.getName() + "!", Toast.LENGTH_SHORT).show();

            // Navigate to MainActivity
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            // Login failed
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        // Exit app on back press from login screen
        finishAffinity();
    }
}
