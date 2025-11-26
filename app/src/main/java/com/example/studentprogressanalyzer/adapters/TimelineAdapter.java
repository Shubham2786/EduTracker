package com.example.studentprogressanalyzer.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentprogressanalyzer.R;
import com.example.studentprogressanalyzer.models.TimelineEvent;
import java.util.ArrayList;

public class TimelineAdapter extends RecyclerView.Adapter<TimelineAdapter.TimelineViewHolder> {
    private ArrayList<TimelineEvent> timelineEvents;

    public TimelineAdapter(ArrayList<TimelineEvent> timelineEvents) {
        this.timelineEvents = timelineEvents;
    }

    @NonNull
    @Override
    public TimelineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_timeline_event, parent, false);
        return new TimelineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TimelineViewHolder holder, int position) {
        TimelineEvent event = timelineEvents.get(position);
        
        holder.titleText.setText(event.getTitle());
        holder.descriptionText.setText(event.getDescription());
        holder.dateText.setText(event.getDate());
        
        // Set icon and color based on event type
        switch (event.getEventType()) {
            case TEST_SCORE:
                holder.eventIcon.setImageResource(R.drawable.ic_analytics);
                holder.eventIcon.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_blue_bright));
                break;
            case ATTENDANCE:
                holder.eventIcon.setImageResource(R.drawable.ic_dashboard);
                holder.eventIcon.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_green_light));
                break;
            case NOTE:
                holder.eventIcon.setImageResource(R.drawable.ic_profile);
                holder.eventIcon.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_orange_light));
                break;
            case ALERT:
                holder.eventIcon.setImageResource(R.drawable.ic_students);
                holder.eventIcon.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_red_light));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return timelineEvents.size();
    }

    public void updateTimeline(ArrayList<TimelineEvent> newEvents) {
        this.timelineEvents = newEvents;
        notifyDataSetChanged();
    }

    static class TimelineViewHolder extends RecyclerView.ViewHolder {
        ImageView eventIcon;
        TextView titleText, descriptionText, dateText;

        public TimelineViewHolder(@NonNull View itemView) {
            super(itemView);
            eventIcon = itemView.findViewById(R.id.eventIcon);
            titleText = itemView.findViewById(R.id.eventTitle);
            descriptionText = itemView.findViewById(R.id.eventDescription);
            dateText = itemView.findViewById(R.id.eventDate);
        }
    }
}