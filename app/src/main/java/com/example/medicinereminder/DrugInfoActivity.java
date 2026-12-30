package com.example.medicinereminder;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Screen for querying drug label information from the openFDA API.
 */
public class DrugInfoActivity extends AppCompatActivity {

    private TextInputLayout tilSearch;
    private TextInputEditText etSearchQuery;
    private MaterialButton btnSearch, btnBack;
    private ProgressBar progressBar;
    private TextView tvErrorMessage;
    private MaterialCardView cardResult;

    private TextView tvBrandName, tvGenericName, tvManufacturer, tvPurpose, tvIndications, tvDosageAdmin, tvWarnings;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drug_info);

        tilSearch = findViewById(R.id.tilSearch);
        etSearchQuery = findViewById(R.id.etSearchQuery);
        btnSearch = findViewById(R.id.btnSearch);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
        tvErrorMessage = findViewById(R.id.tvErrorMessage);
        cardResult = findViewById(R.id.cardResult);

        tvBrandName = findViewById(R.id.tvBrandName);
        tvGenericName = findViewById(R.id.tvGenericName);
        tvManufacturer = findViewById(R.id.tvManufacturer);
        tvPurpose = findViewById(R.id.tvPurpose);
        tvIndications = findViewById(R.id.tvIndications);
        tvDosageAdmin = findViewById(R.id.tvDosageAdmin);
        tvWarnings = findViewById(R.id.tvWarnings);

        btnSearch.setOnClickListener(v -> performDrugSearch());
        btnBack.setOnClickListener(v -> finish());
    }

    private void performDrugSearch() {
        tilSearch.setError(null);
        tvErrorMessage.setVisibility(View.GONE);
        cardResult.setVisibility(View.GONE);

        String term = Validator.text(etSearchQuery);
        if (term.isEmpty()) {
            tilSearch.setError("Please enter a drug generic name");
            return;
        }

        if (!SyncManager.isNetworkAvailable(this)) {
            tvErrorMessage.setText("No internet connection available. Please connect to the internet and try again.");
            tvErrorMessage.setVisibility(View.VISIBLE);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        executor.execute(() -> {
            try {
                String encodedTerm = URLEncoder.encode(term, "UTF-8");
                String apiUrl = "https://api.fda.gov/drug/label.json?search=openfda.generic_name:\"" + encodedTerm + "\"&limit=1";

                URL url = new URL(apiUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                int code = conn.getResponseCode();

                if (code == 404) {
                    mainHandler.post(() -> {
                        progressBar.setVisibility(View.GONE);
                        tvErrorMessage.setText("No drug label information found for \"" + term + "\". Try generic names like ibuprofen, amoxicillin, or acetaminophen.");
                        tvErrorMessage.setVisibility(View.VISIBLE);
                    });
                    conn.disconnect();
                    return;
                }

                if (code != 200) {
                    mainHandler.post(() -> {
                        progressBar.setVisibility(View.GONE);
                        tvErrorMessage.setText("Error querying openFDA API (HTTP " + code + "). Please try again later.");
                        tvErrorMessage.setVisibility(View.VISIBLE);
                    });
                    conn.disconnect();
                    return;
                }

                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                br.close();
                conn.disconnect();

                JSONObject root = new JSONObject(sb.toString());
                JSONArray results = root.optJSONArray("results");

                if (results == null || results.length() == 0) {
                    mainHandler.post(() -> {
                        progressBar.setVisibility(View.GONE);
                        tvErrorMessage.setText("No results found for \"" + term + "\".");
                        tvErrorMessage.setVisibility(View.VISIBLE);
                    });
                    return;
                }

                JSONObject resultObj = results.getJSONObject(0);
                JSONObject openfda = resultObj.optJSONObject("openfda");

                String brandName = openfda != null ? joinJsonArray(openfda.optJSONArray("brand_name"), "Brand Name N/A") : "Brand Name N/A";
                String genericName = openfda != null ? joinJsonArray(openfda.optJSONArray("generic_name"), term) : term;
                String manufacturer = openfda != null ? joinJsonArray(openfda.optJSONArray("manufacturer_name"), "N/A") : "N/A";

                String purpose = joinJsonArray(resultObj.optJSONArray("purpose"), "N/A");
                String indications = joinJsonArray(resultObj.optJSONArray("indications_and_usage"), "N/A");
                String dosageAdmin = joinJsonArray(resultObj.optJSONArray("dosage_and_administration"), "N/A");
                String warnings = joinJsonArray(resultObj.optJSONArray("warnings"), "N/A");

                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    tvBrandName.setText(brandName);
                    tvGenericName.setText("Generic: " + genericName);
                    tvManufacturer.setText("Manufacturer: " + manufacturer);

                    setupExpandableTextView(tvPurpose, purpose);
                    setupExpandableTextView(tvIndications, indications);
                    setupExpandableTextView(tvDosageAdmin, dosageAdmin);
                    setupExpandableTextView(tvWarnings, warnings);

                    cardResult.setVisibility(View.VISIBLE);
                });

            } catch (Exception e) {
                mainHandler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    tvErrorMessage.setText("Failed to search drug info: " + (e.getMessage() != null ? e.getMessage() : "Unknown error"));
                    tvErrorMessage.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    private String joinJsonArray(JSONArray array, String fallback) {
        if (array == null || array.length() == 0) return fallback;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < array.length(); i++) {
            if (i > 0) sb.append("\n\n");
            sb.append(array.optString(i));
        }
        return sb.toString();
    }

    private void setupExpandableTextView(TextView textView, String fullText) {
        if (fullText.length() <= 400) {
            textView.setText(fullText);
            return;
        }

        String truncated = fullText.substring(0, 400) + "... [Read More]";
        textView.setText(truncated);

        textView.setOnClickListener(new View.OnClickListener() {
            private boolean expanded = false;

            @Override
            public void onClick(View v) {
                expanded = !expanded;
                if (expanded) {
                    textView.setText(fullText + " [Show Less]");
                } else {
                    textView.setText(truncated);
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
