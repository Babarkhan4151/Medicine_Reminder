package com.example.medicinereminder;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Helper utility for converting between 24-hour ("HH:mm") and 12-hour ("h:mm a") time formats.
 */
public class TimeUtils {

    public static String formatTo12h(String hhmm) {
        if (hhmm == null || hhmm.trim().isEmpty()) {
            return "";
        }
        try {
            SimpleDateFormat inFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());
            SimpleDateFormat outFmt = new SimpleDateFormat("h:mm a", Locale.getDefault());
            Date date = inFmt.parse(hhmm.trim());
            if (date != null) {
                return outFmt.format(date);
            }
        } catch (ParseException ignored) {
        }
        return hhmm;
    }

    public static String formatTo24h(int hourOfDay, int minuteOfHour) {
        return String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteOfHour);
    }
}
