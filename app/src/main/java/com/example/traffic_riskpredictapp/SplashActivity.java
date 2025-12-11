package com.example.traffic_riskpredictapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class SplashActivity extends AppCompatActivity {

    private Handler handler;
    private Runnable runnable;
    private boolean isBackPressed = false;
    private Toast backToast;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize views
        ImageView logo = findViewById(R.id.imgLogo);
        TextView appName = findViewById(R.id.tvAppName);

        // Add animations
        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        Animation slideUp = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left);

        logo.startAnimation(fadeIn);
        appName.startAnimation(slideUp);

        // Delay for splash screen
        handler = new Handler();
        runnable = () -> {
            navigateToLogin();
        };

        handler.postDelayed(runnable, 2500); // 2.5 seconds
    }

    @Override
    public void onBackPressed() {
        handleBackPress();
    }

    private void handleBackPress() {
        if (!isBackPressed) {
            isBackPressed = true;

            // Cancel any existing toast
            if (backToast != null) {
                backToast.cancel();
            }

            // Show new toast
            backToast = Toast.makeText(this, "Press back again to exit", Toast.LENGTH_SHORT);
            backToast.show();

            // Reset back press flag after 2 seconds
            new Handler().postDelayed(() -> isBackPressed = false, 2000);
        } else {
            // Clean up before exiting
            cleanup();
            finishAffinity(); // Close all activities
        }
    }

    private void navigateToLogin() {
        if (!isFinishing()) {
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }

    private void cleanup() {
        // Remove any pending callbacks
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }

        // Cancel toast if showing
        if (backToast != null) {
            backToast.cancel();
        }
    }

    @Override
    protected void onDestroy() {
        cleanup();
        super.onDestroy();
    }
}