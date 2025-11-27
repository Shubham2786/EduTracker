package com.example.studentprogressanalyzer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.models.TeacherAssignment;
import java.util.ArrayList;

public class SubjectAssignmentAdapter extends RecyclerView.Adapter<SubjectAssignmentAdapter.ViewHolder> {
    
    private ArrayList<TeacherAssignment> assignments;
    private OnAssignmentClickListener listener;
    
    public interface OnAssignmentClickListener {
        void onAssignmentClick(TeacherAssignment assignment);
    }
    
    public SubjectAssignmentAdapter(ArrayList<TeacherAssignment> assignments, OnAssignmentClickListener listener) {
        this.assignments = assignments;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subject_assignment, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TeacherAssignment assignment = assignments.get(position);
        holder.subjectText.setText(assignment.getSubject());
        holder.classText.setText(assignment.getAcademicYear() + " - " + assignment.getDivision() + " - Batch " + assignment.getBatch());
        
        if (assignment.isCoordinator()) {
            holder.coordinatorBadge.setVisibility(View.VISIBLE);
        } else {
            holder.coordinatorBadge.setVisibility(View.GONE);
        }
        
        holder.itemView.setOnClickListener(v -> listener.onAssignmentClick(assignment));
    }
    
    @Override
    public int getItemCount() {
        return assignments.size();
    }
    
    public void updateAssignments(ArrayList<TeacherAssignment> newAssignments) {
        this.assignments = newAssignments;
        notifyDataSetChanged();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView subjectText, classText, coordinatorBadge;
        
        ViewHolder(View itemView) {
            super(itemView);
            subjectText = itemView.findViewById(R.id.subjectText);
            classText = itemView.findViewById(R.id.classText);
            coordinatorBadge = itemView.findViewById(R.id.coordinatorBadge);
        }
    }
}
