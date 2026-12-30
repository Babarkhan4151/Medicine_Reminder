package com.example.medicinereminder;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.chip.Chip;

import java.net.URLEncoder;

/**
 * Embedded mini browser displaying health tips and medical news.
 */
public class HealthTipsActivity extends AppCompatActivity {

    private static final String DEFAULT_URL = "https://medlineplus.gov/";

    private WebView webView;
    private EditText etUrl;
    private ProgressBar progressBarWeb;
    private TextView tvWebError;
    private ImageButton btnWebBack, btnWebForward, btnWebRefresh, btnGo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_tips);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        webView = findViewById(R.id.webView);
        etUrl = findViewById(R.id.etUrl);
        progressBarWeb = findViewById(R.id.progressBarWeb);
        tvWebError = findViewById(R.id.tvWebError);

        btnWebBack = findViewById(R.id.btnWebBack);
        btnWebForward = findViewById(R.id.btnWebForward);
        btnWebRefresh = findViewById(R.id.btnWebRefresh);
        btnGo = findViewById(R.id.btnGo);

        Chip chipMedlinePlus = findViewById(R.id.chipMedlinePlus);
        Chip chipWHO = findViewById(R.id.chipWHO);
        Chip chipMayoClinic = findViewById(R.id.chipMayoClinic);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                progressBarWeb.setVisibility(View.VISIBLE);
                tvWebError.setVisibility(View.GONE);
                etUrl.setText(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBarWeb.setVisibility(View.GONE);
                etUrl.setText(url);
                updateNavButtons();
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                progressBarWeb.setVisibility(View.GONE);
                tvWebError.setVisibility(View.VISIBLE);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBarWeb.setVisibility(View.VISIBLE);
                    progressBarWeb.setProgress(newProgress);
                } else {
                    progressBarWeb.setVisibility(View.GONE);
                }
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView != null && webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish();
                }
            }
        });

        btnWebBack.setOnClickListener(v -> {
            if (webView.canGoBack()) webView.goBack();
        });

        btnWebForward.setOnClickListener(v -> {
            if (webView.canGoForward()) webView.goForward();
        });

        btnWebRefresh.setOnClickListener(v -> webView.reload());

        btnGo.setOnClickListener(v -> processUrlAndLoad());

        etUrl.setOnEditorActionListener((v, actionId, event) -> {
            processUrlAndLoad();
            return true;
        });

        chipMedlinePlus.setOnClickListener(v -> loadFormattedUrl(DEFAULT_URL));
        chipWHO.setOnClickListener(v -> loadFormattedUrl("https://www.who.int/"));
        chipMayoClinic.setOnClickListener(v -> loadFormattedUrl("https://www.mayoclinic.org/"));

        if (!SyncManager.isNetworkAvailable(this)) {
            tvWebError.setVisibility(View.VISIBLE);
        } else {
            loadFormattedUrl(DEFAULT_URL);
        }
    }

    private void processUrlAndLoad() {
        String input = etUrl.getText().toString().trim();
        if (input.isEmpty()) return;

        if (input.contains(" ")) {
            try {
                String searchUrl = "https://www.google.com/search?q=" + URLEncoder.encode(input, "UTF-8");
                loadFormattedUrl(searchUrl);
            } catch (Exception e) {
                Toast.makeText(this, "Failed to build search query", Toast.LENGTH_SHORT).show();
            }
        } else {
            if (!input.startsWith("http://") && !input.startsWith("https://")) {
                input = "https://" + input;
            }
            loadFormattedUrl(input);
        }
    }

    private void loadFormattedUrl(String url) {
        tvWebError.setVisibility(View.GONE);
        etUrl.setText(url);
        webView.loadUrl(url);
    }

    private void updateNavButtons() {
        btnWebBack.setEnabled(webView.canGoBack());
        btnWebForward.setEnabled(webView.canGoForward());
    }
}
