package com.example.studentprogressanalyzer.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.activities.DetailActivity;
import com.example.studentprogressanalyzer.models.Student;
import java.util.ArrayList;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private Context context;
    private ArrayList<Student> studentList;

    public StudentAdapter(Context context, ArrayList<Student> studentList) {
        this.context = context;
        this.studentList = studentList;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        if (studentList == null || position >= studentList.size()) {
            return;
        }
        
        Student student = studentList.get(position);
        if (student == null) {
            return;
        }

        holder.nameText.setText(student.getName());
        holder.rollNumberText.setText("Roll No: " + student.getRollNumber());
        holder.classText.setText("Class: " + student.getClassName());
        
        // Show division and batch
        if (student.getAcademicYear() != null && student.getDivision() != null) {
            String divBatch = student.getAcademicYear() + " - " + student.getDivision();
            if (student.getBatch() != null && !student.getBatch().isEmpty()) {
                divBatch += " - Batch " + student.getBatch();
            }
            holder.divisionBatchText.setText(divBatch);
            holder.divisionBatchText.setVisibility(View.VISIBLE);
        } else {
            holder.divisionBatchText.setVisibility(View.GONE);
        }

        if (student.getTotalTests() > 0) {
            holder.averageText.setText(String.format("Average: %.1f%%", student.getAverageScore()));
            holder.gradeText.setText("Grade: " + student.getGrade());
            holder.testsText.setText("Tests: " + student.getTotalTests());
            holder.trendText.setText(student.getPerformanceTrend());

            // Set grade color
            int gradeColor = getGradeColor(student.getGrade());
            holder.gradeText.setTextColor(gradeColor);
        } else {
            holder.averageText.setText("Average: N/A");
            holder.gradeText.setText("Grade: N/A");
            holder.testsText.setText("Tests: 0");
            holder.trendText.setText("No Data");
            holder.gradeText.setTextColor(context.getResources().getColor(android.R.color.darker_gray));
        }

        // Set attendance with color coding
        holder.attendanceText.setText(String.format("Attendance: %d%%", student.getAttendance()));
        if (student.getAttendance() < 75) {
            holder.attendanceText.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
        } else if (student.getAttendance() < 90) {
            holder.attendanceText.setTextColor(ContextCompat.getColor(context, android.R.color.holo_orange_dark));
        } else {
            holder.attendanceText.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
        }

        // Set risk indicator
        if (student.isAtRisk()) {
            holder.riskIndicator.setVisibility(View.VISIBLE);
            String riskLevel = student.getRiskLevel();
            switch (riskLevel) {
                case "HIGH":
                    holder.riskIndicator.setColorFilter(ContextCompat.getColor(context, android.R.color.holo_red_dark));
                    break;
                case "MEDIUM":
                    holder.riskIndicator.setColorFilter(ContextCompat.getColor(context, android.R.color.holo_orange_dark));
                    break;
                case "LOW":
                    holder.riskIndicator.setColorFilter(ContextCompat.getColor(context, android.R.color.holo_orange_light));
                    break;
            }
        } else {
            holder.riskIndicator.setVisibility(View.GONE);
        }

        holder.cardView.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(context, DetailActivity.class);
                intent.putExtra("student", student);
                context.startActivity(intent);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    private int getGradeColor(String grade) {
        switch (grade) {
            case "A+":
            case "A":
                return context.getResources().getColor(android.R.color.holo_green_dark);
            case "B":
                return context.getResources().getColor(android.R.color.holo_blue_dark);
            case "C":
                return context.getResources().getColor(android.R.color.holo_orange_dark);
            default:
                return context.getResources().getColor(android.R.color.holo_red_dark);
        }
    }

    public void updateList(ArrayList<Student> newList) {
        try {
            studentList = newList != null ? newList : new ArrayList<>();
            notifyDataSetChanged();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView nameText, rollNumberText, classText, averageText, gradeText, testsText, trendText, attendanceText, divisionBatchText;
        ImageView riskIndicator;
        CardView cardView;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.studentName);
            rollNumberText = itemView.findViewById(R.id.rollNumber);
            classText = itemView.findViewById(R.id.className);
            divisionBatchText = itemView.findViewById(R.id.divisionBatch);
            averageText = itemView.findViewById(R.id.averageScore);
            gradeText = itemView.findViewById(R.id.gradeText);
            testsText = itemView.findViewById(R.id.testsCount);
            trendText = itemView.findViewById(R.id.trendText);
            attendanceText = itemView.findViewById(R.id.attendanceText);
            riskIndicator = itemView.findViewById(R.id.riskIndicator);
            cardView = itemView.findViewById(R.id.cardView);
        }
    }
}
