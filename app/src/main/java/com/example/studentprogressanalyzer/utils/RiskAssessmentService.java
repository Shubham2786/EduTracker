package com.example.studentprogressanalyzer.utils;

import android.content.Context;
import com.example.studentprogressanalyzer.database.AttendanceDAO;
import com.example.studentprogressanalyzer.database.RiskAlertDAO;
import com.example.studentprogressanalyzer.models.RiskAlert;
import com.example.studentprogressanalyzer.models.Student;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RiskAssessmentService {
    private Context context;
    private RiskAlertDAO riskAlertDAO;
    private AttendanceDAO attendanceDAO;

    public RiskAssessmentService(Context context) {
        this.context = context;
        this.riskAlertDAO = new RiskAlertDAO(context);
        this.attendanceDAO = new AttendanceDAO(context);
    }

    public void assessStudent(Student student) {
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        // Check attendance risk
        if (student.hasLowAttendance()) {
            RiskAlert.Severity severity = student.getAttendance() < 60 ? 
                RiskAlert.Severity.HIGH : RiskAlert.Severity.MEDIUM;
            
            RiskAlert alert = new RiskAlert(
                student.getId(),
                RiskAlert.AlertType.LOW_ATTENDANCE,
                severity,
                String.format("Attendance is %d%% - Below acceptable threshold", student.getAttendance()),
                currentDate
            );
            riskAlertDAO.addAlert(alert);
        }

        // Check performance risk
        if (student.hasDecliningPerformance()) {
            RiskAlert alert = new RiskAlert(
                student.getId(),
                RiskAlert.AlertType.DECLINING_PERFORMANCE,
                RiskAlert.Severity.MEDIUM,
                "Performance trend is declining - Intervention recommended",
                currentDate
            );
            riskAlertDAO.addAlert(alert);
        }

        // Check grade risk
        if (student.getAverageScore() < 60) {
            RiskAlert.Severity severity = student.getAverageScore() < 50 ? 
                RiskAlert.Severity.HIGH : RiskAlert.Severity.MEDIUM;
            
            RiskAlert alert = new RiskAlert(
                student.getId(),
                RiskAlert.AlertType.POOR_GRADE,
                severity,
                String.format("Average score is %.1f%% - Below passing grade", student.getAverageScore()),
                currentDate
            );
            riskAlertDAO.addAlert(alert);
        }
    }

    public void assessAllStudents(java.util.ArrayList<Student> students) {
        for (Student student : students) {
            assessStudent(student);
        }
    }
}