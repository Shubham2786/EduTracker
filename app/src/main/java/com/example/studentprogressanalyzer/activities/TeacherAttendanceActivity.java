package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.adapters.AttendanceMarkingAdapter;
import com.example.studentprogressanalyzer.database.AttendanceDAO;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.models.AttendanceRecord;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.models.TeacherAssignment;
import com.example.studentprogressanalyzer.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class TeacherAttendanceActivity extends AppCompatActivity {
    
    private TextView subjectText, classText, dateText, totalStudentsText;
    private RecyclerView studentsRecyclerView;
    private MaterialButton saveButton, markAllPresentButton;
    
    private StudentDAO studentDAO;
    private AttendanceDAO attendanceDAO;
    private SessionManager sessionManager;
    private TeacherAssignment assignment;
    private AttendanceMarkingAdapter adapter;
    private ArrayList<Student> students;
    private String currentDate;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_attendance);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mark Attendance");
        }
        
        initViews();
        loadStudents();
    }
    
    private void initViews() {
        subjectText = findViewById(R.id.subjectText);
        classText = findViewById(R.id.classText);
        dateText = findViewById(R.id.dateText);
        totalStudentsText = findViewById(R.id.totalStudentsText);
        studentsRecyclerView = findViewById(R.id.studentsRecyclerView);
        saveButton = findViewById(R.id.saveButton);
        markAllPresentButton = findViewById(R.id.markAllPresentButton);
        
        studentDAO = new StudentDAO(this);
        attendanceDAO = new AttendanceDAO(this);
        sessionManager = new SessionManager(this);
        
        assignment = (TeacherAssignment) getIntent().getSerializableExtra("assignment");
        if (assignment == null) {
            finish();
            return;
        }
        
        currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        subjectText.setText(assignment.getSubject());
        classText.setText(assignment.getAcademicYear() + " - " + assignment.getDivision() + " - Batch " + assignment.getBatch());
        dateText.setText(new SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.getDefault()).format(new Date()));
        
        studentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        saveButton.setOnClickListener(v -> saveAttendance());
        markAllPresentButton.setOnClickListener(v -> markAllPresent());
    }
    
    private void loadStudents() {
        students = studentDAO.getStudentsByYearDivisionBatch(
            assignment.getAcademicYear(),
            assignment.getDivision(),
            assignment.getBatch()
        );
        
        totalStudentsText.setText("Total: " + students.size());
        
        adapter = new AttendanceMarkingAdapter(students);
        studentsRecyclerView.setAdapter(adapter);
    }
    
    private void markAllPresent() {
        adapter.markAllPresent();
        Toast.makeText(this, "All marked present", Toast.LENGTH_SHORT).show();
    }
    
    private void saveAttendance() {
        ArrayList<AttendanceRecord.Status> statuses = adapter.getAttendanceStatuses();
        int savedCount = 0;
        
        for (int i = 0; i < students.size(); i++) {
            AttendanceRecord record = new AttendanceRecord();
            record.setStudentId(students.get(i).getId());
            record.setDate(currentDate);
            record.setStatus(statuses.get(i));
            record.setMarkedBy(sessionManager.getUserId());
            
            if (attendanceDAO.addAttendance(record) > 0) {
                savedCount++;
            }
        }
        
        Toast.makeText(this, "Attendance saved for " + savedCount + " students", Toast.LENGTH_SHORT).show();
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
