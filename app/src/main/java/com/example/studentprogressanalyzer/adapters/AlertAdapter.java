package com.example.studentprogressanalyzer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.models.Alert;
import java.util.ArrayList;

public class AlertAdapter extends RecyclerView.Adapter<AlertAdapter.ViewHolder> {
    
    private ArrayList<Alert> alerts;
    
    public AlertAdapter(ArrayList<Alert> alerts) {
        this.alerts = alerts;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_alert, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Alert alert = alerts.get(position);
        
        holder.studentNameText.setText(alert.getStudentName());
        holder.alertTypeText.setText(alert.getTypeLabel());
        holder.alertMessageText.setText(alert.getMessage());
        holder.severityBadge.setText(alert.getSeverity().name());
        holder.severityBadge.setBackgroundColor(alert.getSeverityColor());
    }
    
    @Override
    public int getItemCount() {
        return alerts.size();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView studentNameText, alertTypeText, alertMessageText, severityBadge;
        
        ViewHolder(View itemView) {
            super(itemView);
            studentNameText = itemView.findViewById(R.id.studentNameText);
            alertTypeText = itemView.findViewById(R.id.alertTypeText);
            alertMessageText = itemView.findViewById(R.id.alertMessageText);
            severityBadge = itemView.findViewById(R.id.severityBadge);
        }
    }
}
