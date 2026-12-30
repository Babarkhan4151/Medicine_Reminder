package com.example.medicinereminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * BroadcastReceiver triggered by AlarmManager when a medicine reminder alarm fires.
 */
public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        long medicineId = intent.getLongExtra("EXTRA_MEDICINE_ID", -1);
        if (medicineId <= 0) return;

        DatabaseHelper db = DatabaseHelper.getInstance(context);
        Medicine medicine = db.getMedicineById(medicineId);

        if (medicine != null) {
            NotificationHelper.showMedicineNotification(context, medicine);
            ReminderScheduler.schedule(context, medicine);
        }
    }
}
