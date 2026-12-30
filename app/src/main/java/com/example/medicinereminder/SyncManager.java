package com.example.medicinereminder;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Handles background network synchronization with external API (JSONPlaceholder).
 */
public class SyncManager {

    public interface SyncCallback {
        void onSyncComplete(boolean success, int syncedCount, List<String> sampleTitles, String errorMessage);
    }

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
        }
        return false;
    }

    public static void performSync(Context context, SyncCallback callback) {
        if (!isNetworkAvailable(context)) {
            mainHandler.post(() -> callback.onSyncComplete(false, 0, null, "No internet connection. Data remains unsynced offline."));
            return;
        }

        executor.execute(() -> {
            DatabaseHelper db = DatabaseHelper.getInstance(context);
            AppPrefs prefs = new AppPrefs(context);

            List<Medicine> unsyncedList = db.getUnsyncedMedicines();
            int syncedCount = 0;
            String errorMsg = null;

            try {
                // 1. Upload unsynced medicines via POST
                for (Medicine med : unsyncedList) {
                    URL url = new URL("https://jsonplaceholder.typicode.com/posts");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json; utf-8");
                    conn.setRequestProperty("Accept", "application/json");
                    conn.setDoOutput(true);
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);

                    JSONObject bodyObj = new JSONObject();
                    bodyObj.put("title", med.getName());

                    String bodyText = "Dosage: " + med.getDosage() + ", Time: " + med.getTime()
                            + ", Dates: " + med.getStartDate() + " to " + med.getEndDate()
                            + ", Instructions: " + (med.getInstructions() != null ? med.getInstructions() : "");
                    bodyObj.put("body", bodyText);
                    bodyObj.put("userId", 1);

                    try (OutputStream os = conn.getOutputStream()) {
                        byte[] input = bodyObj.toString().getBytes("utf-8");
                        os.write(input, 0, input.length);
                    }

                    int responseCode = conn.getResponseCode();
                    if (responseCode == 201) {
                        db.markMedicineSynced(med.getId());
                        syncedCount++;
                    }
                    conn.disconnect();
                }

                // 2. Fetch sample posts via GET to prove two-way connection
                URL getUrl = new URL("https://jsonplaceholder.typicode.com/posts?_limit=3");
                HttpURLConnection getConn = (HttpURLConnection) getUrl.openConnection();
                getConn.setRequestMethod("GET");
                getConn.setConnectTimeout(10000);
                getConn.setReadTimeout(10000);

                List<String> sampleTitles = new ArrayList<>();
                if (getConn.getResponseCode() == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(getConn.getInputStream(), "utf-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                    br.close();

                    JSONArray jsonArray = new JSONArray(sb.toString());
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject item = jsonArray.getJSONObject(i);
                        sampleTitles.add(item.optString("title"));
                    }
                }
                getConn.disconnect();

                // Save last sync time
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                String timestamp = sdf.format(new Date());
                prefs.setLastSyncTime(timestamp);

                final int finalCount = syncedCount;
                mainHandler.post(() -> callback.onSyncComplete(true, finalCount, sampleTitles, null));

            } catch (Exception e) {
                errorMsg = e.getMessage() != null ? e.getMessage() : "Sync failed due to network error.";
                final String finalErr = errorMsg;
                final int finalCount = syncedCount;
                mainHandler.post(() -> callback.onSyncComplete(false, finalCount, null, finalErr));
            }
        });
    }
}
