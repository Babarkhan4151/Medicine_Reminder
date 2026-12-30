package com.example.medicinereminder;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Main dashboard showing greeting, today's summary statistics, and interactive module cards.
 */
public class DashboardActivity extends AppCompatActivity {

    private TextView tvGreeting, tvDateLine;
    private TextView tvSummaryTotal, tvSummaryTaken, tvSummaryPending;
    private TextView tvCountMedicines, tvCountSchedule;
    private ProgressBar progressDoses;

    private UserStore userStore;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        userStore = new UserStore(this);
        databaseHelper = DatabaseHelper.getInstance(this);

        tvGreeting = findViewById(R.id.tvGreeting);
        tvDateLine = findViewById(R.id.tvDateLine);

        tvSummaryTotal = findViewById(R.id.tvSummaryTotal);
        tvSummaryTaken = findViewById(R.id.tvSummaryTaken);
        tvSummaryPending = findViewById(R.id.tvSummaryPending);
        tvCountMedicines = findViewById(R.id.tvCountMedicines);
        tvCountSchedule = findViewById(R.id.tvCountSchedule);
        progressDoses = findViewById(R.id.progressDoses);

        MaterialCardView cardMedicines = findViewById(R.id.cardMedicines);
        MaterialCardView cardSchedule = findViewById(R.id.cardSchedule);
        MaterialCardView cardHistory = findViewById(R.id.cardHistory);
        MaterialCardView cardDrugInfo = findViewById(R.id.cardDrugInfo);
        MaterialCardView cardHealthTips = findViewById(R.id.cardHealthTips);
        MaterialCardView cardProfile = findViewById(R.id.cardProfile);

        cardMedicines.setOnClickListener(v -> openHomeActivityWithTab(1));
        cardSchedule.setOnClickListener(v -> openHomeActivityWithTab(0));
        cardHistory.setOnClickListener(v -> openHomeActivityWithTab(2));
        cardDrugInfo.setOnClickListener(v -> startActivity(new Intent(this, DrugInfoActivity.class)));
        cardHealthTips.setOnClickListener(v -> startActivity(new Intent(this, HealthTipsActivity.class)));
        cardProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        animateCards(cardMedicines, cardSchedule, cardHistory, cardDrugInfo, cardHealthTips, cardProfile);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void loadDashboardData() {
        tvGreeting.setText(getString(R.string.greeting_format, userStore.getName()));

        SimpleDateFormat dateFmt = new SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault());
        tvDateLine.setText(dateFmt.format(new Date()));

        List<Medicine> allMeds = databaseHelper.getAllMedicines();
        List<Medicine> todayMeds = databaseHelper.getMedicinesForToday();
        List<DoseRecord> historyRecords = databaseHelper.getAllDoseRecords();

        int totalToday = todayMeds.size();
        int takenToday = 0;

        SimpleDateFormat todayFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String todayStr = todayFmt.format(new Date());

        for (DoseRecord rec : historyRecords) {
            if ("TAKEN".equalsIgnoreCase(rec.getStatus()) && rec.getActionTime() != null && rec.getActionTime().startsWith(todayStr)) {
                takenToday++;
            }
        }

        int pendingToday = Math.max(0, totalToday - takenToday);

        tvSummaryTotal.setText(String.valueOf(totalToday));
        tvSummaryTaken.setText(String.valueOf(takenToday));
        tvSummaryPending.setText(String.valueOf(pendingToday));

        tvCountMedicines.setText(allMeds.size() + " entries");
        tvCountSchedule.setText(totalToday + " for today");

        if (totalToday > 0) {
            int progress = (takenToday * 100) / totalToday;
            progressDoses.setProgress(Math.min(100, progress));
        } else {
            progressDoses.setProgress(0);
        }
    }

    private void animateCards(MaterialCardView... cards) {
        Animation anim = AnimationUtils.loadAnimation(this, R.anim.fade_scale_in);
        for (MaterialCardView card : cards) {
            if (card != null) {
                card.startAnimation(anim);
            }
        }
    }

    private void openHomeActivityWithTab(int tabIndex) {
        Intent intent = new Intent(DashboardActivity.this, HomeActivity.class);
        intent.putExtra("EXTRA_TAB_INDEX", tabIndex);
        startActivity(intent);
    }
}
