package com.example.traffic_riskpredictapp;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static Retrofit retrofit = null;

    public static Retrofit getClient() {

        if (retrofit == null) {

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)   // ⬆ Increase timeout
                    .readTimeout(60, TimeUnit.SECONDS)      // ⬆ Increase timeout
                    .writeTimeout(60, TimeUnit.SECONDS)     // ⬆ Increase timeout
                    .retryOnConnectionFailure(true)          // auto retry
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl("https://traffic-risk-prediction-flask-backend.onrender.com/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(okHttpClient)                    // attach custom client
                    .build();
        }

        return retrofit;
    }
}
