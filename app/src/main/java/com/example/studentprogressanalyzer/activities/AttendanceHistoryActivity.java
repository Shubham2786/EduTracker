package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.database.AttendanceDAO;
import com.example.studentprogressanalyzer.models.AttendanceRecord;
import com.example.studentprogressanalyzer.adapters.AttendanceHistoryAdapter;
import java.util.ArrayList;

public class AttendanceHistoryActivity extends AppCompatActivity {
    
    private RecyclerView recyclerView;
    private TextView emptyView;
    private AttendanceHistoryAdapter adapter;
    private AttendanceDAO attendanceDAO;
    private int studentId;
    private String studentName;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_history);
        
        try {
            studentId = getIntent().getIntExtra("studentId", -1);
            studentName = getIntent().getStringExtra("studentName");
            
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle(studentName + " - Attendance");
            }
            
            recyclerView = findViewById(R.id.attendanceHistoryRecycler);
            emptyView = findViewById(R.id.emptyView);
            
            attendanceDAO = new AttendanceDAO(this);
            
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            loadAttendanceHistory();
        } catch (Exception e) {
            e.printStackTrace();
            if (emptyView != null) {
                emptyView.setText("Error loading attendance: " + e.getMessage());
                emptyView.setVisibility(android.view.View.VISIBLE);
            }
        }
    }
    
    private void loadAttendanceHistory() {
        try {
            ArrayList<AttendanceRecord> records = attendanceDAO.getStudentAttendance(studentId);
            
            if (records == null || records.isEmpty()) {
                emptyView.setVisibility(android.view.View.VISIBLE);
                recyclerView.setVisibility(android.view.View.GONE);
            } else {
                emptyView.setVisibility(android.view.View.GONE);
                recyclerView.setVisibility(android.view.View.VISIBLE);
                adapter = new AttendanceHistoryAdapter(this, records);
                recyclerView.setAdapter(adapter);
            }
        } catch (Exception e) {
            e.printStackTrace();
            emptyView.setText("Error: " + e.getMessage());
            emptyView.setVisibility(android.view.View.VISIBLE);
            recyclerView.setVisibility(android.view.View.GONE);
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
