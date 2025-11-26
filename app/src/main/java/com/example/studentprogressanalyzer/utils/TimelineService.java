package com.example.studentprogressanalyzer.utils;

import android.content.Context;
import com.example.studentprogressanalyzer.database.AttendanceDAO;
import com.example.studentprogressanalyzer.database.RiskAlertDAO;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.database.TeacherNoteDAO;
import com.example.studentprogressanalyzer.models.AttendanceRecord;
import com.example.studentprogressanalyzer.models.RiskAlert;
import com.example.studentprogressanalyzer.models.Score;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.models.TeacherNote;
import com.example.studentprogressanalyzer.models.TimelineEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

public class TimelineService {
    private Context context;
    private StudentDAO studentDAO;
    private AttendanceDAO attendanceDAO;
    private TeacherNoteDAO noteDAO;
    private RiskAlertDAO alertDAO;

    public TimelineService(Context context) {
        this.context = context;
        this.studentDAO = new StudentDAO(context);
        this.attendanceDAO = new AttendanceDAO(context);
        this.noteDAO = new TeacherNoteDAO(context);
        this.alertDAO = new RiskAlertDAO(context);
    }

    public ArrayList<TimelineEvent> getStudentTimeline(int studentId) {
        ArrayList<TimelineEvent> timeline = new ArrayList<>();
        
        // Get student data
        Student student = studentDAO.getStudentById(studentId);
        if (student == null) return timeline;

        // Add test scores
        ArrayList<Integer> scores = student.getScores();
        ArrayList<String> testDates = student.getTestDates();
        ArrayList<String> testNames = student.getTestNames();
        
        for (int i = 0; i < scores.size(); i++) {
            Score score = new Score(studentId, "General", scores.get(i), testDates.get(i), testNames.get(i));
            TimelineEvent event = new TimelineEvent(
                studentId,
                TimelineEvent.EventType.TEST_SCORE,
                testNames.get(i),
                String.format("Scored %d%% in %s", scores.get(i), testNames.get(i)),
                testDates.get(i),
                score
            );
            timeline.add(event);
        }

        // Add attendance records
        ArrayList<AttendanceRecord> attendanceRecords = attendanceDAO.getStudentAttendance(studentId);
        for (AttendanceRecord record : attendanceRecords) {
            TimelineEvent event = new TimelineEvent(
                studentId,
                TimelineEvent.EventType.ATTENDANCE,
                "Attendance: " + record.getStatus().name(),
                record.getRemarks() != null ? record.getRemarks() : "Attendance marked as " + record.getStatus().name(),
                record.getDate(),
                record
            );
            timeline.add(event);
        }

        // Add teacher notes
        ArrayList<TeacherNote> notes = noteDAO.getStudentNotes(studentId);
        for (TeacherNote note : notes) {
            TimelineEvent event = new TimelineEvent(
                studentId,
                TimelineEvent.EventType.NOTE,
                "Teacher Note: " + note.getNoteType().name(),
                note.getContent(),
                note.getDate(),
                note
            );
            timeline.add(event);
        }

        // Add risk alerts
        ArrayList<RiskAlert> alerts = alertDAO.getStudentAlerts(studentId, true);
        for (RiskAlert alert : alerts) {
            TimelineEvent event = new TimelineEvent(
                studentId,
                TimelineEvent.EventType.ALERT,
                "Alert: " + alert.getAlertType().name(),
                alert.getMessage(),
                alert.getDate(),
                alert
            );
            timeline.add(event);
        }

        // Sort timeline by date (newest first)
        Collections.sort(timeline, new Comparator<TimelineEvent>() {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            
            @Override
            public int compare(TimelineEvent e1, TimelineEvent e2) {
                try {
                    Date date1 = sdf.parse(e1.getDate());
                    Date date2 = sdf.parse(e2.getDate());
                    return date2.compareTo(date1); // Newest first
                } catch (ParseException e) {
                    return 0;
                }
            }
        });

        return timeline;
    }
}