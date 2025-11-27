package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.adapters.SubjectAssignmentAdapter;
import com.example.studentprogressanalyzer.database.TeacherAssignmentDAO;
import com.example.studentprogressanalyzer.database.AttendanceDAO;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.models.TeacherAssignment;
import com.example.studentprogressanalyzer.models.User;
import com.example.studentprogressanalyzer.models.Alert;
import com.example.studentprogressanalyzer.utils.SessionManager;
import com.example.studentprogressanalyzer.utils.AlertGenerator;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import android.app.AlertDialog;
import android.widget.LinearLayout;
import java.util.HashMap;
import java.util.Map;

public class TeacherDashboardActivity extends AppCompatActivity {
    
    private TextView welcomeText, todayDateText, totalSubjectsText, totalStudentsText, attendanceStatusText;
    private TextView avgScoreText, passingRateText, atRiskCountText;
    private RecyclerView subjectsRecyclerView;
    private CardView quickAttendanceCard, quickMarksCard, viewStudentsCard, viewReportsCard, addTestScoreCard;
    private MaterialButton compareClassesButton;
    private Spinner yearFilterSpinner, divisionFilterSpinner, batchFilterSpinner, subjectFilterSpinner;
    private MaterialButton resetFiltersButton;
    
    private SessionManager sessionManager;
    private TeacherAssignmentDAO assignmentDAO;
    private AttendanceDAO attendanceDAO;
    private StudentDAO studentDAO;
    private User currentUser;
    private SubjectAssignmentAdapter adapter;
    
