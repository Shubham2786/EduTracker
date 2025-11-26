package com.example.studentprogressanalyzer.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.database.RiskAlertDAO;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.models.RiskAlert;
import com.example.studentprogressanalyzer.utils.RiskAssessmentService;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import java.util.ArrayList;

public class DashboardFragment extends Fragment {

    private TextView totalStudentsText, avgScoreText, topPerformerText;
    private TextView passingRateText, attendanceText, alertsCountText;
    private PieChart gradeDistributionChart;
    private StudentDAO studentDAO;
    private RiskAlertDAO alertDAO;
    private RiskAssessmentService riskService;
    private ArrayList<Student> studentList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        studentDAO = new StudentDAO(getContext());
        alertDAO = new RiskAlertDAO(getContext());
        riskService = new RiskAssessmentService(getContext());

        totalStudentsText = view.findViewById(R.id.totalStudents);
        avgScoreText = view.findViewById(R.id.avgScore);
        topPerformerText = view.findViewById(R.id.topPerformer);
        passingRateText = view.findViewById(R.id.passingRate);
        attendanceText = view.findViewById(R.id.avgAttendance);
        alertsCountText = view.findViewById(R.id.alertsCount);
        gradeDistributionChart = view.findViewById(R.id.gradeDistributionChart);

        loadData();

        return view;
    }

    private void loadData() {
        studentList = studentDAO.getAllStudents();
        
        if (studentList != null && !studentList.isEmpty()) {
            // Run risk assessment
            riskService.assessAllStudents(studentList);
            calculateStatistics();
            setupGradeDistributionChart();
            updateAlertsCount();
        } else {
            showEmptyState();
        }
    }

    private void calculateStatistics() {
        totalStudentsText.setText(String.valueOf(studentList.size()));

        double totalAvg = 0;
        int studentsWithScores = 0;
        for (Student student : studentList) {
            if (student.getTotalTests() > 0) {
                totalAvg += student.getAverageScore();
                studentsWithScores++;
            }
        }

        if (studentsWithScores > 0) {
            double classAvg = totalAvg / studentsWithScores;
            avgScoreText.setText(String.format("%.1f%%", classAvg));
        } else {
            avgScoreText.setText("N/A");
        }

        Student topStudent = null;
        for (Student student : studentList) {
            if (student.getTotalTests() > 0) {
                if (topStudent == null || student.getAverageScore() > topStudent.getAverageScore()) {
                    topStudent = student;
                }
            }
        }

        if (topStudent != null) {
            topPerformerText.setText(topStudent.getName());
        } else {
            topPerformerText.setText("N/A");
        }

        int passingCount = 0;
        for (Student student : studentList) {
            if (student.getTotalTests() > 0 && student.getAverageScore() >= 60) {
                passingCount++;
            }
        }

        if (studentsWithScores > 0) {
            double passingRate = (passingCount * 100.0) / studentsWithScores;
            passingRateText.setText(String.format("%.0f%%", passingRate));
        } else {
            passingRateText.setText("N/A");
        }

        int totalAttendance = 0;
        for (Student student : studentList) {
            totalAttendance += student.getAttendance();
        }
        double avgAttendance = totalAttendance / (double) studentList.size();
        attendanceText.setText(String.format("%.0f%%", avgAttendance));
    }
    
    private void updateAlertsCount() {
        if (alertsCountText != null) {
            ArrayList<RiskAlert> activeAlerts = alertDAO.getAllActiveAlerts();
            alertsCountText.setText(String.valueOf(activeAlerts.size()));
            
            if (activeAlerts.size() > 0) {
                alertsCountText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else {
                alertsCountText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            }
        }
    }

    private void setupGradeDistributionChart() {
        int[] gradeCounts = new int[6];

        for (Student student : studentList) {
            if (student.getTotalTests() > 0) {
                String grade = student.getGrade();
                switch (grade) {
                    case "A+": gradeCounts[0]++; break;
                    case "A": gradeCounts[1]++; break;
                    case "B": gradeCounts[2]++; break;
                    case "C": gradeCounts[3]++; break;
                    case "D": gradeCounts[4]++; break;
                    case "F": gradeCounts[5]++; break;
                }
            }
        }

        ArrayList<PieEntry> entries = new ArrayList<>();
        String[] gradeLabels = {"A+", "A", "B", "C", "D", "F"};

        boolean hasData = false;
        for (int i = 0; i < gradeCounts.length; i++) {
            if (gradeCounts[i] > 0) {
                entries.add(new PieEntry(gradeCounts[i], gradeLabels[i]));
                hasData = true;
            }
        }

        if (!hasData) {
            gradeDistributionChart.setVisibility(View.GONE);
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "Grade Distribution");

        ArrayList<Integer> colors = new ArrayList<>();
        colors.add(Color.rgb(76, 175, 80));
        colors.add(Color.rgb(139, 195, 74));
        colors.add(Color.rgb(33, 150, 243));
        colors.add(Color.rgb(255, 152, 0));
        colors.add(Color.rgb(255, 87, 34));
        colors.add(Color.rgb(244, 67, 54));

        dataSet.setColors(colors);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData pieData = new PieData(dataSet);
        gradeDistributionChart.setData(pieData);
        gradeDistributionChart.getDescription().setEnabled(false);
        gradeDistributionChart.setDrawHoleEnabled(true);
        gradeDistributionChart.setHoleColor(Color.WHITE);
        gradeDistributionChart.setTransparentCircleRadius(61f);
        gradeDistributionChart.animateY(1000);
        gradeDistributionChart.invalidate();
    }

    private void showEmptyState() {
        totalStudentsText.setText("0");
        avgScoreText.setText("N/A");
        topPerformerText.setText("N/A");
        passingRateText.setText("N/A");
        attendanceText.setText("N/A");
        gradeDistributionChart.setVisibility(View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }
}