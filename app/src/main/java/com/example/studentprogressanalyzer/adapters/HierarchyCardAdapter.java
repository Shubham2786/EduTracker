package com.example.studentprogressanalyzer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import java.util.ArrayList;

public class HierarchyCardAdapter extends RecyclerView.Adapter<HierarchyCardAdapter.ViewHolder> {
    
    private ArrayList<String> items;
    private OnItemClickListener listener;
    
    public interface OnItemClickListener {
        void onItemClick(String item);
    }
    
    public HierarchyCardAdapter(ArrayList<String> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hierarchy_card, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String item = items.get(position);
        holder.titleText.setText(item);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }
    
    @Override
    public int getItemCount() {
        return items.size();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleText;
        
        ViewHolder(View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.titleText);
        }
    }
}
