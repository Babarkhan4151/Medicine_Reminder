package com.example.medicinereminder;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * BroadcastReceiver for handling notification action clicks (Taken, Skipped, Snooze).
 */
public class ActionReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null) return;

        long medicineId = intent.getLongExtra(NotificationHelper.EXTRA_MEDICINE_ID, -1);
        String medicineName = intent.getStringExtra(NotificationHelper.EXTRA_MEDICINE_NAME);
        String scheduledTime = intent.getStringExtra(NotificationHelper.EXTRA_MEDICINE_TIME);
        int notifId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, 0);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null && notifId > 0) {
            manager.cancel(notifId);
        }

        DatabaseHelper db = DatabaseHelper.getInstance(context);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String currentTimestamp = sdf.format(new Date());

        if (NotificationHelper.ACTION_TAKEN.equals(action)) {
            DoseRecord record = new DoseRecord(medicineId, medicineName, scheduledTime, "TAKEN", currentTimestamp);
            db.addDoseRecord(record);
            Toast.makeText(context, context.getString(R.string.msg_taken_logged, medicineName), Toast.LENGTH_SHORT).show();

        } else if (NotificationHelper.ACTION_SKIPPED.equals(action)) {
            DoseRecord record = new DoseRecord(medicineId, medicineName, scheduledTime, "SKIPPED", currentTimestamp);
            db.addDoseRecord(record);
            Toast.makeText(context, context.getString(R.string.msg_skipped_logged, medicineName), Toast.LENGTH_SHORT).show();

        } else if (NotificationHelper.ACTION_SNOOZE.equals(action)) {
            AppPrefs prefs = new AppPrefs(context);
            int snoozeMinutes = prefs.getSnoozeMinutes();
            Medicine medicine = db.getMedicineById(medicineId);
            if (medicine != null) {
                ReminderScheduler.scheduleSnooze(context, medicine, snoozeMinutes);
            }
            Toast.makeText(context, context.getString(R.string.msg_snoozed, medicineName), Toast.LENGTH_SHORT).show();
        }
    }
}
