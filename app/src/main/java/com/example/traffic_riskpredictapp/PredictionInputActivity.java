package com.example.traffic_riskpredictapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import org.json.JSONObject;

public class PredictionInputActivity extends AppCompatActivity {

    Spinner spWeather, spRoadType, spTimeOfDay, spAccidentSeverity, spRoadCondition, spVehicleType, spLight;
    EditText etTrafficDensity, etSpeedLimit, etNumVehicles, etDriverAlcohol, etDriverAge, etDriverExp;
    Button btnPredict;

    String source, destination;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prediction_input);

        // Get source & destination from Dashboard
        source = getIntent().getStringExtra("source");
        destination = getIntent().getStringExtra("destination");

        // initialize UI
        initUI();

        // load spinner data
        loadSpinnerData();

        btnPredict.setOnClickListener(v -> sendInputData());
    }

    private void initUI() {
        spWeather = findViewById(R.id.spWeather);
        spRoadType = findViewById(R.id.spRoadType);
        spTimeOfDay = findViewById(R.id.spTimeOfDay);
        spAccidentSeverity = findViewById(R.id.spAccidentSeverity);
        spRoadCondition = findViewById(R.id.spRoadCondition);
        spVehicleType = findViewById(R.id.spVehicleType);
        spLight = findViewById(R.id.spLightCondition);

        etTrafficDensity = findViewById(R.id.etTrafficDensity);
        etSpeedLimit = findViewById(R.id.etSpeedLimit);
        etNumVehicles = findViewById(R.id.etNumVehicles);
        etDriverAlcohol = findViewById(R.id.etDriverAlcohol);
        etDriverAge = findViewById(R.id.etDriverAge);
        etDriverExp = findViewById(R.id.etDriverExperience);

        btnPredict = findViewById(R.id.btnPredict);
    }

    private void loadSpinnerData() {

        // Weather
        String[] weather = {"Sunny", "Rainy", "Foggy", "Snowy", "Windy", "Cloudy"};
        spWeather.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, weather));

        // Road Type
        String[] roadTypes = {"Highway", "City Road", "Rural Road", "Off-road"};
        spRoadType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roadTypes));

        // Time of Day
        String[] timeOfDay = {"Morning", "Afternoon", "Evening", "Night"};
        spTimeOfDay.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, timeOfDay));

        // Accident Severity
        String[] severity = {"Low", "Medium", "High"};
        spAccidentSeverity.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, severity));

        // Road Condition
        String[] roadCondition = {"Dry", "Wet", "Snow", "Mud", "Under Construction"};
        spRoadCondition.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roadCondition));

        // Vehicle Type
        String[] vehicles = {"Car", "Truck", "Bike", "Bus", "Auto", "Cycle"};
        spVehicleType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, vehicles));

        // Light Condition
        String[] light = {"Daylight", "Dark", "Street Light", "Poor Light"};
        spLight.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, light));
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
            json.put("Driver_Experience", etDriverExp.getText().toString());
            json.put("Road_Light_Condition", spLight.getSelectedItem().toString());

            // Move to PredictionResultActivity
            Intent intent = new Intent(PredictionInputActivity.this, PredictionResultActivity.class);
            intent.putExtra("inputData", json.toString());
            intent.putExtra("source", source);
            intent.putExtra("destination", destination);
            startActivity(intent);

        } catch (Exception e) {
            Toast.makeText(this, "Error preparing data", Toast.LENGTH_SHORT).show();
        }
    }
}
