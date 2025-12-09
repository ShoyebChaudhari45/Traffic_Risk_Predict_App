package com.example.traffic_riskpredictapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

public class DashboardActivity extends AppCompatActivity {

    EditText etSource, etDestination;
    Button btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        etSource = findViewById(R.id.etSource);
        etDestination = findViewById(R.id.etDestination);
        btnNext = findViewById(R.id.btnNext);

        btnNext.setOnClickListener(v -> {
            String src = etSource.getText().toString().trim();
            String dest = etDestination.getText().toString().trim();

            if (src.isEmpty() || dest.isEmpty()) {
                Toast.makeText(this, "Please enter both source and destination", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(DashboardActivity.this, PredictionInputActivity.class);
            intent.putExtra("source", src);
            intent.putExtra("destination", dest);
            startActivity(intent);
        });
    }
}
