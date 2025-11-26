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
import com.example.studentprogressanalyzer.models.Student;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.RadarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.RadarData;
import com.github.mikephil.charting.data.RadarDataSet;
import com.github.mikephil.charting.data.RadarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import java.util.ArrayList;
import java.util.HashMap;

public class AnalyticsFragment extends Fragment {

    private ArrayList<Student> studentList;
    private BarChart classComparisonChart;
    private RadarChart subjectPerformanceChart;
    private TextView emptyView;
    private StudentDAO studentDAO;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analytics, container, false);

        studentDAO = new StudentDAO(getContext());

        classComparisonChart = view.findViewById(R.id.classComparisonChart);
        subjectPerformanceChart = view.findViewById(R.id.subjectPerformanceChart);
        emptyView = view.findViewById(R.id.emptyAnalyticsView);

        loadData();

        return view;
    }

    private void loadData() {
        studentList = studentDAO.getAllStudents();

        if (studentList != null && !studentList.isEmpty()) {
            boolean hasScores = false;
            for (Student student : studentList) {
                if (student.getTotalTests() > 0) {
                    hasScores = true;
                    break;
                }
            }

            if (hasScores) {
                setupClassComparisonChart();
                setupSubjectPerformanceChart();
                emptyView.setVisibility(View.GONE);
            } else {
                showEmptyState();
            }
        } else {
            showEmptyState();
        }
    }

    private void setupClassComparisonChart() {
        HashMap<String, ArrayList<Double>> classScores = new HashMap<>();

        for (Student student : studentList) {
            if (student.getTotalTests() > 0) {
                String className = student.getClassName();
                if (!classScores.containsKey(className)) {
                    classScores.put(className, new ArrayList<>());
                }
                classScores.get(className).add(student.getAverageScore());
            }
        }

        if (classScores.isEmpty()) {
            classComparisonChart.setVisibility(View.GONE);
            return;
        }

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> classLabels = new ArrayList<>();
        int index = 0;

        for (String className : classScores.keySet()) {
            ArrayList<Double> scores = classScores.get(className);
            double avg = 0;
            for (double score : scores) {
                avg += score;
            }
            avg /= scores.size();

            entries.add(new BarEntry(index, (float) avg));
            classLabels.add(className);
            index++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Class Average Performance");
        dataSet.setColors(
                Color.rgb(33, 150, 243),
                Color.rgb(76, 175, 80),
                Color.rgb(255, 152, 0),
                Color.rgb(156, 39, 176)
        );
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        classComparisonChart.setData(barData);

        Description desc = new Description();
        desc.setText("Comparison Across Classes");
        desc.setTextSize(12f);
        classComparisonChart.setDescription(desc);

        XAxis xAxis = classComparisonChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(classLabels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);

        classComparisonChart.getAxisRight().setEnabled(false);
        classComparisonChart.getAxisLeft().setAxisMinimum(0f);
        classComparisonChart.getAxisLeft().setAxisMaximum(100f);
        classComparisonChart.animateY(1000);
        classComparisonChart.invalidate();
    }

    private void setupSubjectPerformanceChart() {
        HashMap<String, ArrayList<Double>> subjectScores = new HashMap<>();

        for (Student student : studentList) {
            if (student.getTotalTests() > 0) {
                HashMap<String, ArrayList<Integer>> studentSubjects = student.getSubjectScores();

                for (String subject : studentSubjects.keySet()) {
                    if (!subjectScores.containsKey(subject)) {
                        subjectScores.put(subject, new ArrayList<>());
                    }

                    ArrayList<Integer> scores = studentSubjects.get(subject);
                    double avg = 0;
                    for (int score : scores) {
                        avg += score;
                    }
                    avg /= scores.size();
                    subjectScores.get(subject).add(avg);
                }
            }
        }

        if (subjectScores.isEmpty()) {
            subjectPerformanceChart.setVisibility(View.GONE);
            return;
        }

        ArrayList<RadarEntry> entries = new ArrayList<>();
        ArrayList<String> subjectLabels = new ArrayList<>();

        for (String subject : subjectScores.keySet()) {
            ArrayList<Double> scores = subjectScores.get(subject);
            double avg = 0;
            for (double score : scores) {
                avg += score;
            }
            avg /= scores.size();

            entries.add(new RadarEntry((float) avg));
            subjectLabels.add(subject);
        }

        RadarDataSet dataSet = new RadarDataSet(entries, "Subject-wise Performance");
        dataSet.setColor(Color.rgb(33, 150, 243));
        dataSet.setFillColor(Color.rgb(33, 150, 243));
        dataSet.setDrawFilled(true);
        dataSet.setFillAlpha(180);
        dataSet.setLineWidth(2f);
        dataSet.setDrawHighlightCircleEnabled(true);
        dataSet.setDrawHighlightIndicators(false);

        RadarData radarData = new RadarData(dataSet);
        radarData.setValueTextSize(10f);
        radarData.setDrawValues(false);

        subjectPerformanceChart.setData(radarData);

        Description desc = new Description();
        desc.setText("Overall Subject Performance");
        desc.setTextSize(12f);
        subjectPerformanceChart.setDescription(desc);

        XAxis xAxis = subjectPerformanceChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(subjectLabels));
        xAxis.setTextSize(11f);

        subjectPerformanceChart.getYAxis().setAxisMinimum(0f);
        subjectPerformanceChart.getYAxis().setAxisMaximum(100f);
        subjectPerformanceChart.animateXY(1000, 1000);
        subjectPerformanceChart.invalidate();
    }

    private void showEmptyState() {
        classComparisonChart.setVisibility(View.GONE);
        subjectPerformanceChart.setVisibility(View.GONE);
        emptyView.setVisibility(View.VISIBLE);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }
}
