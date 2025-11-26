package com.example.studentprogressanalyzer.utils;

import android.content.Context;
import com.example.studentprogressanalyzer.database.AttendanceDAO;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.models.AttendanceRecord;
import com.example.studentprogressanalyzer.models.AttendanceSummary;
import com.example.studentprogressanalyzer.models.Student;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AttendanceService {
    private AttendanceDAO attendanceDAO;
    private StudentDAO studentDAO;

    public AttendanceService(Context context) {
        this.attendanceDAO = new AttendanceDAO(context);
        this.studentDAO = new StudentDAO(context);
    }

    public ArrayList<AttendanceSummary> getAttendanceSummaries() {
        ArrayList<AttendanceSummary> summaries = new ArrayList<>();
        ArrayList<Student> students = studentDAO.getAllStudents();
        
        for (Student student : students) {
            AttendanceSummary summary = calculateSummary(student);
            summaries.add(summary);
        }
        
        return summaries;
    }

    public AttendanceSummary calculateSummary(Student student) {
        AttendanceSummary summary = new AttendanceSummary(
            student.getId(),
            student.getName(),
            student.getRollNumber()
        );
        
        ArrayList<AttendanceRecord> records = attendanceDAO.getStudentAttendance(student.getId());
        
        int present = 0, absent = 0, late = 0;
        for (AttendanceRecord record : records) {
            switch (record.getStatus()) {
                case PRESENT:
                    present++;
                    break;
                case ABSENT:
                    absent++;
                    break;
                case LATE:
                    late++;
                    break;
            }
        }
        
        summary.setTotalClasses(records.size());
        summary.setPresentCount(present);
        summary.setAbsentCount(absent);
        summary.setLateCount(late);
        summary.calculatePercentage();
        summary.setTrend(calculateTrend(records));
        
        if (!records.isEmpty()) {
            summary.setLastUpdated(records.get(0).getDate());
        }
        
        return summary;
    }

    private String calculateTrend(ArrayList<AttendanceRecord> records) {
        if (records.size() < 10) return "CONSTANT";
        
        // Compare last 5 vs previous 5
        int recentPresent = 0, previousPresent = 0;
        
        for (int i = 0; i < Math.min(5, records.size()); i++) {
            if (records.get(i).getStatus() == AttendanceRecord.Status.PRESENT) {
                recentPresent++;
            }
        }
        
        for (int i = 5; i < Math.min(10, records.size()); i++) {
            if (records.get(i).getStatus() == AttendanceRecord.Status.PRESENT) {
                previousPresent++;
            }
        }
        
        if (recentPresent > previousPresent + 1) return "IMPROVING";
        if (recentPresent < previousPresent - 1) return "DROPPING";
        return "CONSTANT";
    }

    public String getTodayDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }
}