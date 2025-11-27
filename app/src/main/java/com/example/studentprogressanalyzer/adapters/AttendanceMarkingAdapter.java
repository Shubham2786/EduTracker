package com.example.studentprogressanalyzer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.models.AttendanceRecord;
import com.example.studentprogressanalyzer.models.Student;
import java.util.ArrayList;

public class AttendanceMarkingAdapter extends RecyclerView.Adapter<AttendanceMarkingAdapter.ViewHolder> {
    
    private ArrayList<Student> students;
    private ArrayList<AttendanceRecord.Status> statuses;
    
    public AttendanceMarkingAdapter(ArrayList<Student> students) {
        this.students = students;
        this.statuses = new ArrayList<>();
        for (int i = 0; i < students.size(); i++) {
            statuses.add(AttendanceRecord.Status.PRESENT);
        }
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance_marking, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Student student = students.get(position);
        holder.nameText.setText(student.getName());
        holder.rollText.setText(student.getRollNumber());
        
        holder.radioGroup.setOnCheckedChangeListener(null);
        
        AttendanceRecord.Status status = statuses.get(position);
        if (status == AttendanceRecord.Status.PRESENT) {
            holder.presentRadio.setChecked(true);
        } else if (status == AttendanceRecord.Status.ABSENT) {
            holder.absentRadio.setChecked(true);
        } else if (status == AttendanceRecord.Status.LATE) {
            holder.lateRadio.setChecked(true);
        }
        
        holder.radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.presentRadio) {
                statuses.set(position, AttendanceRecord.Status.PRESENT);
            } else if (checkedId == R.id.absentRadio) {
                statuses.set(position, AttendanceRecord.Status.ABSENT);
            } else if (checkedId == R.id.lateRadio) {
                statuses.set(position, AttendanceRecord.Status.LATE);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return students.size();
    }
    
    public ArrayList<AttendanceRecord.Status> getAttendanceStatuses() {
        return statuses;
    }
    
    public void markAllPresent() {
        for (int i = 0; i < statuses.size(); i++) {
            statuses.set(i, AttendanceRecord.Status.PRESENT);
        }
        notifyDataSetChanged();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameText, rollText;
        RadioGroup radioGroup;
        RadioButton presentRadio, absentRadio, lateRadio;
        
        ViewHolder(View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.nameText);
            rollText = itemView.findViewById(R.id.rollText);
            radioGroup = itemView.findViewById(R.id.radioGroup);
            presentRadio = itemView.findViewById(R.id.presentRadio);
            absentRadio = itemView.findViewById(R.id.absentRadio);
            lateRadio = itemView.findViewById(R.id.lateRadio);
        }
    }
}
