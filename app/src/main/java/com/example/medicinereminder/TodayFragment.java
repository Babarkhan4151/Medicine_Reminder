package com.example.medicinereminder;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Fragment displaying today's scheduled medicines.
 */
public class TodayFragment extends Fragment {

    private RecyclerView rvToday;
    private TextView tvEmpty;
    private MedicineAdapter adapter;
    private DatabaseHelper databaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_today, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        databaseHelper = DatabaseHelper.getInstance(requireContext());

        rvToday = view.findViewById(R.id.rvToday);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        rvToday.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new MedicineAdapter(new MedicineAdapter.OnMedicineItemClickListener() {
            @Override
            public void onItemClick(Medicine medicine, int position) {
                showMedicineDetailsDialog(medicine);
            }

            @Override
            public void onOverflowClick(Medicine medicine, View anchorView, int position) {
                showPopupMenu(medicine, anchorView);
            }

            @Override
            public void onItemLongClick(Medicine medicine, View view, int position) {
            }
        });

        rvToday.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    public void loadData() {
        if (databaseHelper == null) return;
        List<Medicine> list = databaseHelper.getMedicinesForToday();
        adapter.updateData(list);

        if (list.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvToday.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvToday.setVisibility(View.VISIBLE);
        }
    }

    private void showPopupMenu(Medicine medicine, View anchorView) {
        PopupMenu popup = new PopupMenu(requireContext(), anchorView);
        popup.getMenuInflater().inflate(R.menu.menu_medicine_item, popup.getMenu());

        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_mark_taken) {
                logDoseRecord(medicine, "TAKEN");
                return true;
            } else if (itemId == R.id.action_mark_skipped) {
                logDoseRecord(medicine, "SKIPPED");
                return true;
            } else if (itemId == R.id.action_snooze) {
                AppPrefs prefs = new AppPrefs(requireContext());
                int snoozeMin = prefs.getSnoozeMinutes();
                ReminderScheduler.scheduleSnooze(requireContext(), medicine, snoozeMin);
                String msg = getString(R.string.msg_snoozed, medicine.getName());
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.action_details) {
                showMedicineDetailsDialog(medicine);
                return true;
            }
            return false;
        });

        popup.show();
    }

    private void logDoseRecord(Medicine medicine, String status) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String currentTimestamp = sdf.format(new Date());

        DoseRecord record = new DoseRecord(
                medicine.getId(),
                medicine.getName(),
                medicine.getTime(),
                status,
                currentTimestamp
        );

        databaseHelper.addDoseRecord(record);

        int msgRes = "TAKEN".equalsIgnoreCase(status) ? R.string.msg_taken_logged : R.string.msg_skipped_logged;
        String toastText = getString(msgRes, medicine.getName());
        Toast.makeText(requireContext(), toastText, Toast.LENGTH_SHORT).show();

        if (getActivity() instanceof HomeActivity) {
            ((HomeActivity) getActivity()).refreshHistoryTab();
        }
    }

    private void showMedicineDetailsDialog(Medicine medicine) {
        String details = getString(R.string.dialog_details_msg,
                medicine.getName(),
                medicine.getType(),
                medicine.getDosage(),
                TimeUtils.formatTo12h(medicine.getTime()),
                medicine.getStartDate(),
                medicine.getEndDate(),
                medicine.getInstructions() != null ? medicine.getInstructions() : "None");

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_details_title)
                .setMessage(details)
                .setPositiveButton(R.string.btn_ok, null)
                .show();
    }
}
