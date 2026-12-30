package com.example.medicinereminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Handles scheduling and cancelling medicine alarms via AlarmManager.
 */
public class ReminderScheduler {

    public static void schedule(Context context, Medicine medicine) {
        AppPrefs prefs = new AppPrefs(context);
        if (!prefs.isRemindersEnabled() || medicine == null) {
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        try {
            String[] timeParts = medicine.getTime().split(":");
            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);

            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, minute);
            cal.set(Calendar.SECOND, 0);

            if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
                cal.add(Calendar.DAY_OF_MONTH, 1);
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date targetDate = cal.getTime();
            Date endDate = sdf.parse(medicine.getEndDate());

            if (endDate != null && targetDate.after(endDate)) {
                return; // Exceeded end date range
            }

            Intent intent = new Intent(context, ReminderReceiver.class);
            intent.putExtra("EXTRA_MEDICINE_ID", medicine.getId());

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    (int) medicine.getId(),
                    intent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
            );

            long triggerAtMillis = cal.getTimeInMillis();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            }

        } catch (Exception ignored) {
        }
    }

    public static void scheduleSnooze(Context context, Medicine medicine, int snoozeMinutes) {
        AppPrefs prefs = new AppPrefs(context);
        if (!prefs.isRemindersEnabled() || medicine == null) return;

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        long triggerAtMillis = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000L);

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("EXTRA_MEDICINE_ID", medicine.getId());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                (int) medicine.getId() + 5000,
                intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }

    public static void cancel(Context context, long medicineId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                (int) medicineId,
                intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_NO_CREATE
        );

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    public static void rescheduleAll(Context context) {
        DatabaseHelper db = DatabaseHelper.getInstance(context);
        List<Medicine> medicines = db.getAllMedicines();
        for (Medicine med : medicines) {
            schedule(context, med);
        }
    }
}
