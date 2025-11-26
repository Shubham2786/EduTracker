package com.example.studentprogressanalyzer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.adapters.AttendanceSummaryAdapter;
import com.example.studentprogressanalyzer.models.AttendanceSummary;
import com.example.studentprogressanalyzer.utils.AttendanceService;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;

public class AttendanceDashboardActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private AttendanceSummaryAdapter adapter;
    private EditText searchEdit;
    private FloatingActionButton fabMark;
    private AttendanceService attendanceService;
    private ArrayList<AttendanceSummary> allSummaries;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_dashboard);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Attendance Dashboard");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        loadData();
        setupSearch();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.attendanceRecyclerView);
        searchEdit = findViewById(R.id.searchEdit);
        fabMark = findViewById(R.id.fabMarkAttendance);
        
        attendanceService = new AttendanceService(this);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        fabMark.setOnClickListener(v -> {
            startActivity(new Intent(this, MarkAttendanceActivity.class));
        });
    }

    private void loadData() {
        allSummaries = attendanceService.getAttendanceSummaries();
        adapter = new AttendanceSummaryAdapter(this, allSummaries);
        recyclerView.setAdapter(adapter);
    }

    private void setupSearch() {
        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterList(String query) {
        ArrayList<AttendanceSummary> filtered = new ArrayList<>();
        for (AttendanceSummary summary : allSummaries) {
            if (summary.getStudentName().toLowerCase().contains(query.toLowerCase()) ||
                summary.getRollNumber().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(summary);
            }
        }
        adapter.updateList(filtered);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}