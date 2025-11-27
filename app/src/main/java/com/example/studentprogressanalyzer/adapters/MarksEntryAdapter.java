package com.example.studentprogressanalyzer.adapters;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.models.Student;
import java.util.ArrayList;

public class MarksEntryAdapter extends RecyclerView.Adapter<MarksEntryAdapter.ViewHolder> {
    
    private ArrayList<Student> students;
    private ArrayList<Integer> marks;
    
    public MarksEntryAdapter(ArrayList<Student> students) {
        this.students = students;
        this.marks = new ArrayList<>();
        for (int i = 0; i < students.size(); i++) {
            marks.add(-1);
        }
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_marks_entry, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Student student = students.get(position);
        holder.nameText.setText(student.getName());
        holder.rollText.setText(student.getRollNumber());
        
        holder.marksEdit.removeTextChangedListener(holder.textWatcher);
        
        if (marks.get(position) >= 0) {
            holder.marksEdit.setText(String.valueOf(marks.get(position)));
        } else {
            holder.marksEdit.setText("");
        }
        
        holder.textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(Editable s) {
                if (s.toString().isEmpty()) {
                    marks.set(position, -1);
                } else {
                    try {
                        marks.set(position, Integer.parseInt(s.toString()));
                    } catch (NumberFormatException e) {
                        marks.set(position, -1);
                    }
                }
            }
        };
        
        holder.marksEdit.addTextChangedListener(holder.textWatcher);
    }
    
    @Override
    public int getItemCount() {
        return students.size();
    }
    
    public ArrayList<Integer> getMarks() {
        return marks;
    }
    
    public ArrayList<Student> getStudents() {
        return students;
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameText, rollText;
        EditText marksEdit;
        TextWatcher textWatcher;
        
        ViewHolder(View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.nameText);
            rollText = itemView.findViewById(R.id.rollText);
            marksEdit = itemView.findViewById(R.id.marksEdit);
        }
    }
}
