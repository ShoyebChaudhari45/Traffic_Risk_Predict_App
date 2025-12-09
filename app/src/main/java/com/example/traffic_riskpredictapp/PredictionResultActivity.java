package com.example.traffic_riskpredictapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.os.Bundle;
import android.widget.Button;

public class PredictionResultActivity extends AppCompatActivity {

    Button btnMap, btnRisk;

    String source, destination, jsonData;  // from previous screen

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prediction_result);

        btnMap = findViewById(R.id.btnMap);
        btnRisk = findViewById(R.id.btnRisk);

        // Get data from previous screen
        source = getIntent().getStringExtra("source");
        destination = getIntent().getStringExtra("destination");
        jsonData = getIntent().getStringExtra("inputData");  // full ML dataset in JSON

        // Default fragment
        loadFragment(new MapFragment(source, destination));

        btnMap.setOnClickListener(v -> loadFragment(new MapFragment(source, destination)));

        btnRisk.setOnClickListener(v -> loadFragment(new RiskFragment(jsonData)));
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
