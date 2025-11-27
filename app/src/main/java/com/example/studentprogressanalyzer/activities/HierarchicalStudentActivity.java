package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.adapters.HierarchyCardAdapter;
import com.example.studentprogressanalyzer.adapters.StudentAdapter;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.database.TeacherAssignmentDAO;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.models.TeacherAssignment;
import com.example.studentprogressanalyzer.utils.SessionManager;
import java.util.ArrayList;
import java.util.HashSet;

public class HierarchicalStudentActivity extends AppCompatActivity {
    
    private TextView breadcrumbText;
    private RecyclerView contentRecyclerView;
    private TeacherAssignmentDAO assignmentDAO;
    private StudentDAO studentDAO;
    private SessionManager sessionManager;
    
    private String currentLevel = "YEAR";
    private String selectedYear = null;
    private String selectedDivision = null;
    private String selectedBatch = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hierarchical_student);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Students");
        }
        
        breadcrumbText = findViewById(R.id.breadcrumbText);
        contentRecyclerView = findViewById(R.id.contentRecyclerView);
        
        sessionManager = new SessionManager(this);
        assignmentDAO = new TeacherAssignmentDAO(this);
        studentDAO = new StudentDAO(this);
        
        loadYears();
    }
    
    private void loadYears() {
        currentLevel = "YEAR";
        breadcrumbText.setText("Select Academic Year");
        
        ArrayList<TeacherAssignment> assignments = assignmentDAO.getTeacherAssignments(sessionManager.getUserId());
        HashSet<String> years = new HashSet<>();
        for (TeacherAssignment a : assignments) {
            years.add(a.getAcademicYear());
        }
        
        ArrayList<String> yearList = new ArrayList<>(years);
        contentRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        contentRecyclerView.setAdapter(new HierarchyCardAdapter(yearList, item -> {
            selectedYear = item;
            loadDivisions();
        }));
    }
    
    private void loadDivisions() {
        currentLevel = "DIVISION";
        breadcrumbText.setText(selectedYear + " → Select Division");
        
        ArrayList<TeacherAssignment> assignments = assignmentDAO.getTeacherAssignments(sessionManager.getUserId());
        HashSet<String> divisions = new HashSet<>();
        for (TeacherAssignment a : assignments) {
            if (a.getAcademicYear().equals(selectedYear)) {
                divisions.add(a.getDivision());
            }
        }
        
        ArrayList<String> divisionList = new ArrayList<>(divisions);
        contentRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        contentRecyclerView.setAdapter(new HierarchyCardAdapter(divisionList, item -> {
            selectedDivision = item;
            loadBatches();
        }));
    }
    
    private void loadBatches() {
        currentLevel = "BATCH";
        breadcrumbText.setText(selectedYear + " → " + selectedDivision + " → Select Batch");
        
        ArrayList<TeacherAssignment> assignments = assignmentDAO.getTeacherAssignments(sessionManager.getUserId());
        HashSet<String> batches = new HashSet<>();
        for (TeacherAssignment a : assignments) {
            if (a.getAcademicYear().equals(selectedYear) && a.getDivision().equals(selectedDivision)) {
                batches.add(a.getBatch());
            }
        }
        
        ArrayList<String> batchList = new ArrayList<>(batches);
        contentRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        contentRecyclerView.setAdapter(new HierarchyCardAdapter(batchList, item -> {
            selectedBatch = item;
            loadStudents();
        }));
    }
    
    private void loadStudents() {
        currentLevel = "STUDENTS";
        breadcrumbText.setText(selectedYear + " → " + selectedDivision + " → Batch " + selectedBatch);
        
        ArrayList<Student> students = studentDAO.getStudentsByYearDivisionBatch(selectedYear, selectedDivision, selectedBatch);
        
        contentRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        contentRecyclerView.setAdapter(new StudentAdapter(this, students));
    }
    
    @Override
    public void onBackPressed() {
        if (currentLevel.equals("STUDENTS")) {
            loadBatches();
        } else if (currentLevel.equals("BATCH")) {
            loadDivisions();
        } else if (currentLevel.equals("DIVISION")) {
            loadYears();
        } else {
            super.onBackPressed();
        }
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
