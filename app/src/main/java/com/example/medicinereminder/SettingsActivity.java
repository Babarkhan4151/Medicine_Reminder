package com.example.medicinereminder;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.List;

/**
 * Settings activity for configuring theme, reminder notifications, snooze duration, and data sync.
 */
public class SettingsActivity extends AppCompatActivity {

    private Spinner spinnerDarkMode, spinnerSnooze;
    private SwitchMaterial switchReminders;
    private TextView tvLastSyncTime;
    private MaterialButton btnSyncNow, btnSendTestNotif, btnBack;

    private AppPrefs appPrefs;
    private boolean isInitializing = true;

    private final String[] themeOptions = new String[]{"System Default", "Light Theme", "Dark Theme"};
    private final String[] snoozeOptions = new String[]{"5 minutes", "10 minutes", "15 minutes"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        appPrefs = new AppPrefs(this);

        spinnerDarkMode = findViewById(R.id.spinnerDarkMode);
        spinnerSnooze = findViewById(R.id.spinnerSnooze);
        switchReminders = findViewById(R.id.switchReminders);
        tvLastSyncTime = findViewById(R.id.tvLastSyncTime);
        btnSyncNow = findViewById(R.id.btnSyncNow);
        btnSendTestNotif = findViewById(R.id.btnSendTestNotif);
        btnBack = findViewById(R.id.btnBack);

        setupSpinners();
        setupSwitch();

        btnSyncNow.setOnClickListener(v -> performSync());
        btnSendTestNotif.setOnClickListener(v -> sendTestNotification());
        btnBack.setOnClickListener(v -> finish());

        updateLastSyncTimeDisplay();
        isInitializing = false;
    }

    private void setupSpinners() {
        ArrayAdapter<String> themeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, themeOptions);
        themeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDarkMode.setAdapter(themeAdapter);

        int currentMode = appPrefs.getDarkMode();
        if (currentMode == AppCompatDelegate.MODE_NIGHT_NO) {
            spinnerDarkMode.setSelection(1);
        } else if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
            spinnerDarkMode.setSelection(2);
        } else {
            spinnerDarkMode.setSelection(0);
        }

        spinnerDarkMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isInitializing) return;
                int targetMode;
                if (position == 1) {
                    targetMode = AppCompatDelegate.MODE_NIGHT_NO;
                } else if (position == 2) {
                    targetMode = AppCompatDelegate.MODE_NIGHT_YES;
                } else {
                    targetMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
                }
                appPrefs.setDarkMode(targetMode);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        ArrayAdapter<String> snoozeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, snoozeOptions);
        snoozeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSnooze.setAdapter(snoozeAdapter);

        int currentSnooze = appPrefs.getSnoozeMinutes();
        if (currentSnooze == 5) spinnerSnooze.setSelection(0);
        else if (currentSnooze == 15) spinnerSnooze.setSelection(2);
        else spinnerSnooze.setSelection(1);

        spinnerSnooze.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isInitializing) return;
                int minutes = 10;
                if (position == 0) minutes = 5;
                else if (position == 2) minutes = 15;
                appPrefs.setSnoozeMinutes(minutes);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupSwitch() {
        switchReminders.setChecked(appPrefs.isRemindersEnabled());
        switchReminders.setOnCheckedChangeListener((buttonView, isChecked) -> appPrefs.setRemindersEnabled(isChecked));
    }

    private void updateLastSyncTimeDisplay() {
        tvLastSyncTime.setText("Last sync: " + appPrefs.getLastSyncTime());
    }

    private void performSync() {
        if (!SyncManager.isNetworkAvailable(this)) {
            Toast.makeText(this, "No internet connection. Sync requires active network.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSyncNow.setEnabled(false);
        Toast.makeText(this, "Syncing data with JSONPlaceholder API...", Toast.LENGTH_SHORT).show();

        SyncManager.performSync(this, (success, syncedCount, sampleTitles, errorMessage) -> {
            btnSyncNow.setEnabled(true);
            updateLastSyncTimeDisplay();

            if (success) {
                StringBuilder dialogMsg = new StringBuilder();
                dialogMsg.append("Sync Result:\n");
                dialogMsg.append("• Local medicines uploaded via POST (HTTP 201): ").append(syncedCount).append("\n\n");
                dialogMsg.append("Sample Data Received from GET:\n");

                if (sampleTitles != null && !sampleTitles.isEmpty()) {
                    for (String title : sampleTitles) {
                        dialogMsg.append("• ").append(title).append("\n");
                    }
                } else {
                    dialogMsg.append("• None");
                }

                new AlertDialog.Builder(SettingsActivity.this)
                        .setTitle("Sync Successful")
                        .setMessage(dialogMsg.toString())
                        .setPositiveButton(R.string.btn_ok, null)
                        .show();
            } else {
                new AlertDialog.Builder(SettingsActivity.this)
                        .setTitle("Sync Failed")
                        .setMessage(errorMessage != null ? errorMessage : "Network error occurred during sync.")
                        .setPositiveButton(R.string.btn_ok, null)
                        .show();
            }
        });
    }

    private void sendTestNotification() {
        NotificationHelper.showImmediateNotification(
                this,
                "Test Reminder",
                "Your Medicine Reminder notification system is active and working properly!"
        );
        Toast.makeText(this, "Test notification sent", Toast.LENGTH_SHORT).show();
    }
}
