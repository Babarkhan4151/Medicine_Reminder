package com.example.medicinereminder;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying list of Medicine items with sync status.
 */
public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.ViewHolder> {

    public interface OnMedicineItemClickListener {
        void onItemClick(Medicine medicine, int position);
        void onOverflowClick(Medicine medicine, View anchorView, int position);
        void onItemLongClick(Medicine medicine, View view, int position);
    }

    private final List<Medicine> medicineList = new ArrayList<>();
    private final OnMedicineItemClickListener listener;

    public MedicineAdapter(OnMedicineItemClickListener listener) {
        this.listener = listener;
    }

    public void updateData(List<Medicine> newList) {
        medicineList.clear();
        if (newList != null) {
            medicineList.addAll(newList);
        }
        notifyDataSetChanged();
    }

    public Medicine getItem(int position) {
        if (position >= 0 && position < medicineList.size()) {
            return medicineList.get(position);
        }
        return null;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medicine, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Medicine medicine = medicineList.get(position);
        Context context = holder.itemView.getContext();

        holder.tvMedName.setText(medicine.getName());

        String dosageType = medicine.getDosage() + " - " + medicine.getType();
        holder.tvDosageType.setText(dosageType);

        holder.tvTime.setText(TimeUtils.formatTo12h(medicine.getTime()));

        String subtext = "Dates: " + medicine.getStartDate() + " to " + medicine.getEndDate();
        if (medicine.getInstructions() != null && !medicine.getInstructions().trim().isEmpty()) {
            subtext += "\n" + medicine.getInstructions();
        }
        holder.tvSubtext.setText(subtext);

        if (medicine.isSynced()) {
            holder.ivSyncedStatus.setImageResource(R.drawable.ic_schedule);
            holder.ivSyncedStatus.setColorFilter(ContextCompat.getColor(context, R.color.status_taken));
        } else {
            holder.ivSyncedStatus.setImageResource(R.drawable.ic_info);
            holder.ivSyncedStatus.setColorFilter(ContextCompat.getColor(context, R.color.status_skipped));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(medicine, holder.getAdapterPosition());
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onItemLongClick(medicine, v, holder.getAdapterPosition());
            }
            return false;
        });

        holder.btnOverflow.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOverflowClick(medicine, v, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return medicineList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivTypeIcon, ivSyncedStatus;
        TextView tvMedName, tvDosageType, tvTime, tvSubtext;
        ImageButton btnOverflow;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivTypeIcon = itemView.findViewById(R.id.ivTypeIcon);
            ivSyncedStatus = itemView.findViewById(R.id.ivSyncedStatus);
            tvMedName = itemView.findViewById(R.id.tvMedName);
            tvDosageType = itemView.findViewById(R.id.tvDosageType);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvSubtext = itemView.findViewById(R.id.tvSubtext);
            btnOverflow = itemView.findViewById(R.id.btnOverflow);
        }
    }
}
