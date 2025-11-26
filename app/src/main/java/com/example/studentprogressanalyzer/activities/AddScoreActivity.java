package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.database.TestDAO;
import com.example.studentprogressanalyzer.models.Score;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.models.Test;
import com.example.studentprogressanalyzer.utils.ValidationHelper;
import com.example.studentprogressanalyzer.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class AddScoreActivity extends AppCompatActivity {

    private Spinner studentSpinner, subjectSpinner, testSpinner;
    private EditText scoreInput, testNameInput, dateInput;
    private Button saveButton, cancelButton;
    private StudentDAO studentDAO;
    private TestDAO testDAO;
    private SessionManager sessionManager;
    private ArrayList<Student> studentList;
    private ArrayList<Test> testList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_score);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Test Score");
        }

        studentDAO = new StudentDAO(this);
        testDAO = new TestDAO(this);
        sessionManager = new SessionManager(this);

        // Get views
        studentSpinner = findViewById(R.id.studentSpinner);
        subjectSpinner = findViewById(R.id.subjectSpinner);
        testSpinner = findViewById(R.id.testSpinner);
        scoreInput = findViewById(R.id.scoreInput);
        testNameInput = findViewById(R.id.testNameInput);
        dateInput = findViewById(R.id.dateInput);
        saveButton = findViewById(R.id.saveScoreButton);
        cancelButton = findViewById(R.id.cancelScoreButton);
        
        // Handle missing views gracefully
        if (testSpinner == null) {
            // If testSpinner is not found, hide test selection functionality
            testList = new ArrayList<>();
        }

        // Set current date
        String currentDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
        dateInput.setText(currentDate);

        // Load data
        loadStudents();
        setupSubjectSpinner();
        loadScheduledTests();

        // Save button click
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveScore();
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

    private void loadStudents() {
        try {
            studentList = studentDAO.getAllStudents();

            if (studentList == null || studentList.isEmpty()) {
                Toast.makeText(this, "No students found. Please add students first.", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            // Create array of student names for spinner
            ArrayList<String> studentNames = new ArrayList<>();
            for (Student student : studentList) {
                studentNames.add(student.getName() + " (" + student.getRollNumber() + ")");
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    studentNames
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            studentSpinner.setAdapter(adapter);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading students", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupSubjectSpinner() {
        try {
            String[] subjects = {
                    "Mathematics",
                    "Physics",
                    "Chemistry",
                    "Biology",
                    "Computer Science",
                    "English",
                    "History",
                    "Geography",
                    "Economics",
                    "Other"
            };

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    subjects
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            subjectSpinner.setAdapter(adapter);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadScheduledTests() {
        try {
            testList = testDAO.getScheduledTests(sessionManager.getUserId());
            ArrayList<String> testNames = new ArrayList<>();
            testNames.add("Custom Test");
            
            if (testList != null) {
                for (Test test : testList) {
                    testNames.add(test.getTestName() + " - " + test.getSubject());
                }
            }
            
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    testNames
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            if (testSpinner != null) {
                testSpinner.setAdapter(adapter);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveScore() {
        int studentPosition = studentSpinner.getSelectedItemPosition();
        String subject = subjectSpinner.getSelectedItem().toString();
        String scoreStr = scoreInput.getText().toString().trim();
        String testName = testNameInput.getText().toString().trim();
        String date = dateInput.getText().toString().trim();

        // Validate inputs
        if (studentPosition < 0) {
            Toast.makeText(this, "Please select a student", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!ValidationHelper.validateEditText(testNameInput, "Test name is required")) {
            return;
        }

        if (!ValidationHelper.validateEditText(scoreInput, "Score is required")) {
            return;
        }

        // Parse score
        int scoreValue;
        try {
            scoreValue = Integer.parseInt(scoreStr);
            if (!ValidationHelper.isValidScore(scoreValue)) {
                scoreInput.setError("Score must be between 0-100");
                scoreInput.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            scoreInput.setError("Invalid score value");
            scoreInput.requestFocus();
            return;
        }

        if (!ValidationHelper.validateEditText(dateInput, "Date is required")) {
            return;
        }

        // Get selected student
        Student selectedStudent = studentList.get(studentPosition);

        // Create score object
        Score score = new Score(
                selectedStudent.getId(),
                subject,
                scoreValue,
                date,
                testName
        );

        // Save to database
        long result = studentDAO.addScore(score);

        if (result > 0) {
            Toast.makeText(this, "Score added successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to add score. Please try again.", Toast.LENGTH_SHORT).show();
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
