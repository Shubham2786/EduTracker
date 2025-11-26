package com.example.studentprogressanalyzer.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.database.AttendanceDAO;
import com.example.studentprogressanalyzer.models.AttendanceRecord;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Map;

public class AttendanceCalendarFragment extends Fragment {
    private CalendarView calendarView;
    private TextView attendanceInfo;
    private AttendanceDAO attendanceDAO;
    private int studentId;

    public static AttendanceCalendarFragment newInstance(int studentId) {
        AttendanceCalendarFragment fragment = new AttendanceCalendarFragment();
        Bundle args = new Bundle();
        args.putInt("studentId", studentId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_attendance_calendar, container, false);
        
        if (getArguments() != null) {
            studentId = getArguments().getInt("studentId");
        }
        
        attendanceDAO = new AttendanceDAO(getContext());
        calendarView = view.findViewById(R.id.attendanceCalendar);
        attendanceInfo = view.findViewById(R.id.attendanceInfo);
        
        setupCalendar();
        
        return view;
    }

    private void setupCalendar() {
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            showAttendanceForDate(selectedDate);
        });
        
        // Show current month attendance
        Calendar calendar = Calendar.getInstance();
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(calendar.getTime());
        loadMonthlyAttendance(currentMonth);
    }

    private void loadMonthlyAttendance(String yearMonth) {
        Map<String, AttendanceRecord.Status> attendanceMap = attendanceDAO.getMonthlyAttendance(studentId, yearMonth);
        
        // Calculate monthly stats
        int totalDays = attendanceMap.size();
        int presentDays = 0;
        int absentDays = 0;
        int lateDays = 0;
        
        for (AttendanceRecord.Status status : attendanceMap.values()) {
            switch (status) {
                case PRESENT:
                    presentDays++;
                    break;
                case ABSENT:
                    absentDays++;
                    break;
                case LATE:
                    lateDays++;
                    break;
            }
        }
        
        double attendancePercentage = totalDays > 0 ? (presentDays * 100.0) / totalDays : 0;
        
        String info = String.format(Locale.getDefault(),
                "Monthly Summary:\nPresent: %d days\nAbsent: %d days\nLate: %d days\nAttendance: %.1f%%",
                presentDays, absentDays, lateDays, attendancePercentage);
        
        attendanceInfo.setText(info);
    }

    private void showAttendanceForDate(String date) {
        // This would show attendance details for the selected date
        // Implementation depends on your UI requirements
        attendanceInfo.setText("Selected date: " + date);
    }
}