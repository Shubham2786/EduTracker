package com.example.studentprogressanalyzer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.adapters.TimelineAdapter;
import com.example.studentprogressanalyzer.models.TimelineEvent;
import com.example.studentprogressanalyzer.utils.TimelineService;
import java.util.ArrayList;

public class StudentTimelineFragment extends Fragment {
    private RecyclerView timelineRecyclerView;
    private TimelineAdapter timelineAdapter;
    private TimelineService timelineService;
    private int studentId;

    public static StudentTimelineFragment newInstance(int studentId) {
        StudentTimelineFragment fragment = new StudentTimelineFragment();
        Bundle args = new Bundle();
        args.putInt("studentId", studentId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_student_timeline, container, false);
        
        if (getArguments() != null) {
            studentId = getArguments().getInt("studentId");
        }
        
        timelineService = new TimelineService(getContext());
        timelineRecyclerView = view.findViewById(R.id.timelineRecyclerView);
        
        setupRecyclerView();
        loadTimeline();
        
        return view;
    }

    private void setupRecyclerView() {
        timelineRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        timelineAdapter = new TimelineAdapter(new ArrayList<>());
        timelineRecyclerView.setAdapter(timelineAdapter);
    }

    private void loadTimeline() {
        ArrayList<TimelineEvent> timeline = timelineService.getStudentTimeline(studentId);
        timelineAdapter.updateTimeline(timeline);
    }
}