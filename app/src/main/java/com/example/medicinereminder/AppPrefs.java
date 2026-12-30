package com.example.medicinereminder;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;

/**
 * Shared preferences helper for app-wide settings (dark mode, notifications, snooze, sync).
 */
public class AppPrefs {
    private static final String PREF_NAME = "app_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_REMINDERS_ENABLED = "reminders_enabled";
    private static final String KEY_SNOOZE_MINUTES = "snooze_minutes";
    private static final String KEY_LAST_SYNC_TIME = "last_sync_time";

    private final SharedPreferences prefs;

    public AppPrefs(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public int getDarkMode() {
        return prefs.getInt(KEY_DARK_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public void setDarkMode(int mode) {
        prefs.edit().putInt(KEY_DARK_MODE, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    public void applyDarkMode() {
        AppCompatDelegate.setDefaultNightMode(getDarkMode());
    }

    public boolean isRemindersEnabled() {
        return prefs.getBoolean(KEY_REMINDERS_ENABLED, true);
    }

    public void setRemindersEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_REMINDERS_ENABLED, enabled).apply();
    }

    public int getSnoozeMinutes() {
        return prefs.getInt(KEY_SNOOZE_MINUTES, 10);
    }

    public void setSnoozeMinutes(int minutes) {
        prefs.edit().putInt(KEY_SNOOZE_MINUTES, minutes).apply();
    }

    public String getLastSyncTime() {
        return prefs.getString(KEY_LAST_SYNC_TIME, "Never");
    }

    public void setLastSyncTime(String time) {
        prefs.edit().putString(KEY_LAST_SYNC_TIME, time).apply();
    }
}
