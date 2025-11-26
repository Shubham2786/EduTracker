package com.example.studentprogressanalyzer.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.adapters.StudentAdapter;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.utils.RiskAssessmentService;
import com.example.studentprogressanalyzer.utils.RoleManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class StudentsFragment extends Fragment {

    private ArrayList<Student> studentList;
    private ArrayList<Student> filteredList;
    private RecyclerView recyclerView;
    private StudentAdapter adapter;
    private EditText searchBar;
    private ChipGroup filterChipGroup;
    private TextView emptyView;
    private Spinner yearSpinner, divisionSpinner, batchSpinner;
    private StudentDAO studentDAO;
    private RiskAssessmentService riskAssessmentService;
    private RoleManager roleManager;
    private String selectedYear = "All";
    private String selectedDivision = "All";
    private String selectedBatch = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_students, container, false);

        studentDAO = new StudentDAO(getContext());
        riskAssessmentService = new RiskAssessmentService(getContext());
        roleManager = new RoleManager(getContext());

        recyclerView = view.findViewById(R.id.studentsRecyclerView);
        searchBar = view.findViewById(R.id.searchBar);
        filterChipGroup = view.findViewById(R.id.filterChipGroup);
        emptyView = view.findViewById(R.id.emptyView);
        yearSpinner = view.findViewById(R.id.yearSpinner);
        divisionSpinner = view.findViewById(R.id.divisionSpinner);
        batchSpinner = view.findViewById(R.id.batchSpinner);

        loadStudents();
        setupRecyclerView();
        setupSearchBar();
        setupFilters();
        setupHierarchicalFilters();

        return view;
    }

    private void loadStudents() {
        studentList = studentDAO.getAllStudents();
        
        // Run risk assessment on all students
        if (studentList != null && !studentList.isEmpty()) {
            riskAssessmentService.assessAllStudents(studentList);
        }
        
        filteredList = new ArrayList<>(studentList);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new StudentAdapter(getContext(), filteredList);
        recyclerView.setAdapter(adapter);

        updateEmptyView();
    }

    private void setupSearchBar() {
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterStudents(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilters() {
        filterChipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == View.NO_ID) {
                filteredList.clear();
                filteredList.addAll(studentList);
            } else {
                Chip chip = getView().findViewById(checkedId);
                if (chip != null) {
                    String filter = chip.getText().toString();
                    if (filter.equals("All")) {
                        filteredList.clear();
                        filteredList.addAll(studentList);
                    } else if (filter.equals("At Risk") && roleManager.canViewAllClasses()) {
                        applyRiskFilter();
                    } else if (filter.equals("Low Attendance") && roleManager.canViewAllClasses()) {
                        applyAttendanceFilter();
                    } else {
                        applyGradeFilter(filter);
                    }
                }
            }
            adapter.updateList(filteredList);
            updateEmptyView();
        });
    }

    private void filterStudents(String query) {
        filteredList.clear();

        if (query.isEmpty()) {
            filteredList.addAll(studentList);
        } else {
            for (Student student : studentList) {
                if (student.getName().toLowerCase().contains(query.toLowerCase()) ||
                        student.getRollNumber().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(student);
                }
            }
        }

        adapter.updateList(filteredList);
        updateEmptyView();
    }

    private void applyGradeFilter(String grade) {
        filteredList.clear();

        for (Student student : studentList) {
            if (student.getTotalTests() > 0 && student.getGrade().equals(grade)) {
                filteredList.add(student);
            }
        }
    }
    
    private void applyRiskFilter() {
        filteredList.clear();
        
        for (Student student : studentList) {
            if (student.isAtRisk()) {
                filteredList.add(student);
            }
        }
    }
    
    private void applyAttendanceFilter() {
        filteredList.clear();
        
        for (Student student : studentList) {
            if (student.hasLowAttendance()) {
                filteredList.add(student);
            }
        }
    }

    private void setupHierarchicalFilters() {
        populateYearSpinner();
        
        yearSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedYear = parent.getItemAtPosition(position).toString();
                populateDivisionSpinner();
                applyHierarchicalFilter();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        
        divisionSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedDivision = parent.getItemAtPosition(position).toString();
                populateBatchSpinner();
                applyHierarchicalFilter();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        
        batchSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedBatch = parent.getItemAtPosition(position).toString();
                applyHierarchicalFilter();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    
    private void populateYearSpinner() {
        Set<String> years = new HashSet<>();
        years.add("All");
        for (Student student : studentList) {
            if (student.getAcademicYear() != null) {
                years.add(student.getAcademicYear());
            }
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, new ArrayList<>(years));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        yearSpinner.setAdapter(adapter);
    }
    
    private void populateDivisionSpinner() {
        Set<String> divisions = new HashSet<>();
        divisions.add("All");
        for (Student student : studentList) {
            if (selectedYear.equals("All") || selectedYear.equals(student.getAcademicYear())) {
                if (student.getDivision() != null) {
                    divisions.add(student.getDivision());
                }
            }
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, new ArrayList<>(divisions));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        divisionSpinner.setAdapter(adapter);
    }
    
    private void populateBatchSpinner() {
        Set<String> batches = new HashSet<>();
        batches.add("All");
        for (Student student : studentList) {
            if ((selectedYear.equals("All") || selectedYear.equals(student.getAcademicYear())) &&
                (selectedDivision.equals("All") || selectedDivision.equals(student.getDivision()))) {
                if (student.getBatch() != null) {
                    batches.add(student.getBatch());
                }
            }
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, new ArrayList<>(batches));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        batchSpinner.setAdapter(adapter);
    }
    
    private void applyHierarchicalFilter() {
        filteredList.clear();
        for (Student student : studentList) {
            boolean matches = true;
            
            if (!selectedYear.equals("All") && !selectedYear.equals(student.getAcademicYear())) {
                matches = false;
            }
            if (!selectedDivision.equals("All") && !selectedDivision.equals(student.getDivision())) {
                matches = false;
            }
            if (!selectedBatch.equals("All") && !selectedBatch.equals(student.getBatch())) {
                matches = false;
            }
            
            if (matches) {
                filteredList.add(student);
            }
        }
        adapter.updateList(filteredList);
        updateEmptyView();
    }
    
    private void updateEmptyView() {
        if (filteredList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStudents();
        adapter.updateList(filteredList);
        updateEmptyView();
    }
}