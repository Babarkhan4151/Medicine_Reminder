package com.example.medicinereminder;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying dose history records.
 */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private final List<DoseRecord> historyList = new ArrayList<>();

    public void updateData(List<DoseRecord> newList) {
        historyList.clear();
        if (newList != null) {
            historyList.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DoseRecord record = historyList.get(position);
        Context context = holder.itemView.getContext();

        holder.tvMedName.setText(record.getMedicineName());

        String timeInfo = "Scheduled: " + record.getScheduledTime() + " | Action: " + record.getActionTime();
        holder.tvTimeInfo.setText(timeInfo);

        holder.tvStatus.setText(record.getStatus());

        int statusColor;
        int bgColor;

        if ("TAKEN".equalsIgnoreCase(record.getStatus())) {
            statusColor = ContextCompat.getColor(context, R.color.status_taken);
            bgColor = Color.parseColor("#E8F5E9"); // Light green
        } else {
            statusColor = ContextCompat.getColor(context, R.color.status_skipped);
            bgColor = Color.parseColor("#FFF3E0"); // Light orange
        }

        holder.tvStatus.setTextColor(statusColor);

        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(24f);
        shape.setColor(bgColor);
        holder.tvStatus.setBackground(shape);
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMedName, tvTimeInfo, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMedName = itemView.findViewById(R.id.tvMedName);
            tvTimeInfo = itemView.findViewById(R.id.tvTimeInfo);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
