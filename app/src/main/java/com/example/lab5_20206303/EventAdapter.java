package com.example.lab5_20206303;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface OnDeleteClick {
        void onDelete(Event event);
    }

    public interface OnEditClick {
        void onEdit(Event event);
    }

    private List<Event> items;
    private final OnDeleteClick onDeleteClick;
    private final OnEditClick onEditClick;

    public EventAdapter(List<Event> items, OnDeleteClick onDeleteClick, OnEditClick onEditClick) {
        this.items = items;
        this.onDeleteClick = onDeleteClick;
        this.onEditClick = onEditClick;
    }

    public void updateItems(List<Event> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = items.get(position);
        holder.name.setText(event.getName());
        holder.date.setText(event.getDisplayDate());

        String time = event.getDisplayTime();
        holder.time.setText(time.isEmpty() ? "" : time);
        holder.time.setVisibility(time.isEmpty() ? View.GONE : View.VISIBLE);

        holder.remaining.setText(getRemainingText(event));
        holder.itemView.setOnClickListener(v -> onEditClick.onEdit(event));
        holder.deleteButton.setOnClickListener(v -> onDeleteClick.onDelete(event));

        if (event.isAnnual()) {
            holder.typeIndicator.setBackgroundResource(R.drawable.circle_annual);
        } else {
            holder.typeIndicator.setBackgroundResource(R.drawable.circle_once);
        }
    }

    private String getRemainingText(Event event) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next = event.getNextOccurrenceDateTime();
        if (next.isBefore(now)) {
            return "Pasado";
        }
        Duration duration = Duration.between(now, next);
        long days = duration.toDays();
        long hours = duration.toHours() % 24;
        if (days > 0) {
            return "Faltan " + days + " dias";
        }
        return "Faltan " + hours + " horas";
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView date;
        TextView time;
        TextView remaining;
        View typeIndicator;
        Button deleteButton;

        EventViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.event_name);
            date = itemView.findViewById(R.id.event_date);
            time = itemView.findViewById(R.id.event_time);
            remaining = itemView.findViewById(R.id.event_remaining);
            typeIndicator = itemView.findViewById(R.id.event_type_indicator);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }
    }
}
