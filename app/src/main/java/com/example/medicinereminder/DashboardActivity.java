package com.example.medicinereminder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

/**
 * Main dashboard showing greeting and grid of feature modules.
 */
public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        UserStore userStore = new UserStore(this);

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        tvGreeting.setText(getString(R.string.greeting_format, userStore.getName()));

        MaterialCardView cardMedicines = findViewById(R.id.cardMedicines);
        MaterialCardView cardSchedule = findViewById(R.id.cardSchedule);
        MaterialCardView cardHistory = findViewById(R.id.cardHistory);
        MaterialCardView cardDrugInfo = findViewById(R.id.cardDrugInfo);
        MaterialCardView cardHealthTips = findViewById(R.id.cardHealthTips);
        MaterialCardView cardProfile = findViewById(R.id.cardProfile);

        cardMedicines.setOnClickListener(v -> openHomeActivityWithTab(1));
        cardSchedule.setOnClickListener(v -> openHomeActivityWithTab(0));
        cardHistory.setOnClickListener(v -> openHomeActivityWithTab(2));

        cardDrugInfo.setOnClickListener(v -> showComingSoonToast(getString(R.string.card_title_drug_info)));
        cardHealthTips.setOnClickListener(v -> showComingSoonToast(getString(R.string.card_title_health_tips)));

        cardProfile.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
    }

    private void openHomeActivityWithTab(int tabIndex) {
        Intent intent = new Intent(DashboardActivity.this, HomeActivity.class);
        intent.putExtra("EXTRA_TAB_INDEX", tabIndex);
        startActivity(intent);
    }

    private void showComingSoonToast(String moduleName) {
        String message = getString(R.string.module_coming_soon, moduleName);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
