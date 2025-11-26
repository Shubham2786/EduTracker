package com.example.studentprogressanalyzer.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.models.Student;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.RadarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.studentprogressanalyzer.utils.PDFReportGenerator;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.HashMap;

public class DetailActivity extends AppCompatActivity {

    private TextView nameText, rollText, averageText, gradeText, classText;
    private TextView attendanceText, trendText, predictionText, recommendationText;
    private TextView highestScoreText, lowestScoreText, riskStatusText;
    private LineChart lineChart;
    private BarChart barChart;
    private RadarChart radarChart;
    private MaterialButton shareButton, pdfButton, attendanceHistoryButton;
    private FloatingActionButton fabEdit;
    private Student student;
    private PDFReportGenerator pdfGenerator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Student Details");
        }

        student = (Student) getIntent().getSerializableExtra("student");

        if (student == null) {
            finish();
            return;
        }

        initializeViews();
        displayStudentInfo();
        displayStatistics();
        setupCharts();
        setupButtons();
    }

    private void initializeViews() {
        nameText = findViewById(R.id.detailName);
        rollText = findViewById(R.id.detailRoll);
        averageText = findViewById(R.id.detailAverage);
        gradeText = findViewById(R.id.detailGrade);
        classText = findViewById(R.id.detailClass);
        attendanceText = findViewById(R.id.attendanceText);
        trendText = findViewById(R.id.trendText);
        predictionText = findViewById(R.id.predictionText);
        recommendationText = findViewById(R.id.recommendationText);
        highestScoreText = findViewById(R.id.highestScore);
        lowestScoreText = findViewById(R.id.lowestScore);
        riskStatusText = findViewById(R.id.riskStatusText);
        lineChart = findViewById(R.id.lineChart);
        barChart = findViewById(R.id.barChart);
        radarChart = findViewById(R.id.radarChart);
        shareButton = findViewById(R.id.shareButton);
        pdfButton = findViewById(R.id.pdfButton);
        attendanceHistoryButton = findViewById(R.id.attendanceHistoryButton);
        fabEdit = findViewById(R.id.fabEditStudent);
        pdfGenerator = new PDFReportGenerator(this);
    }

    private void displayStudentInfo() {
        nameText.setText(student.getName());
        rollText.setText("Roll No: " + student.getRollNumber());
        classText.setText("Class: " + student.getClassName());
        averageText.setText(String.format("%.1f%%", student.getAverageScore()));
        gradeText.setText(student.getGrade());

        int gradeColor = getGradeColor(student.getGrade());
        gradeText.setTextColor(gradeColor);
    }

    private void displayStatistics() {
        attendanceText.setText(String.format("Attendance: %d%%", student.getAttendance()));

        String trend = student.getPerformanceTrend();
        trendText.setText("Trend: " + trend);

        if (trend.contains("↑")) {
            trendText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else if (trend.contains("↓")) {
            trendText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        } else {
            trendText.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
        }

        double predictedScore = student.predictNextScore();
        predictionText.setText(String.format("Predicted Next Score: %.1f%%", predictedScore));

        recommendationText.setText(student.getAIRecommendation());

        highestScoreText.setText("Highest: " + student.getHighestScore() + "%");
        lowestScoreText.setText("Lowest: " + student.getLowestScore() + "%");
        
        // Display risk status
        if (riskStatusText != null) {
            if (student.isAtRisk()) {
                riskStatusText.setText("⚠️ Risk Level: " + student.getRiskLevel());
                riskStatusText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                riskStatusText.setVisibility(View.VISIBLE);
            } else {
                riskStatusText.setVisibility(View.GONE);
            }
        }
    }

    private void setupCharts() {
        if (student.getTotalTests() > 0) {
            setupLineChart();
            setupBarChart();
        } else {
            lineChart.setVisibility(View.GONE);
            barChart.setVisibility(View.GONE);
        }

        if (!student.getSubjectScores().isEmpty()) {
            setupRadarChart();
        } else {
            radarChart.setVisibility(View.GONE);
        }
    }

    private void setupLineChart() {
        ArrayList<Entry> entries = new ArrayList<>();
        ArrayList<Integer> scores = student.getScores();

        for (int i = 0; i < scores.size(); i++) {
            entries.add(new Entry(i, scores.get(i)));
        }

        double prediction = student.predictNextScore();
        entries.add(new Entry(scores.size(), (float) prediction));

        LineDataSet dataSet = new LineDataSet(entries, "Score Trend with Prediction");
        dataSet.setColor(Color.rgb(33, 150, 243));
        dataSet.setCircleColor(Color.rgb(33, 150, 243));
        dataSet.setLineWidth(3f);
        dataSet.setCircleRadius(5f);
        dataSet.setDrawValues(true);
        dataSet.setValueTextSize(11f);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.rgb(33, 150, 243));
        dataSet.setFillAlpha(50);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);

        Description desc = new Description();
        desc.setText("Progress Over Time (Last point is predicted)");
        desc.setTextSize(12f);
        lineChart.setDescription(desc);

        ArrayList<String> labels = new ArrayList<>();
        for (int i = 0; i < scores.size(); i++) {
            labels.add("Test " + (i + 1));
        }
        labels.add("Next");

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));

        lineChart.getAxisRight().setEnabled(false);
        lineChart.getAxisLeft().setAxisMinimum(0f);
        lineChart.getAxisLeft().setAxisMaximum(100f);
        lineChart.animateX(1200);
        lineChart.invalidate();
    }

    private void setupBarChart() {
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<Integer> scores = student.getScores();

        for (int i = 0; i < scores.size(); i++) {
            entries.add(new BarEntry(i, scores.get(i)));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Individual Test Scores");

        ArrayList<Integer> colors = new ArrayList<>();
        for (int score : scores) {
            if (score >= 90) {
                colors.add(Color.rgb(76, 175, 80));
            } else if (score >= 80) {
                colors.add(Color.rgb(139, 195, 74));
            } else if (score >= 70) {
                colors.add(Color.rgb(33, 150, 243));
            } else if (score >= 60) {
                colors.add(Color.rgb(255, 152, 0));
            } else {
                colors.add(Color.rgb(244, 67, 54));
            }
        }
        dataSet.setColors(colors);
        dataSet.setValueTextSize(11f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.8f);
        barChart.setData(barData);

        Description desc = new Description();
        desc.setText("Performance by Test");
        desc.setTextSize(12f);
        barChart.setDescription(desc);

        ArrayList<String> labels = new ArrayList<>();
        for (int i = 0; i < scores.size(); i++) {
            labels.add("T" + (i + 1));
        }

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));

        barChart.getAxisRight().setEnabled(false);
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisLeft().setAxisMaximum(100f);
        barChart.setFitBars(true);
        barChart.animateY(1200);
        barChart.invalidate();
    }

    private void setupRadarChart() {
        HashMap<String, ArrayList<Integer>> subjectScores = student.getSubjectScores();

        if (subjectScores.isEmpty()) {
            radarChart.setVisibility(View.GONE);
            return;
        }

        ArrayList<RadarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (String subject : subjectScores.keySet()) {
            double avg = student.getSubjectAverage(subject);
            entries.add(new RadarEntry((float) avg));
            labels.add(subject);
        }

        RadarDataSet dataSet = new RadarDataSet(entries, "Subject Performance");
        dataSet.setColor(Color.rgb(76, 175, 80));
        dataSet.setFillColor(Color.rgb(76, 175, 80));
        dataSet.setDrawFilled(true);
        dataSet.setFillAlpha(180);
        dataSet.setLineWidth(2f);
        dataSet.setDrawHighlightCircleEnabled(true);
        dataSet.setValueTextSize(11f);

        RadarData radarData = new RadarData(dataSet);
        radarChart.setData(radarData);

        Description desc = new Description();
        desc.setText("Subject-wise Analysis");
        desc.setTextSize(12f);
        radarChart.setDescription(desc);

        XAxis xAxis = radarChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setTextSize(10f);

        radarChart.getYAxis().setAxisMinimum(0f);
        radarChart.getYAxis().setAxisMaximum(100f);
        radarChart.animateXY(1200, 1200);
        radarChart.invalidate();
    }

    private void setupButtons() {
        shareButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareReport();
            }
        });

        if (pdfButton != null) {
            pdfButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    generatePDFReport();
                }
            });
        }
        
        if (attendanceHistoryButton != null) {
            attendanceHistoryButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(DetailActivity.this, AttendanceHistoryActivity.class);
                    intent.putExtra("studentId", student.getId());
                    intent.putExtra("studentName", student.getName());
                    startActivity(intent);
                }
            });
        }
        
        fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DetailActivity.this, EditStudentActivity.class);
                intent.putExtra("student", student);
                startActivity(intent);
                finish();
            }
        });
    }

    private void shareReport() {
        String shareText = generateReport();
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Student Progress Report");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, "Share Report Via"));
    }

    private String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("📊 STUDENT PROGRESS REPORT\n");
        report.append("================================\n\n");
        report.append("Student: ").append(student.getName()).append("\n");
        report.append("Roll No: ").append(student.getRollNumber()).append("\n");
        report.append("Class: ").append(student.getClassName()).append("\n\n");
        report.append("📈 Performance Summary\n");
        report.append("--------------------------------\n");
        report.append("Average Score: ").append(String.format("%.1f%%", student.getAverageScore())).append("\n");
        report.append("Grade: ").append(student.getGrade()).append("\n");
        report.append("Highest Score: ").append(student.getHighestScore()).append("%\n");
        report.append("Lowest Score: ").append(student.getLowestScore()).append("%\n");
        report.append("Attendance: ").append(student.getAttendance()).append("%\n\n");
        report.append("📊 Analysis\n");
        report.append("--------------------------------\n");
        report.append("Trend: ").append(student.getPerformanceTrend()).append("\n");
        report.append("Predicted Next Score: ").append(String.format("%.1f%%", student.predictNextScore())).append("\n\n");
        report.append("💡 Recommendation\n");
        report.append("--------------------------------\n");
        report.append(student.getAIRecommendation()).append("\n\n");
        report.append("Generated by Student Progress Analyzer\n");

        return report.toString();
    }
    
    private void generatePDFReport() {
        String filePath = pdfGenerator.generateStudentReport(student);
        if (filePath != null) {
            Toast.makeText(this, "PDF Report saved to Downloads", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Failed to generate PDF report", Toast.LENGTH_SHORT).show();
        }
    }

    private int getGradeColor(String grade) {
        switch (grade) {
            case "A+":
            case "A":
                return getResources().getColor(android.R.color.holo_green_dark);
            case "B":
                return getResources().getColor(android.R.color.holo_blue_dark);
            case "C":
                return getResources().getColor(android.R.color.holo_orange_dark);
            default:
                return getResources().getColor(android.R.color.holo_red_dark);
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
