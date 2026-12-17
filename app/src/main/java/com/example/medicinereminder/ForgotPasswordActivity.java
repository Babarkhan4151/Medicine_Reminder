package com.example.medicinereminder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Screen for initiating password recovery.
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private UserStore userStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        userStore = new UserStore(this);

        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);

        MaterialButton btnSend = findViewById(R.id.btnSend);
        MaterialButton btnBack = findViewById(R.id.btnBack);

        btnSend.setOnClickListener(v -> attemptRecovery());
        btnBack.setOnClickListener(v -> finish());
    }

    private void attemptRecovery() {
        tilEmail.setError(null);
        String email = Validator.text(etEmail);

        if (!Validator.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            return;
        }

        if (userStore.emailExists(email)) {
            Toast.makeText(this, R.string.msg_recovery_sent, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
            intent.putExtra("USER_EMAIL", email);
            startActivity(intent);
            finish();
        } else {
            tilEmail.setError(getString(R.string.error_email_not_found));
        }
    }
}
