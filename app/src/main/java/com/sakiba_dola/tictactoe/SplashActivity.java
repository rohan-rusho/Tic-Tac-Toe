package com.sakiba_dola.tictactoe;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class SplashActivity extends AppCompatActivity {

    private static final String APP_NAME = "Tic Tac Toe";

    private TextView appNameText, subtitleText;
    private ImageView logoImage;

    private int textIndex = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 🔒 Always force light mode
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        setContentView(R.layout.activity_splash);

        // Views
        logoImage = findViewById(R.id.logoImage);
        appNameText = findViewById(R.id.appNameText);
        subtitleText = findViewById(R.id.subtitleText);

        // 🔥 fade_in2 animation for logo
        Animation fadeIn2 = AnimationUtils.loadAnimation(this, R.anim.fade_in2);
        logoImage.startAnimation(fadeIn2);

        // 🔥 Slide-up animation for subtitle
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        slideUp.setStartOffset(700);
        subtitleText.startAnimation(slideUp);

        // 🔥 Typing animation for title text
        handler.postDelayed(typingRunnable, 150);

        // ⏳ Move to MainActivity after animations
        int duration = 2500 + (APP_NAME.length() * 60);
        handler.postDelayed(launchMainRunnable, duration);
    }

    // Typing effect logic
    private final Runnable typingRunnable = new Runnable() {
        @Override
        public void run() {
            if (textIndex <= APP_NAME.length()) {
                appNameText.setText(APP_NAME.substring(0, textIndex));
                textIndex++;
                handler.postDelayed(this, 60);
            }
        }
    };

    // Logic to launch MainActivity
    private final Runnable launchMainRunnable = () -> {
        if (!isFinishing()) {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // ⚠️ Remove all pending callbacks to prevent duplicate launches
        handler.removeCallbacks(typingRunnable);
        handler.removeCallbacks(launchMainRunnable);
    }
}
