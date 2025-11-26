package com.example.studentprogressanalyzer.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.database.TestDAO;
import com.example.studentprogressanalyzer.models.Test;
import com.example.studentprogressanalyzer.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ScheduleTestActivity extends AppCompatActivity {
    private EditText testNameEdit, descriptionEdit, maxMarksEdit;
    private Spinner subjectSpinner, classSpinner;
    private Button dateButton, scheduleButton;
    private TestDAO testDAO;
    private SessionManager sessionManager;
    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule_test);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Schedule Test");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        setupSpinners();
        setupDatePicker();
        setupScheduleButton();
    }

    private void initViews() {
        testDAO = new TestDAO(this);
        sessionManager = new SessionManager(this);
        
        testNameEdit = findViewById(R.id.testNameEdit);
        descriptionEdit = findViewById(R.id.descriptionEdit);
        maxMarksEdit = findViewById(R.id.maxMarksEdit);
        subjectSpinner = findViewById(R.id.subjectSpinner);
        classSpinner = findViewById(R.id.classSpinner);
        dateButton = findViewById(R.id.dateButton);
        scheduleButton = findViewById(R.id.scheduleButton);
    }

    private void setupSpinners() {
        try {
            // Subject spinner
            String[] subjects = {"Mathematics", "Science", "English", "History", "Geography"};
            ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subjects);
            subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            subjectSpinner.setAdapter(subjectAdapter);

            // Class spinner
            String[] classes = {"10-A", "10-B", "11-A", "11-B", "12-A", "12-B"};
            ArrayAdapter<String> classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classes);
            classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            classSpinner.setAdapter(classAdapter);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error setting up form", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupDatePicker() {
        dateButton.setOnClickListener(v -> {
            try {
                Calendar calendar = Calendar.getInstance();
                DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        Calendar selectedCalendar = Calendar.getInstance();
                        selectedCalendar.set(year, month, dayOfMonth);
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        selectedDate = sdf.format(selectedCalendar.getTime());
                        
                        SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                        dateButton.setText(displayFormat.format(selectedCalendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                );
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
                datePickerDialog.show();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error opening date picker", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupScheduleButton() {
        scheduleButton.setOnClickListener(v -> {
            try {
                String testName = testNameEdit.getText().toString().trim();
                String description = descriptionEdit.getText().toString().trim();
                String maxMarksStr = maxMarksEdit.getText().toString().trim();

                if (testName.isEmpty()) {
                    Toast.makeText(this, "Please enter test name", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (selectedDate == null) {
                    Toast.makeText(this, "Please select test date", Toast.LENGTH_SHORT).show();
                    return;
                }

                int maxMarks = 100;
                if (!maxMarksStr.isEmpty()) {
                    try {
                        maxMarks = Integer.parseInt(maxMarksStr);
                        if (maxMarks <= 0) {
                            Toast.makeText(this, "Max marks must be greater than 0", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid max marks", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }

                Test test = new Test(
                    testName,
                    subjectSpinner.getSelectedItem().toString(),
                    classSpinner.getSelectedItem().toString(),
                    selectedDate,
                    description,
                    maxMarks,
                    sessionManager.getUserId()
                );

                long result = testDAO.scheduleTest(test);
                if (result > 0) {
                    Toast.makeText(this, "Test scheduled successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to schedule test", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error scheduling test", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}