package com.example.traffic_riskpredictapp;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import com.example.traffic_riskpredictapp.ApiClient;
import com.example.traffic_riskpredictapp.ApiService;
import com.example.traffic_riskpredictapp.PredictionRequest;
import com.example.traffic_riskpredictapp.PredictionResponse;
import com.google.android.material.chip.Chip;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;public class RiskFragment extends Fragment {

    Chip chipRiskStatus;
    String jsonData;
    TextView txtRisk, txtProb;
    Button btnFetch;

    public static RiskFragment newInstance(String json) {
        RiskFragment fragment = new RiskFragment();
        Bundle b = new Bundle();
        b.putString("json", json);
        fragment.setArguments(b);
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_risk, container, false);

        jsonData = getArguments().getString("json");

        txtRisk = view.findViewById(R.id.txtRisk);
        txtProb = view.findViewById(R.id.txtProbability);
        chipRiskStatus = view.findViewById(R.id.chipRiskStatus);   // ✅ FIXED
        btnFetch = view.findViewById(R.id.btnFetchPrediction);

        btnFetch.setOnClickListener(v -> parseJsonAndSend());

        return view;
    }

    private void parseJsonAndSend() {
        try {
            JSONObject json = new JSONObject(jsonData);

            PredictionRequest req = new PredictionRequest();

            req.Weather = json.getString("Weather");
            req.Road_Type = json.getString("Road_Type");
            req.Time_of_Day = json.getString("Time_of_Day");
            req.Traffic_Density = (float) json.getDouble("Traffic_Density");
            req.Speed_Limit = (float) json.getDouble("Speed_Limit");
            req.Number_of_Vehicles = (float) json.getDouble("Number_of_Vehicles");
            req.Driver_Alcohol = (float) json.getDouble("Driver_Alcohol");
            req.Accident_Severity = json.getString("Accident_Severity");
            req.Road_Condition = json.getString("Road_Condition");
            req.Vehicle_Type = json.getString("Vehicle_Type");
            req.Driver_Age = (float) json.getDouble("Driver_Age");
            req.Driver_Experience = (float) json.getDouble("Driver_Experience");
            req.Road_Light_Condition = json.getString("Road_Light_Condition");

            sendToBackend(req);

        } catch (Exception e) {
            txtRisk.setText("Error parsing data!");
        }
    }

    private void sendToBackend(PredictionRequest req) {

        ApiService api = ApiClient.getClient().create(ApiService.class);

        api.getPrediction(req).enqueue(new Callback<PredictionResponse>() {
            @Override
            public void onResponse(Call<PredictionResponse> call, Response<PredictionResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    PredictionResponse res = response.body();

                    txtRisk.setText("Risk Level: " + res.risk);
                    txtProb.setText("Confidence: " + res.confidence + "%");

                    if (res.risk.equals("HIGH")) {
                        chipRiskStatus.setText("HIGH RISK");
                        chipRiskStatus.setChipBackgroundColorResource(android.R.color.holo_red_dark);
                    } else {
                        chipRiskStatus.setText("LOW RISK");
                        chipRiskStatus.setChipBackgroundColorResource(android.R.color.holo_green_dark);
                    }

                } else {
                    txtRisk.setText("Invalid response from server");
                }
            }

            @Override
            public void onFailure(Call<PredictionResponse> call, Throwable t) {
                txtRisk.setText("API Error: " + t.getMessage());
            }
        });
    }
}
