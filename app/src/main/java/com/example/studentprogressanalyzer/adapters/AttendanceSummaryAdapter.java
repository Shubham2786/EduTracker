package com.example.studentprogressanalyzer.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.models.AttendanceSummary;
import java.util.ArrayList;

public class AttendanceSummaryAdapter extends RecyclerView.Adapter<AttendanceSummaryAdapter.ViewHolder> {
    private Context context;
    private ArrayList<AttendanceSummary> summaries;

    public AttendanceSummaryAdapter(Context context, ArrayList<AttendanceSummary> summaries) {
        this.context = context;
        this.summaries = summaries != null ? summaries : new ArrayList<>();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attendance_summary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceSummary summary = summaries.get(position);
        
        holder.nameText.setText(summary.getStudentName());
        holder.rollText.setText(summary.getRollNumber());
        holder.percentageText.setText(String.format("%.1f%%", summary.getAttendancePercentage()));
        holder.classesText.setText(String.format("%d/%d", summary.getPresentCount(), summary.getTotalClasses()));
        
        String trend = summary.getTrend();
        if (trend != null) {
            holder.trendText.setText(trend);
            int color = trend.equals("IMPROVING") ? android.R.color.holo_green_dark :
                       trend.equals("DROPPING") ? android.R.color.holo_red_dark :
                       android.R.color.holo_blue_dark;
            holder.trendText.setTextColor(context.getResources().getColor(color));
        }
    }

    @Override
    public int getItemCount() {
        return summaries.size();
    }

    public void updateList(ArrayList<AttendanceSummary> newList) {
        this.summaries = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameText, rollText, percentageText, classesText, trendText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.studentNameText);
            rollText = itemView.findViewById(R.id.rollNumberText);
            percentageText = itemView.findViewById(R.id.percentageText);
            classesText = itemView.findViewById(R.id.classesText);
            trendText = itemView.findViewById(R.id.trendText);
        }
    }
}