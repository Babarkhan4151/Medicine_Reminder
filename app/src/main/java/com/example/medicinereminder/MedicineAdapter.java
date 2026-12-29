package com.example.medicinereminder;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying list of Medicine items.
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

        holder.tvMedName.setText(medicine.getName());

        String dosageType = medicine.getDosage() + " - " + medicine.getType();
        holder.tvDosageType.setText(dosageType);

        holder.tvTime.setText(medicine.getTime());

        String subtext = "Dates: " + medicine.getStartDate() + " to " + medicine.getEndDate();
        if (medicine.getInstructions() != null && !medicine.getInstructions().trim().isEmpty()) {
            subtext += "\n" + medicine.getInstructions();
        }
        holder.tvSubtext.setText(subtext);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(medicine, holder.getAdapterPosition());
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onItemLongClick(medicine, v, holder.getAdapterPosition());
            }
            return false; // Allow standard context menu registration to proceed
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
        ImageView ivTypeIcon;
        TextView tvMedName, tvDosageType, tvTime, tvSubtext;
        ImageButton btnOverflow;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivTypeIcon = itemView.findViewById(R.id.ivTypeIcon);
            tvMedName = itemView.findViewById(R.id.tvMedName);
            tvDosageType = itemView.findViewById(R.id.tvDosageType);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvSubtext = itemView.findViewById(R.id.tvSubtext);
            btnOverflow = itemView.findViewById(R.id.btnOverflow);
        }
    }
}
