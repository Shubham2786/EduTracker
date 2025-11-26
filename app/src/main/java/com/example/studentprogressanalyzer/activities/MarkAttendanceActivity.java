package com.example.studentprogressanalyzer.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.database.AttendanceDAO;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.models.AttendanceRecord;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MarkAttendanceActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private Button markAllPresentBtn, markAllAbsentBtn, saveBtn;
    private StudentDAO studentDAO;
    private AttendanceDAO attendanceDAO;
    private SessionManager sessionManager;
    private ArrayList<Student> students;
    private String currentDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mark_attendance);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Mark Attendance");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        loadStudents();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.studentsRecyclerView);
        markAllPresentBtn = findViewById(R.id.markAllPresentBtn);
        markAllAbsentBtn = findViewById(R.id.markAllAbsentBtn);
        saveBtn = findViewById(R.id.saveAttendanceBtn);

        studentDAO = new StudentDAO(this);
        attendanceDAO = new AttendanceDAO(this);
        sessionManager = new SessionManager(this);
        
        currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadStudents() {
        students = studentDAO.getAllStudents();
        if (students.isEmpty()) {
            Toast.makeText(this, "No students found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}