package com.example.medicinereminder;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Helper class for managing single-user authentication and profile state via SharedPreferences ("med_prefs").
 */
public class UserStore {
    private static final String PREF_NAME = "med_prefs";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_PASSWORD = "user_password";
    private static final String KEY_LOGGED_IN = "logged_in";

    private static final String DEMO_NAME = "Demo User";
    private static final String DEMO_EMAIL = "demo@medicine.com";
    private static final String DEMO_PASSWORD = "123456";

    private final SharedPreferences prefs;

    public UserStore(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        seedDemoAccountIfNeeded();
    }

    /**
     * Seeds default demo account if no account is found in SharedPreferences.
     */
    private void seedDemoAccountIfNeeded() {
        if (!prefs.contains(KEY_EMAIL)) {
            prefs.edit()
                    .putString(KEY_NAME, DEMO_NAME)
                    .putString(KEY_EMAIL, DEMO_EMAIL)
                    .putString(KEY_PASSWORD, DEMO_PASSWORD)
                    .putBoolean(KEY_LOGGED_IN, false)
                    .apply();
        }
    }

    public boolean register(String name, String email, String password) {
        prefs.edit()
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email.toLowerCase().trim())
                .putString(KEY_PASSWORD, password)
                .apply();
        return true;
    }

    public boolean checkLogin(String email, String password) {
        String storedEmail = getEmail();
        String storedPassword = prefs.getString(KEY_PASSWORD, "");
        return storedEmail.equalsIgnoreCase(email.trim()) && storedPassword.equals(password);
    }

    public boolean emailExists(String email) {
        String storedEmail = getEmail();
        return storedEmail.equalsIgnoreCase(email.trim());
    }

    public void updatePassword(String newPassword) {
        prefs.edit().putString(KEY_PASSWORD, newPassword).apply();
    }

    public void setLoggedIn(boolean loggedIn) {
        prefs.edit().putBoolean(KEY_LOGGED_IN, loggedIn).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "User");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }
}
