package com.example.studentprogressanalyzer.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.activities.DetailActivity;
import com.example.studentprogressanalyzer.adapters.HierarchyCardAdapter;
import com.example.studentprogressanalyzer.adapters.StudentAdapter;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.database.TeacherAssignmentDAO;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.models.TeacherAssignment;
import com.example.studentprogressanalyzer.utils.SessionManager;
import java.util.ArrayList;
import java.util.HashSet;

public class StudentsFragment extends Fragment {

    private TextView headerText;
    private RecyclerView contentRecyclerView;
    private TeacherAssignmentDAO assignmentDAO;
    private StudentDAO studentDAO;
    private SessionManager sessionManager;
    
    public String currentLevel = "YEAR";
    private String selectedYear = null;
    private String selectedDivision = null;
    private String selectedBatch = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_students, container, false);
        
        headerText = view.findViewById(R.id.headerText);
        contentRecyclerView = view.findViewById(R.id.contentRecyclerView);
        
        sessionManager = new SessionManager(getContext());
        assignmentDAO = new TeacherAssignmentDAO(getContext());
        studentDAO = new StudentDAO(getContext());
        
        loadYears();
        
        return view;
    }

    private void loadYears() {
        currentLevel = "YEAR";
        headerText.setText("Select Academic Year");
        
        ArrayList<TeacherAssignment> assignments = assignmentDAO.getTeacherAssignments(sessionManager.getUserId());
        HashSet<String> years = new HashSet<>();
        for (TeacherAssignment a : assignments) {
            if (a.getAcademicYear() != null && !a.getAcademicYear().isEmpty()) {
                years.add(a.getAcademicYear());
            }
        }
        
        ArrayList<String> yearList = new ArrayList<>(years);
        if (yearList.isEmpty()) {
            headerText.setText("No assignments found. Contact Admin.");
        }
        
        contentRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        contentRecyclerView.setAdapter(new HierarchyCardAdapter(yearList, item -> {
            selectedYear = item;
            loadDivisions();
        }));
    }
    
    private void loadDivisions() {
        currentLevel = "DIVISION";
        headerText.setText(selectedYear + " → Select Division");
        
        ArrayList<TeacherAssignment> assignments = assignmentDAO.getTeacherAssignments(sessionManager.getUserId());
        HashSet<String> divisions = new HashSet<>();
        for (TeacherAssignment a : assignments) {
            if (a.getAcademicYear().equals(selectedYear)) {
                divisions.add(a.getDivision());
            }
        }
        
        ArrayList<String> divisionList = new ArrayList<>(divisions);
        contentRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        contentRecyclerView.setAdapter(new HierarchyCardAdapter(divisionList, item -> {
            selectedDivision = item;
            loadBatches();
        }));
    }
    
    private void loadBatches() {
        currentLevel = "BATCH";
        headerText.setText(selectedYear + " → " + selectedDivision + " → Select Batch");
        
        ArrayList<TeacherAssignment> assignments = assignmentDAO.getTeacherAssignments(sessionManager.getUserId());
        HashSet<String> batches = new HashSet<>();
        for (TeacherAssignment a : assignments) {
            if (a.getAcademicYear().equals(selectedYear) && a.getDivision().equals(selectedDivision)) {
                batches.add(a.getBatch());
            }
        }
        
        ArrayList<String> batchList = new ArrayList<>(batches);
        contentRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        contentRecyclerView.setAdapter(new HierarchyCardAdapter(batchList, item -> {
            selectedBatch = item;
            loadStudents();
        }));
    }
    
    private void loadStudents() {
        currentLevel = "STUDENTS";
        headerText.setText(selectedYear + " → " + selectedDivision + " → Batch " + selectedBatch);
        
        ArrayList<Student> students = studentDAO.getStudentsByYearDivisionBatch(selectedYear, selectedDivision, selectedBatch);
        
        contentRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        contentRecyclerView.setAdapter(new StudentAdapter(getContext(), students));
    }
    
    public void navigateBack() {
        if (currentLevel.equals("STUDENTS")) {
            loadBatches();
        } else if (currentLevel.equals("BATCH")) {
            loadDivisions();
        } else if (currentLevel.equals("DIVISION")) {
            loadYears();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (currentLevel.equals("YEAR")) {
            loadYears();
        }
    }
}