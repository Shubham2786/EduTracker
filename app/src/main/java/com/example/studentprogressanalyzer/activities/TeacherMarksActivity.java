package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.adapters.MarksEntryAdapter;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.database.TeacherAssignmentDAO;
import com.example.studentprogressanalyzer.models.Score;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.models.TeacherAssignment;
import com.example.studentprogressanalyzer.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class TeacherMarksActivity extends AppCompatActivity {
    
    private Spinner subjectSpinner, yearSpinner, divisionSpinner, batchSpinner;
    private TextInputEditText testNameEdit, maxMarksEdit;
    private RecyclerView studentsRecyclerView;
    private MaterialButton saveButton;
    
    private StudentDAO studentDAO;
    private TeacherAssignmentDAO assignmentDAO;
    private SessionManager sessionManager;
    private MarksEntryAdapter adapter;
    private ArrayList<TeacherAssignment> assignments;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_marks);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Marks Entry");
        }
        
        initViews();
        loadAssignments();
    }
    
    private void initViews() {
        subjectSpinner = findViewById(R.id.subjectSpinner);
        yearSpinner = findViewById(R.id.yearSpinner);
        divisionSpinner = findViewById(R.id.divisionSpinner);
        batchSpinner = findViewById(R.id.batchSpinner);
        testNameEdit = findViewById(R.id.testNameEdit);
        maxMarksEdit = findViewById(R.id.maxMarksEdit);
        studentsRecyclerView = findViewById(R.id.studentsRecyclerView);
        saveButton = findViewById(R.id.saveButton);
        
        studentDAO = new StudentDAO(this);
        assignmentDAO = new TeacherAssignmentDAO(this);
        sessionManager = new SessionManager(this);
        
        studentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        saveButton.setOnClickListener(v -> saveMarks());
    }
    
    private void loadAssignments() {
        assignments = assignmentDAO.getTeacherAssignments(sessionManager.getUserId());
        
        ArrayList<String> subjects = new ArrayList<>();
        ArrayList<String> years = new ArrayList<>();
        ArrayList<String> divisions = new ArrayList<>();
        ArrayList<String> batches = new ArrayList<>();
        
        for (TeacherAssignment assignment : assignments) {
            if (!subjects.contains(assignment.getSubject())) {
                subjects.add(assignment.getSubject());
            }
            if (!years.contains(assignment.getAcademicYear())) {
                years.add(assignment.getAcademicYear());
            }
            if (!divisions.contains(assignment.getDivision())) {
                divisions.add(assignment.getDivision());
            }
            if (!batches.contains(assignment.getBatch())) {
                batches.add(assignment.getBatch());
            }
        }
        
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subjects);
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        subjectSpinner.setAdapter(subjectAdapter);
        
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        yearSpinner.setAdapter(yearAdapter);
        
        ArrayAdapter<String> divisionAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, divisions);
        divisionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        divisionSpinner.setAdapter(divisionAdapter);
        
        ArrayAdapter<String> batchAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, batches);
        batchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        batchSpinner.setAdapter(batchAdapter);
        
        loadStudents();
    }
    
    private void loadStudents() {
        if (yearSpinner.getSelectedItem() == null || divisionSpinner.getSelectedItem() == null || batchSpinner.getSelectedItem() == null) {
            return;
        }
        
        String year = yearSpinner.getSelectedItem().toString();
        String division = divisionSpinner.getSelectedItem().toString();
        String batch = batchSpinner.getSelectedItem().toString();
        
        ArrayList<Student> students = studentDAO.getStudentsByYearDivisionBatch(year, division, batch);
        adapter = new MarksEntryAdapter(students);
        studentsRecyclerView.setAdapter(adapter);
    }
    
    private void saveMarks() {
        String testName = testNameEdit.getText().toString().trim();
        String maxMarksStr = maxMarksEdit.getText().toString().trim();
        String subject = subjectSpinner.getSelectedItem().toString();
        
        if (testName.isEmpty() || maxMarksStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        
        ArrayList<Integer> marks = adapter.getMarks();
        ArrayList<Student> students = adapter.getStudents();
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        int savedCount = 0;
        for (int i = 0; i < students.size(); i++) {
            if (marks.get(i) >= 0) {
                Score score = new Score();
                score.setStudentId(students.get(i).getId());
                score.setSubject(subject);
                score.setTestName(testName);
                score.setScore(marks.get(i));
                score.setDate(date);
                
                if (studentDAO.addScore(score) > 0) {
                    savedCount++;
                }
            }
        }
        
        Toast.makeText(this, "Marks saved for " + savedCount + " students", Toast.LENGTH_SHORT).show();
        finish();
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
