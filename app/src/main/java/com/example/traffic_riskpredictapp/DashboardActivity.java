package com.example.traffic_riskpredictapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;

public class DashboardActivity extends AppCompatActivity {

    private EditText etSource, etDestination;
    private Button btnNext;
    private ImageView btnSwapLocations;
    private ChipGroup chipGroupDestinations;
    private TextInputLayout sourceLayout, destinationLayout;
    private CircularProgressIndicator progressBar;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        initializeViews();
        setupToolbar();
        setupClickListeners();
        setupChipListeners();
    }

    private void initializeViews() {
        etSource = findViewById(R.id.etSource);
        etDestination = findViewById(R.id.etDestination);
        btnNext = findViewById(R.id.btnNext);
        btnSwapLocations = findViewById(R.id.btnSwapLocations);
        chipGroupDestinations = findViewById(R.id.chipGroupDestinations);

        sourceLayout = findViewById(R.id.sourceLayout);
        destinationLayout = findViewById(R.id.destinationLayout);

        progressBar = findViewById(R.id.progressBar);
        toolbar = findViewById(R.id.topAppBar);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
    }

    // 🔥 Connect toolbar menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboard_menu, menu);
        return true;
    }

    // 🔥 Handle menu click events
    @Override

    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.action_settings) {
            Toast.makeText(this, "Settings Clicked", Toast.LENGTH_SHORT).show();
            return true;

        } else if (id == R.id.action_logout) {
            logoutUser();
            return true;

        } else {
            return super.onOptionsItemSelected(item);
        }
    }


    private void setupClickListeners() {
        btnNext.setOnClickListener(v -> handleAnalyzeClick());

        btnSwapLocations.setOnClickListener(v -> swapLocations());

        etSource.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) sourceLayout.setError(null);
        });

        etDestination.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) destinationLayout.setError(null);
        });
    }

    private void setupChipListeners() {
        for (int i = 0; i < chipGroupDestinations.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupDestinations.getChildAt(i);

            chip.setOnClickListener(v -> {
                etDestination.setText(chip.getText().toString());
                destinationLayout.setError(null);

                // highlight selected chip
                for (int j = 0; j < chipGroupDestinations.getChildCount(); j++) {
                    Chip c = (Chip) chipGroupDestinations.getChildAt(j);
                    c.setChecked(c == chip);
                }
            });
        }
    }

    private void handleAnalyzeClick() {
        String src = etSource.getText().toString().trim();
        String dest = etDestination.getText().toString().trim();

        sourceLayout.setError(null);
        destinationLayout.setError(null);

        if (src.isEmpty()) {
            sourceLayout.setError("Starting point is required");
            return;
        }

        if (dest.isEmpty()) {
            destinationLayout.setError("Destination is required");
            return;
        }

        if (src.equalsIgnoreCase(dest)) {
            sourceLayout.setError("Source and destination cannot be same");
            destinationLayout.setError("Source and destination cannot be same");
            return;
        }

        showLoading(true);

        new Handler().postDelayed(() -> {
            navigateToPredictionInput(src, dest);
            showLoading(false);
        }, 1200);
    }

    private void swapLocations() {
        String temp = etSource.getText().toString();
        etSource.setText(etDestination.getText().toString());
        etDestination.setText(temp);

        sourceLayout.setError(null);
        destinationLayout.setError(null);

        btnSwapLocations.animate().rotationBy(180).setDuration(300).start();
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            btnNext.setEnabled(false);
            btnNext.setText("");
            progressBar.setVisibility(View.VISIBLE);
        } else {
            btnNext.setEnabled(true);
            btnNext.setText("Analyze Risk");
            progressBar.setVisibility(View.GONE);
        }
    }

    private void navigateToPredictionInput(String source, String destination) {
        Intent intent = new Intent(DashboardActivity.this, PredictionInputActivity.class);
        intent.putExtra("source", source);
        intent.putExtra("destination", destination);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void logoutUser() {

        // Clear login session
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        prefs.edit().clear().apply();

        // Navigate to LoginActivity
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        startActivity(intent);
        finish();
    }

}
