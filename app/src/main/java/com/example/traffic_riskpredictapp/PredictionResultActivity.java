package com.example.traffic_riskpredictapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class PredictionResultActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    private String source, destination, jsonData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prediction_result); // Use an ACTIVITY layout, not fragment

        // Get data from intent
        source = getIntent().getStringExtra("source");
        destination = getIntent().getStringExtra("destination");
        jsonData = getIntent().getStringExtra("inputData");

        if (source == null || destination == null || jsonData == null) {
            Toast.makeText(this, "Invalid data received", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();
        setupToolbar();
        setupBottomNavigation();

        // Load map fragment immediately
        loadFragment(MapFragment.newInstance(source, destination));
    }

    private void initializeViews() {
        // Bottom Navigation - Make sure this exists in your activity_prediction_result.xml
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Check if bottomNavigation was found
        if (bottomNavigation == null) {
            Toast.makeText(this, "BottomNavigation not found in layout", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setDisplayShowHomeEnabled(true);
                getSupportActionBar().setTitle("Route Analysis");
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupBottomNavigation() {
        if (bottomNavigation == null) {
            Toast.makeText(this, "Navigation not available", Toast.LENGTH_SHORT).show();
            return;
        }

        bottomNavigation.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_map) {
                loadFragment(MapFragment.newInstance(source, destination));
                return true;
            } else if (itemId == R.id.navigation_risk) {
                // Always allow risk view since we have data
                loadFragment(RiskFragment.newInstance(jsonData));
                return true;

            } else if (itemId == R.id.navigation_share) {
                shareResults();
                return true;
            }

            return false;
        });

        // Set initial selection to Map
        bottomNavigation.setSelectedItemId(R.id.navigation_map);
    }

    private void loadFragment(Fragment fragment) {
        // Check if fragmentContainer exists
        if (findViewById(R.id.fragmentContainer) == null) {
            Toast.makeText(this, "Fragment container not found", Toast.LENGTH_SHORT).show();
            return;
        }

        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(
                        android.R.anim.fade_in,
                        android.R.anim.fade_out
                )
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    private void shareResults() {
        // Create share intent
        String shareText = "Route Analysis Results\n\n" +
                "Route: " + source + " → " + destination + "\n\n" +
                "View detailed risk analysis in the app!";

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Route Analysis Results");

        startActivity(Intent.createChooser(shareIntent, "Share Results"));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}