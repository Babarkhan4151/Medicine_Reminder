package com.example.medicinereminder;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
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
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Fragment displaying all medicines with search, sort, context menu, and popup options.
 */
public class AllMedicinesFragment extends Fragment {

    private static final int MENU_EDIT = 1;
    private static final int MENU_DELETE = 2;

    private RecyclerView rvAllMedicines;
    private TextView tvEmpty;
    private MedicineAdapter adapter;
    private DatabaseHelper databaseHelper;
    private Medicine selectedMedicineForContextMenu;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_all_medicines, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        databaseHelper = DatabaseHelper.getInstance(requireContext());

        rvAllMedicines = view.findViewById(R.id.rvAllMedicines);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        rvAllMedicines.setLayoutManager(new LinearLayoutManager(requireContext()));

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
                selectedMedicineForContextMenu = medicine;
            }
        });

        rvAllMedicines.setAdapter(adapter);
        registerForContextMenu(rvAllMedicines);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    public void loadData() {
        if (databaseHelper == null) return;
        List<Medicine> list = databaseHelper.getAllMedicines();
        adapter.updateData(list);

        if (list.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvAllMedicines.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvAllMedicines.setVisibility(View.VISIBLE);
        }
    }

    public void filterData(String query) {
        if (databaseHelper == null) return;
        List<Medicine> list = databaseHelper.searchMedicines(query);
        adapter.updateData(list);

        if (list.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvAllMedicines.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvAllMedicines.setVisibility(View.VISIBLE);
        }
    }

    public void sortData() {
        if (databaseHelper == null) return;
        List<Medicine> list = databaseHelper.getAllMedicines();
        Collections.sort(list, (m1, m2) -> m1.getName().compareToIgnoreCase(m2.getName()));
        adapter.updateData(list);
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.setHeaderTitle(selectedMedicineForContextMenu != null ? selectedMedicineForContextMenu.getName() : getString(R.string.app_name));
        menu.add(0, MENU_EDIT, 0, R.string.menu_edit);
        menu.add(0, MENU_DELETE, 1, R.string.menu_delete);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedMedicineForContextMenu == null) {
            return super.onContextItemSelected(item);
        }

        if (item.getItemId() == MENU_EDIT) {
            openEditMedicineScreen(selectedMedicineForContextMenu);
            return true;
        } else if (item.getItemId() == MENU_DELETE) {
            confirmDeleteMedicine(selectedMedicineForContextMenu);
            return true;
        }

        return super.onContextItemSelected(item);
    }

    private void openEditMedicineScreen(Medicine medicine) {
        Intent intent = new Intent(requireContext(), AddEditMedicineActivity.class);
        intent.putExtra("EXTRA_MEDICINE_ID", medicine.getId());
        startActivity(intent);
    }

    private void confirmDeleteMedicine(Medicine medicine) {
        String msg = getString(R.string.dialog_delete_msg, medicine.getName());
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_delete_title)
                .setMessage(msg)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    ReminderScheduler.cancel(requireContext(), medicine.getId());
                    databaseHelper.deleteMedicine(medicine.getId());
                    Toast.makeText(requireContext(), R.string.msg_med_deleted, Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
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
