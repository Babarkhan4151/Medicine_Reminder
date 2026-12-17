package com.example.medicinereminder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

/**
 * Profile screen displaying user information and logout option.
 */
public class ProfileActivity extends AppCompatActivity {

    private UserStore userStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        userStore = new UserStore(this);

        TextView tvName = findViewById(R.id.tvName);
        TextView tvEmail = findViewById(R.id.tvEmail);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        MaterialButton btnBack = findViewById(R.id.btnBack);

        tvName.setText(userStore.getName());
        tvEmail.setText(userStore.getEmail());

        btnLogout.setOnClickListener(v -> {
            userStore.setLoggedIn(false);
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnBack.setOnClickListener(v -> finish());
    }
}
