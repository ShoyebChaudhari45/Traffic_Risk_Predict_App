package com.example.traffic_riskpredictapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiskFragment extends Fragment {

    private MaterialButton btnCalculateRisk;
    private View loadingOverlay, cardRiskInfo;
    private TextView tvRiskLevelValue, tvConfidence;

    private String jsonData;
    private boolean isAnalyzing = false;

    public static RiskFragment newInstance(String json) {
        RiskFragment fragment = new RiskFragment();
        Bundle b = new Bundle();
        b.putString("json", json);
        fragment.setArguments(b);
        return fragment;
    }

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_risk, container, false);

        if (getArguments() != null) {
            jsonData = getArguments().getString("json");
        }

        initViews(view);
        setupListeners();

        return view;
    }

    private void initViews(View view) {
        btnCalculateRisk = view.findViewById(R.id.btnCalculateRisk);
        loadingOverlay = view.findViewById(R.id.loadingOverlay);
        cardRiskInfo = view.findViewById(R.id.cardRiskInfo);

        tvRiskLevelValue = view.findViewById(R.id.tvRiskLevelValue);
        tvConfidence = view.findViewById(R.id.tvConfidence);

        cardRiskInfo.setVisibility(View.GONE);
    }

    private void setupListeners() {
        btnCalculateRisk.setOnClickListener(v -> {
            if (!isAnalyzing) {
                callApi();
            }
        });
    }

    private void callApi() {
        try {
            showLoading(true);

            JSONObject json = new JSONObject(jsonData);
            PredictionRequest req = new PredictionRequest();

            req.Weather = json.getString("Weather");
            req.Road_Type = json.getString("Road_Type");
            req.Time_of_Day = json.getString("Time_of_Day");
            req.Traffic_Density = (float) json.getDouble("Traffic_Density");
            req.Speed_Limit = (float) json.getDouble("Speed_Limit");
            req.Number_of_Vehicles = (float) json.getDouble("Number_of_Vehicles");
            req.Driver_Alcohol = json.getString("Driver_Alcohol").equals("1") ? 1f : 0f;

            req.Accident_Severity = json.getString("Accident_Severity");
            req.Road_Condition = json.getString("Road_Condition");
            req.Vehicle_Type = json.getString("Vehicle_Type");
            req.Driver_Age = (float) json.getDouble("Driver_Age");
            req.Driver_Experience = (float) json.getDouble("Driver_Experience");
            req.Road_Light_Condition = json.getString("Road_Light_Condition");

            sendApi(req);

        } catch (Exception e) {
            showToast("Invalid input");
            showLoading(false);
        }
    }

    private void sendApi(PredictionRequest req) {

        ApiService api = ApiClient.getClient().create(ApiService.class);

        api.getPrediction(req).enqueue(new Callback<PredictionResponse>() {
            @Override
            public void onResponse(Call<PredictionResponse> call,
                                   Response<PredictionResponse> response) {

                showLoading(false);

                if (!response.isSuccessful() || response.body() == null) {
                    showToast("Server error (" + response.code() + ")");
                    return;
                }

                PredictionResponse res = response.body();

                // SHOW CARD
                cardRiskInfo.setVisibility(View.VISIBLE);

                tvConfidence.setText("Risk of Accident : " + res.confidence + "%");

                applyRiskBadge(res.risk);
            }

            @Override
            public void onFailure(Call<PredictionResponse> call, Throwable t) {
                showLoading(false);

                showToast("Network issue! Retrying...");

                // Auto retry after 1 second
                btnCalculateRisk.postDelayed(() -> sendApi(req), 1000);
            }
        });
    }

    private void applyRiskBadge(String risk) {
        if (risk == null) return;

        switch (risk.toLowerCase()) {
            case "low":
                tvRiskLevelValue.setBackgroundResource(R.drawable.bg_low_risk);
                tvRiskLevelValue.setText("Low Risk");
                break;

            case "medium":
                tvRiskLevelValue.setBackgroundResource(R.drawable.bg_medium_risk);
                tvRiskLevelValue.setText("Medium Risk");
                break;

            case "high":
                tvRiskLevelValue.setBackgroundResource(R.drawable.bg_high_risk);
                tvRiskLevelValue.setText("High Risk");
                break;

            default:
                tvRiskLevelValue.setBackgroundResource(R.drawable.bg_medium_risk);
                tvRiskLevelValue.setText("Unknown");
        }
    }

    private void showLoading(boolean show) {
        isAnalyzing = show;
        loadingOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        btnCalculateRisk.setEnabled(!show);
    }

    private void showToast(String msg) {
        if (getContext() != null)
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
    }
}
