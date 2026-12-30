package com.example.medicinereminder;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

/**
 * Helper class for creating notification channels and displaying medicine reminder notifications.
 */
public class NotificationHelper {

    public static final String CHANNEL_ID = "medicine_reminders";
    public static final String CHANNEL_NAME = "Medicine Reminders";

    public static final String ACTION_TAKEN = "com.example.medicinereminder.ACTION_TAKEN";
    public static final String ACTION_SKIPPED = "com.example.medicinereminder.ACTION_SKIPPED";
    public static final String ACTION_SNOOZE = "com.example.medicinereminder.ACTION_SNOOZE";

    public static final String EXTRA_MEDICINE_ID = "EXTRA_MEDICINE_ID";
    public static final String EXTRA_MEDICINE_NAME = "EXTRA_MEDICINE_NAME";
    public static final String EXTRA_MEDICINE_TIME = "EXTRA_MEDICINE_TIME";
    public static final String EXTRA_NOTIFICATION_ID = "EXTRA_NOTIFICATION_ID";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Channel for medicine dosage reminders and alarms");
            channel.enableVibration(true);

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static void showMedicineNotification(Context context, Medicine medicine) {
        createNotificationChannel(context);

        int notifId = (int) medicine.getId();

        Intent contentIntent = new Intent(context, HomeActivity.class);
        contentIntent.putExtra("EXTRA_TAB_INDEX", 0);
        PendingIntent contentPendingIntent = PendingIntent.getActivity(
                context,
                notifId,
                contentIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        // Taken Action Intent
        Intent takenIntent = new Intent(context, ActionReceiver.class);
        takenIntent.setAction(ACTION_TAKEN);
        takenIntent.putExtra(EXTRA_MEDICINE_ID, medicine.getId());
        takenIntent.putExtra(EXTRA_MEDICINE_NAME, medicine.getName());
        takenIntent.putExtra(EXTRA_MEDICINE_TIME, medicine.getTime());
        takenIntent.putExtra(EXTRA_NOTIFICATION_ID, notifId);
        PendingIntent takenPendingIntent = PendingIntent.getBroadcast(
                context,
                notifId * 10 + 1,
                takenIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        // Skipped Action Intent
        Intent skippedIntent = new Intent(context, ActionReceiver.class);
        skippedIntent.setAction(ACTION_SKIPPED);
        skippedIntent.putExtra(EXTRA_MEDICINE_ID, medicine.getId());
        skippedIntent.putExtra(EXTRA_MEDICINE_NAME, medicine.getName());
        skippedIntent.putExtra(EXTRA_MEDICINE_TIME, medicine.getTime());
        skippedIntent.putExtra(EXTRA_NOTIFICATION_ID, notifId);
        PendingIntent skippedPendingIntent = PendingIntent.getBroadcast(
                context,
                notifId * 10 + 2,
                skippedIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        // Snooze Action Intent
        Intent snoozeIntent = new Intent(context, ActionReceiver.class);
        snoozeIntent.setAction(ACTION_SNOOZE);
        snoozeIntent.putExtra(EXTRA_MEDICINE_ID, medicine.getId());
        snoozeIntent.putExtra(EXTRA_MEDICINE_NAME, medicine.getName());
        snoozeIntent.putExtra(EXTRA_MEDICINE_TIME, medicine.getTime());
        snoozeIntent.putExtra(EXTRA_NOTIFICATION_ID, notifId);
        PendingIntent snoozePendingIntent = PendingIntent.getBroadcast(
                context,
                notifId * 10 + 3,
                snoozeIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        String text = medicine.getDosage();
        if (medicine.getInstructions() != null && !medicine.getInstructions().trim().isEmpty()) {
            text += " - " + medicine.getInstructions();
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_medicine)
                .setContentTitle(medicine.getName() + " (" + medicine.getTime() + ")")
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setContentIntent(contentPendingIntent)
                .setAutoCancel(true)
                .addAction(R.drawable.ic_schedule, "Taken", takenPendingIntent)
                .addAction(R.drawable.ic_history, "Skipped", skippedPendingIntent)
                .addAction(R.drawable.ic_info, "Snooze", snoozePendingIntent);

        try {
            NotificationManagerCompat.from(context).notify(notifId, builder.build());
        } catch (SecurityException ignored) {
        }
    }

    public static void showImmediateNotification(Context context, String title, String text) {
        createNotificationChannel(context);

        Intent intent = new Intent(context, HomeActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                9999,
                intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_logo)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(context).notify(9999, builder.build());
        } catch (SecurityException ignored) {
        }
    }
}
