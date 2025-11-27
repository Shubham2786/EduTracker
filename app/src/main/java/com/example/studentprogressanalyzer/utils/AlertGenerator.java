package com.example.studentprogressanalyzer.utils;

import com.example.studentprogressanalyzer.models.Alert;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.models.Score;
import java.util.ArrayList;

public class AlertGenerator {
    
    public static ArrayList<Alert> generateAlerts(ArrayList<Student> students) {
        ArrayList<Alert> alerts = new ArrayList<>();
        
        for (Student student : students) {
            // Low Attendance Alert
            if (student.getAttendance() < 75) {
                Alert.Severity severity = student.getAttendance() < 60 ? 
                    Alert.Severity.CRITICAL : Alert.Severity.HIGH;
                alerts.add(new Alert(
                    student.getId(),
                    student.getName(),
                    Alert.AlertType.LOW_ATTENDANCE,
                    severity,
                    "Attendance: " + student.getAttendance() + "% (Below 75%)"
                ));
            }
            
            // Failing Subject Alert
            double avgScore = student.getAverageScore();
            if (avgScore < 40) {
                Alert.Severity severity = avgScore < 30 ? 
                    Alert.Severity.CRITICAL : Alert.Severity.HIGH;
                alerts.add(new Alert(
                    student.getId(),
                    student.getName(),
                    Alert.AlertType.FAILING_SUBJECT,
                    severity,
                    "Average Score: " + String.format("%.1f", avgScore) + "% (Below 40%)"
                ));
            }
            
            // Performance Drop Alert
            ArrayList<Integer> scores = student.getScores();
            if (scores.size() >= 2) {
                int lastScore = scores.get(scores.size() - 1);
                int prevScore = scores.get(scores.size() - 2);
                if (lastScore < prevScore - 20) {
                    alerts.add(new Alert(
                        student.getId(),
                        student.getName(),
                        Alert.AlertType.PERFORMANCE_DROP,
                        Alert.Severity.MEDIUM,
                        "Score dropped from " + prevScore + " to " + lastScore
                    ));
                }
            }
            
            // At Risk Alert (Combined)
            if (student.getAttendance() < 75 && avgScore < 50) {
                alerts.add(new Alert(
                    student.getId(),
                    student.getName(),
                    Alert.AlertType.AT_RISK,
                    Alert.Severity.CRITICAL,
                    "Low attendance (" + student.getAttendance() + "%) and poor performance (" + 
                    String.format("%.1f", avgScore) + "%)"
                ));
            }
        }
        
        return alerts;
    }
    
    public static ArrayList<Alert> filterAlertsByType(ArrayList<Alert> alerts, Alert.AlertType type) {
        ArrayList<Alert> filtered = new ArrayList<>();
        for (Alert alert : alerts) {
            if (alert.getType() == type) {
                filtered.add(alert);
            }
        }
        return filtered;
    }
    
    public static ArrayList<Alert> filterAlertsBySeverity(ArrayList<Alert> alerts, Alert.Severity severity) {
        ArrayList<Alert> filtered = new ArrayList<>();
        for (Alert alert : alerts) {
            if (alert.getSeverity() == severity) {
                filtered.add(alert);
            }
        }
        return filtered;
    }
}