    private String selectedYear = "ALL";
    private String selectedDivision = "ALL";
    private String selectedBatch = "ALL";
    private String selectedSubject = "ALL";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_dashboard);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Teacher's Corner");
        }
        
        initViews();
        loadDashboardData();
    }
    
    private void initViews() {
        welcomeText = findViewById(R.id.welcomeText);
        todayDateText = findViewById(R.id.todayDateText);
        totalSubjectsText = findViewById(R.id.totalSubjectsText);
        totalStudentsText = findViewById(R.id.totalStudentsText);
        attendanceStatusText = findViewById(R.id.attendanceStatusText);
        avgScoreText = findViewById(R.id.avgScoreText);
        passingRateText = findViewById(R.id.passingRateText);
        atRiskCountText = findViewById(R.id.atRiskCountText);
        subjectsRecyclerView = findViewById(R.id.subjectsRecyclerView);
        quickAttendanceCard = findViewById(R.id.quickAttendanceCard);
        quickMarksCard = findViewById(R.id.quickMarksCard);
        viewStudentsCard = findViewById(R.id.viewStudentsCard);
        viewReportsCard = findViewById(R.id.viewReportsCard);
        addTestScoreCard = findViewById(R.id.addTestScoreCard);
        compareClassesButton = findViewById(R.id.compareClassesButton);
        yearFilterSpinner = findViewById(R.id.yearFilterSpinner);
        divisionFilterSpinner = findViewById(R.id.divisionFilterSpinner);
        batchFilterSpinner = findViewById(R.id.batchFilterSpinner);
        subjectFilterSpinner = findViewById(R.id.subjectFilterSpinner);
        resetFiltersButton = findViewById(R.id.resetFiltersButton);
        
        sessionManager = new SessionManager(this);
        assignmentDAO = new TeacherAssignmentDAO(this);
        attendanceDAO = new AttendanceDAO(this);
        studentDAO = new StudentDAO(this);
        
        currentUser = (User) getIntent().getSerializableExtra("user");
        if (currentUser == null) {
            finish();
            return;
        }
        
        setupRecyclerView();
        setupClickListeners();
        setupFilters();
    }
    
    private void setupRecyclerView() {
        subjectsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubjectAssignmentAdapter(new ArrayList<>(), assignment -> {
            Intent intent = new Intent(this, TeacherAttendanceActivity.class);
            intent.putExtra("assignment", assignment);
            startActivity(intent);
        });
        subjectsRecyclerView.setAdapter(adapter);
    }
    
    private void setupClickListeners() {
        quickAttendanceCard.setOnClickListener(v -> {
            startActivity(new Intent(this, AttendanceDashboardActivity.class));
        });
        
        quickMarksCard.setOnClickListener(v -> {
            startActivity(new Intent(this, TeacherMarksActivity.class));
        });
        
        viewStudentsCard.setOnClickListener(v -> {
            startActivity(new Intent(this, HierarchicalStudentActivity.class));
        });
        
        addTestScoreCard.setOnClickListener(v -> {
            startActivity(new Intent(this, AddScoreActivity.class));
        });
        
        viewReportsCard.setOnClickListener(v -> {
            Intent intent = new Intent(this, TeacherAlertsActivity.class);
            intent.putExtra("year", selectedYear);
            intent.putExtra("division", selectedDivision);
            intent.putExtra("batch", selectedBatch);
            intent.putExtra("subject", selectedSubject);
            intent.putExtra("teacherId", currentUser.getId());
            startActivity(intent);
        });
        
        compareClassesButton.setOnClickListener(v -> showClassComparison());
    }
    
    private void setupFilters() {
        ArrayList<TeacherAssignment> assignments = assignmentDAO.getTeacherAssignments(currentUser.getId());
        
        ArrayList<String> years = new ArrayList<>();
        ArrayList<String> divisions = new ArrayList<>();
        ArrayList<String> batches = new ArrayList<>();
        ArrayList<String> subjects = new ArrayList<>();
        
        years.add("ALL");
        divisions.add("ALL");
        batches.add("ALL");
        subjects.add("ALL");
        
        for (TeacherAssignment assignment : assignments) {
            if (!years.contains(assignment.getAcademicYear())) years.add(assignment.getAcademicYear());
            if (!divisions.contains(assignment.getDivision())) divisions.add(assignment.getDivision());
            if (!batches.contains(assignment.getBatch())) batches.add(assignment.getBatch());
            if (assignment.getSubject() != null && !subjects.contains(assignment.getSubject())) 
                subjects.add(assignment.getSubject());
        }
        
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        yearFilterSpinner.setAdapter(yearAdapter);
        
        ArrayAdapter<String> divisionAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, divisions);
        divisionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        divisionFilterSpinner.setAdapter(divisionAdapter);
        
        ArrayAdapter<String> batchAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, batches);
        batchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        batchFilterSpinner.setAdapter(batchAdapter);
        
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subjects);
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        subjectFilterSpinner.setAdapter(subjectAdapter);
        
        yearFilterSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                selectedYear = parent.getItemAtPosition(position).toString();
                loadDashboardData();
            }
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        
        divisionFilterSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                selectedDivision = parent.getItemAtPosition(position).toString();
                loadDashboardData();
            }
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        
        batchFilterSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                selectedBatch = parent.getItemAtPosition(position).toString();
                loadDashboardData();
            }
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        
        subjectFilterSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                selectedSubject = parent.getItemAtPosition(position).toString();
                loadDashboardData();
            }
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        
        resetFiltersButton.setOnClickListener(v -> {
            yearFilterSpinner.setSelection(0);
            divisionFilterSpinner.setSelection(0);
            batchFilterSpinner.setSelection(0);
            subjectFilterSpinner.setSelection(0);
        });
    }
    
    private void loadDashboardData() {
        welcomeText.setText("Welcome, " + currentUser.getName());
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.getDefault());
        todayDateText.setText(dateFormat.format(new Date()));
        
        ArrayList<TeacherAssignment> assignments = assignmentDAO.getTeacherAssignments(currentUser.getId());
        ArrayList<TeacherAssignment> filteredAssignments = filterAssignments(assignments);
        
        totalSubjectsText.setText(String.valueOf(filteredAssignments.size()));
        adapter.updateAssignments(filteredAssignments);
        
        ArrayList<com.example.studentprogressanalyzer.models.Student> allStudents = getFilteredStudents(filteredAssignments);
        totalStudentsText.setText(String.valueOf(allStudents.size()));
        
        calculateAnalytics(allStudents);
        
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        boolean attendanceMarked = attendanceDAO.isAttendanceMarkedForDate(today);
        attendanceStatusText.setText(attendanceMarked ? "Marked" : "Pending");
    }
    
    private ArrayList<TeacherAssignment> filterAssignments(ArrayList<TeacherAssignment> assignments) {
        ArrayList<TeacherAssignment> filtered = new ArrayList<>();
        for (TeacherAssignment assignment : assignments) {
            boolean matches = true;
            if (!selectedYear.equals("ALL") && !assignment.getAcademicYear().equals(selectedYear)) matches = false;
            if (!selectedDivision.equals("ALL") && !assignment.getDivision().equals(selectedDivision)) matches = false;
            if (!selectedBatch.equals("ALL") && !assignment.getBatch().equals(selectedBatch)) matches = false;
            if (!selectedSubject.equals("ALL") && assignment.getSubject() != null && !assignment.getSubject().equals(selectedSubject)) matches = false;
            if (matches) filtered.add(assignment);
        }
        return filtered;
    }
    
    private ArrayList<com.example.studentprogressanalyzer.models.Student> getFilteredStudents(ArrayList<TeacherAssignment> assignments) {
        ArrayList<com.example.studentprogressanalyzer.models.Student> students = new ArrayList<>();
        for (TeacherAssignment assignment : assignments) {
            ArrayList<com.example.studentprogressanalyzer.models.Student> assignmentStudents = 
                studentDAO.getStudentsByYearDivisionBatch(
                    assignment.getAcademicYear(), 
                    assignment.getDivision(), 
                    assignment.getBatch()
                );
            for (com.example.studentprogressanalyzer.models.Student s : assignmentStudents) {
                if (!students.contains(s)) students.add(s);
            }
        }
        return students;
    }
    
    private void calculateAnalytics(ArrayList<com.example.studentprogressanalyzer.models.Student> students) {
        if (students.isEmpty()) {
            avgScoreText.setText("0");
            passingRateText.setText("0%");
            atRiskCountText.setText("0");
            return;
        }
        
        double totalScore = 0;
        int passingCount = 0;
        int atRiskCount = 0;
        
        for (com.example.studentprogressanalyzer.models.Student student : students) {
            double avgScore = student.getAverageScore();
            totalScore += avgScore;
            if (avgScore >= 40) passingCount++;
            if (avgScore < 40 || student.getAttendance() < 75) atRiskCount++;
        }
        
        avgScoreText.setText(String.format("%.1f", totalScore / students.size()));
        passingRateText.setText(String.format("%.0f%%", (passingCount * 100.0) / students.size()));
        
        ArrayList<Alert> alerts = AlertGenerator.generateAlerts(students);
        atRiskCountText.setText(String.valueOf(alerts.size()));
    }
    
    private void showClassComparison() {
        ArrayList<TeacherAssignment> assignments = assignmentDAO.getTeacherAssignments(currentUser.getId());
        Map<String, ArrayList<com.example.studentprogressanalyzer.models.Student>> classGroups = new HashMap<>();
        
        for (TeacherAssignment assignment : assignments) {
            String classKey = assignment.getAcademicYear() + " - " + assignment.getDivision() + " - Batch " + assignment.getBatch();
            ArrayList<com.example.studentprogressanalyzer.models.Student> students = 
                studentDAO.getStudentsByYearDivisionBatch(
                    assignment.getAcademicYear(), 
                    assignment.getDivision(), 
                    assignment.getBatch()
                );
            if (!students.isEmpty()) {
                classGroups.put(classKey, students);
            }
        }
        
        StringBuilder comparison = new StringBuilder();
        for (Map.Entry<String, ArrayList<com.example.studentprogressanalyzer.models.Student>> entry : classGroups.entrySet()) {
            String className = entry.getKey();
            ArrayList<com.example.studentprogressanalyzer.models.Student> students = entry.getValue();
            
            double totalScore = 0;
            int passingCount = 0;
            for (com.example.studentprogressanalyzer.models.Student s : students) {
                totalScore += s.getAverageScore();
                if (s.getAverageScore() >= 40) passingCount++;
            }
            
            double avgScore = students.size() > 0 ? totalScore / students.size() : 0;
            double passingRate = students.size() > 0 ? (passingCount * 100.0) / students.size() : 0;
            
            comparison.append("📚 ").append(className).append("\n");
            comparison.append("   Students: ").append(students.size()).append("\n");
            comparison.append("   Avg Score: ").append(String.format("%.1f", avgScore)).append("\n");
            comparison.append("   Passing Rate: ").append(String.format("%.0f%%", passingRate)).append("\n\n");
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Class Comparison")
               .setMessage(comparison.toString())
               .setPositiveButton("Close", null)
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
