package com.example.medicinereminder;

import android.text.TextUtils;
import android.util.Patterns;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Helper class for input validation.
 */
public class Validator {

    public static String text(TextInputEditText editText) {
        if (editText == null || editText.getText() == null) {
            return "";
        }
        return editText.getText().toString().trim();
    }

    public static boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return !TextUtils.isEmpty(password) && password.length() >= 6;
    }
}
