package com.example.traffic_riskpredictapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.os.Bundle;
import android.widget.Button;

public class PredictionResultActivity extends AppCompatActivity {

    Button btnMap, btnRisk;
    String source, destination, jsonData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prediction_result);

        btnMap = findViewById(R.id.btnMap);
        btnRisk = findViewById(R.id.btnRisk);

        source = getIntent().getStringExtra("source");
        destination = getIntent().getStringExtra("destination");
        jsonData = getIntent().getStringExtra("inputData");

        // Default = MapFragment
        loadFragment(MapFragment.newInstance(source, destination));

        btnMap.setOnClickListener(v ->
                loadFragment(MapFragment.newInstance(source, destination)));

        btnRisk.setOnClickListener(v ->
                loadFragment(RiskFragment.newInstance(jsonData)));
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
