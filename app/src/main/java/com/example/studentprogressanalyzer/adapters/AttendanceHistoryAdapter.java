package com.example.studentprogressanalyzer.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.models.AttendanceRecord;
import java.util.ArrayList;

public class AttendanceHistoryAdapter extends RecyclerView.Adapter<AttendanceHistoryAdapter.ViewHolder> {
    
    private Context context;
    private ArrayList<AttendanceRecord> records;
    
    public AttendanceHistoryAdapter(Context context, ArrayList<AttendanceRecord> records) {
        this.context = context;
        this.records = records;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attendance_history, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceRecord record = records.get(position);
        
        holder.dateText.setText(record.getDate());
        holder.statusText.setText(record.getStatus().name());
        
        int color;
        switch (record.getStatus()) {
            case PRESENT:
                color = context.getResources().getColor(android.R.color.holo_green_dark);
                break;
            case ABSENT:
                color = context.getResources().getColor(android.R.color.holo_red_dark);
                break;
            case LATE:
                color = context.getResources().getColor(android.R.color.holo_orange_dark);
                break;
            default:
                color = context.getResources().getColor(android.R.color.darker_gray);
        }
        holder.statusText.setTextColor(color);
    }
    
    @Override
    public int getItemCount() {
        return records.size();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView dateText, statusText;
        
        ViewHolder(View itemView) {
            super(itemView);
            dateText = itemView.findViewById(R.id.dateText);
            statusText = itemView.findViewById(R.id.statusText);
        }
    }
}
