package com.example.traffic_riskpredictapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.progressindicator.CircularProgressIndicator;

import org.json.JSONObject;

public class PredictionInputActivity extends AppCompatActivity {

    // Spinners
    private Spinner spWeather, spRoadType, spTimeOfDay, spAccidentSeverity;
    private Spinner spRoadCondition, spVehicleType, spLightCondition;

    // Text Inputs
    private EditText etTrafficDensity, etSpeedLimit, etNumVehicles;
    private EditText etDriverAge, etDriverExperience, etDriverAlcohol;

    // Route display
    private TextView tvSource, tvDestination;

    // Button & Loader
    private Button btnPredict;
    private CircularProgressIndicator progressBar;

    private String source, destination;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prediction_input);

        source = getIntent().getStringExtra("source");
        destination = getIntent().getStringExtra("destination");

        initViews();
        setupToolbar();
        loadSpinnerData();
        showRouteInfo();

        btnPredict.setOnClickListener(v -> validateAndProceed());
    }

    private void initViews() {
        tvSource = findViewById(R.id.tvSource);
        tvDestination = findViewById(R.id.tvDestination);

        spWeather = findViewById(R.id.spWeather);
        spRoadType = findViewById(R.id.spRoadType);
        spTimeOfDay = findViewById(R.id.spTimeOfDay);
        spAccidentSeverity = findViewById(R.id.spAccidentSeverity);
        spRoadCondition = findViewById(R.id.spRoadCondition);
        spVehicleType = findViewById(R.id.spVehicleType);
        spLightCondition = findViewById(R.id.spLightCondition);

        etTrafficDensity = findViewById(R.id.etTrafficDensity);
        etSpeedLimit = findViewById(R.id.etSpeedLimit);
        etNumVehicles = findViewById(R.id.etNumVehicles);
        etDriverAge = findViewById(R.id.etDriverAge);
        etDriverExperience = findViewById(R.id.etDriverExperience);
        etDriverAlcohol = findViewById(R.id.etDriverAlcohol);

        btnPredict = findViewById(R.id.btnPredict);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void showRouteInfo() {
        if (source != null) tvSource.setText(source);
        if (destination != null) tvDestination.setText(destination);
    }

    private void loadSpinnerData() {

        spWeather.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Sunny", "Rainy", "Foggy", "Snowy", "Windy", "Cloudy"}));

        spRoadType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Highway", "City Road", "Rural Road", "Off-road"}));

        spTimeOfDay.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Morning", "Afternoon", "Evening", "Night"}));

        spAccidentSeverity.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Low", "Medium", "High"}));

        spRoadCondition.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Dry", "Wet", "Snow", "Mud", "Under Construction"}));

        spVehicleType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Car", "Truck", "Bike", "Bus", "Auto", "Cycle"}));

        spLightCondition.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Daylight", "Dark", "Street Light", "Poor Light"}));
    }

    private void validateAndProceed() {

        // Convert text to usable variables
        String trafficStr = etTrafficDensity.getText().toString().trim();
        String speedStr = etSpeedLimit.getText().toString().trim();
        String numVehStr = etNumVehicles.getText().toString().trim();
        String ageStr = etDriverAge.getText().toString().trim();
        String expStr = etDriverExperience.getText().toString().trim();
        String alcoholStr = etDriverAlcohol.getText().toString().trim();

        // Check empty
        if (trafficStr.isEmpty() || speedStr.isEmpty() || numVehStr.isEmpty() ||
                ageStr.isEmpty() || expStr.isEmpty() || alcoholStr.isEmpty()) {

            showMessage("Please fill all required inputs");
            return;
        }

        // Parse to numbers
        int traffic = Integer.parseInt(trafficStr);
        int speed = Integer.parseInt(speedStr);
        int numVeh = Integer.parseInt(numVehStr);
        int age = Integer.parseInt(ageStr);
        int exp = Integer.parseInt(expStr);
        int alcohol = Integer.parseInt(alcoholStr);

        // VALIDATIONS

        if (traffic < 0 || traffic > 3) {
            showMessage("Traffic Density must be between 0 and 3");
            return;
        }

        if (speed < 30 || speed > 120) {
            showMessage("Speed Limit must be between 30 and 120 km/h");
            return;
        }

        if (numVeh < 1 || numVeh > 10) {
            showMessage("Number of vehicles must be between 1 and 10");
            return;
        }

        if (age < 18) {
            showMessage("Driver must be at least 18 years old");
            return;
        }

        if (exp < 0) {
            showMessage("Experience cannot be negative");
            return;
        }

        if (exp > (age - 18)) {
            showMessage("Experience cannot exceed (Age - 18)");
            return;
        }

        if (alcohol != 0 && alcohol != 1) {
            showMessage("Driver Alcohol must be 0 (No) or 1 (Yes)");
            return;
        }

        // If validations pass:
        showLoading(true);
        new Handler().postDelayed(this::sendInputData, 800);
    }

    private void showMessage(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private void showLoading(boolean loading) {
        if (loading) {
            btnPredict.setEnabled(false);
            btnPredict.setText("");
            progressBar.setVisibility(View.VISIBLE);
        } else {
            btnPredict.setEnabled(true);
            btnPredict.setText("Analyze Risk");
            progressBar.setVisibility(View.GONE);
        }
    }

    private void sendInputData() {
        try {
            JSONObject json = new JSONObject();

            json.put("Weather", spWeather.getSelectedItem().toString());
            json.put("Road_Type", spRoadType.getSelectedItem().toString());
            json.put("Time_of_Day", spTimeOfDay.getSelectedItem().toString());
            json.put("Traffic_Density", etTrafficDensity.getText().toString());
            json.put("Speed_Limit", etSpeedLimit.getText().toString());
            json.put("Number_of_Vehicles", etNumVehicles.getText().toString());
            json.put("Driver_Alcohol", etDriverAlcohol.getText().toString());
            json.put("Accident_Severity", spAccidentSeverity.getSelectedItem().toString());
            json.put("Road_Condition", spRoadCondition.getSelectedItem().toString());
            json.put("Vehicle_Type", spVehicleType.getSelectedItem().toString());
            json.put("Driver_Age", etDriverAge.getText().toString());
            json.put("Driver_Experience", etDriverExperience.getText().toString());
            json.put("Road_Light_Condition", spLightCondition.getSelectedItem().toString());
            json.put("Source", source);
            json.put("Destination", destination);

            Intent intent = new Intent(PredictionInputActivity.this, PredictionResultActivity.class);
            intent.putExtra("inputData", json.toString());
            intent.putExtra("source", source);
            intent.putExtra("destination", destination);
            startActivity(intent);

        } catch (Exception e) {
            showMessage("Error creating JSON input");
        }

        showLoading(false);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
