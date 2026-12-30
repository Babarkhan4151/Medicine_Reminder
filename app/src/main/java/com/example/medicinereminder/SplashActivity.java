package com.example.medicinereminder;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Splash screen shown on launcher.
 * Applies saved dark mode theme, animates logo, and navigates to DashboardActivity or LoginActivity.
 */
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY_MS = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        new AppPrefs(this).applyDarkMode();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView ivLogo = findViewById(R.id.ivLogo);
        if (ivLogo != null) {
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.fade_scale_in);
            ivLogo.startAnimation(anim);
        }

        UserStore userStore = new UserStore(this);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent;
            if (userStore.isLoggedIn()) {
                intent = new Intent(SplashActivity.this, DashboardActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        }, SPLASH_DELAY_MS);
    }
}
