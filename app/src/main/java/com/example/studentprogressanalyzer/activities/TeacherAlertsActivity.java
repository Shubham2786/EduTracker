package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.adapters.AlertAdapter;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.database.TeacherAssignmentDAO;
import com.example.studentprogressanalyzer.models.Alert;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.models.TeacherAssignment;
import com.example.studentprogressanalyzer.utils.AlertGenerator;
import java.util.ArrayList;

public class TeacherAlertsActivity extends AppCompatActivity {
    
    private RecyclerView alertsRecyclerView;
    private TextView totalAlertsText, criticalCountText, highCountText, noAlertsText;
    
    private StudentDAO studentDAO;
    private TeacherAssignmentDAO assignmentDAO;
    private AlertAdapter adapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_alerts);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Activity Alerts");
        }
        
        initViews();
        loadAlerts();
    }
    
    private void initViews() {
        alertsRecyclerView = findViewById(R.id.alertsRecyclerView);
        totalAlertsText = findViewById(R.id.totalAlertsText);
        criticalCountText = findViewById(R.id.criticalCountText);
        highCountText = findViewById(R.id.highCountText);
        noAlertsText = findViewById(R.id.noAlertsText);
        
        studentDAO = new StudentDAO(this);
        assignmentDAO = new TeacherAssignmentDAO(this);
        
        alertsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    }
    
    private void loadAlerts() {
        String year = getIntent().getStringExtra("year");
        String division = getIntent().getStringExtra("division");
        String batch = getIntent().getStringExtra("batch");
        int teacherId = getIntent().getIntExtra("teacherId", 0);
        
        ArrayList<TeacherAssignment> assignments = assignmentDAO.getTeacherAssignments(teacherId);
        ArrayList<TeacherAssignment> filteredAssignments = filterAssignments(assignments, year, division, batch);
        ArrayList<Student> students = getFilteredStudents(filteredAssignments);
        
        ArrayList<Alert> alerts = AlertGenerator.generateAlerts(students);
        
        if (alerts.isEmpty()) {
            noAlertsText.setVisibility(android.view.View.VISIBLE);
            alertsRecyclerView.setVisibility(android.view.View.GONE);
        } else {
            noAlertsText.setVisibility(android.view.View.GONE);
            alertsRecyclerView.setVisibility(android.view.View.VISIBLE);
            
            adapter = new AlertAdapter(alerts);
            alertsRecyclerView.setAdapter(adapter);
        }
        
        totalAlertsText.setText(String.valueOf(alerts.size()));
        
        int criticalCount = 0;
        int highCount = 0;
        for (Alert alert : alerts) {
            if (alert.getSeverity() == Alert.Severity.CRITICAL) criticalCount++;
            if (alert.getSeverity() == Alert.Severity.HIGH) highCount++;
        }
        
        criticalCountText.setText(String.valueOf(criticalCount));
        highCountText.setText(String.valueOf(highCount));
    }
    
    private ArrayList<TeacherAssignment> filterAssignments(ArrayList<TeacherAssignment> assignments, 
                                                           String year, String division, String batch) {
        ArrayList<TeacherAssignment> filtered = new ArrayList<>();
        for (TeacherAssignment assignment : assignments) {
            boolean matches = true;
            if (year != null && !year.equals("ALL") && !assignment.getAcademicYear().equals(year)) matches = false;
            if (division != null && !division.equals("ALL") && !assignment.getDivision().equals(division)) matches = false;
            if (batch != null && !batch.equals("ALL") && !assignment.getBatch().equals(batch)) matches = false;
            if (matches) filtered.add(assignment);
        }
        return filtered;
    }
    
    private ArrayList<Student> getFilteredStudents(ArrayList<TeacherAssignment> assignments) {
        ArrayList<Student> students = new ArrayList<>();
        for (TeacherAssignment assignment : assignments) {
            ArrayList<Student> assignmentStudents = studentDAO.getStudentsByYearDivisionBatch(
                assignment.getAcademicYear(), 
                assignment.getDivision(), 
                assignment.getBatch()
            );
            for (Student s : assignmentStudents) {
                if (!students.contains(s)) students.add(s);
            }
        }
        return students;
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
