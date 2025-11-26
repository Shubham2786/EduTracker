package com.example.studentprogressanalyzer.utils;

import android.util.Patterns;
import android.widget.EditText;

public class ValidationHelper {

    // Validate email
    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    // Validate phone number
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.length() >= 10 && phone.matches("\\d+");
    }

    // Validate password (minimum 6 characters)
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    // Validate empty field
    public static boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    // Validate EditText and show error
    public static boolean validateEditText(EditText editText, String errorMessage) {
        String text = editText.getText().toString().trim();
        if (isEmpty(text)) {
            editText.setError(errorMessage);
            editText.requestFocus();
            return false;
        }
        return true;
    }

    // Validate email EditText
    public static boolean validateEmail(EditText editText) {
        String email = editText.getText().toString().trim();
        if (isEmpty(email)) {
            editText.setError("Email is required");
            editText.requestFocus();
            return false;
        }
        if (!isValidEmail(email)) {
            editText.setError("Invalid email format");
            editText.requestFocus();
            return false;
        }
        return true;
    }

    // Validate password EditText
    public static boolean validatePassword(EditText editText) {
        String password = editText.getText().toString().trim();
        if (isEmpty(password)) {
            editText.setError("Password is required");
            editText.requestFocus();
            return false;
        }
        if (!isValidPassword(password)) {
            editText.setError("Password must be at least 6 characters");
            editText.requestFocus();
            return false;
        }
        return true;
    }

    // Validate phone EditText
    public static boolean validatePhone(EditText editText) {
        String phone = editText.getText().toString().trim();
        if (!isEmpty(phone) && !isValidPhone(phone)) {
            editText.setError("Invalid phone number");
            editText.requestFocus();
            return false;
        }
        return true;
    }

    // Validate score (0-100)
    public static boolean isValidScore(int score) {
        return score >= 0 && score <= 100;
    }

    // Validate attendance (0-100)
    public static boolean isValidAttendance(int attendance) {
        return attendance >= 0 && attendance <= 100;
    }
}