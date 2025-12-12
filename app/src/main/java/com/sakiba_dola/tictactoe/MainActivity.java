package com.sakiba_dola.tictactoe;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private StatsManager statsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statsManager = new StatsManager(this);

        Button onePlayerButton = findViewById(R.id.onePlayerButton);
        Button twoPlayersButton = findViewById(R.id.twoPlayersButton);
        Button historyButton = findViewById(R.id.historyButton);
        Button exitButton = findViewById(R.id.exitButton);
        FloatingActionButton settingsButton = findViewById(R.id.settingsButton);

        Animation buttonPress = AnimationUtils.loadAnimation(this, R.anim.button_press);

        onePlayerButton.setOnClickListener(v -> {
            v.startAnimation(buttonPress);
            startActivity(new Intent(MainActivity.this, ModeSelectActivity.class));
        });

        twoPlayersButton.setOnClickListener(v -> {
            v.startAnimation(buttonPress);
            Intent intent = new Intent(MainActivity.this, GameActivity.class);
            intent.putExtra("isTwoPlayer", true);
            startActivity(intent);
        });

        historyButton.setOnClickListener(v -> {
            v.startAnimation(buttonPress);
            startActivity(new Intent(MainActivity.this, HistoryActivity.class));
        });

        settingsButton.setOnClickListener(v -> {
            v.startAnimation(buttonPress);
            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
        });

        exitButton.setOnClickListener(v -> {
            v.startAnimation(buttonPress);
            showExitConfirmationDialog();
        });

        updateStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStats();
    }

    private void updateStats() {
        TextView highScoreTextView = findViewById(R.id.highScoreTextView);
        TextView totalGamesTextView = findViewById(R.id.totalGamesTextView);

        highScoreTextView.setText("Highest Score: " + statsManager.getHighestScore());
        totalGamesTextView.setText("Total Games Played: " + statsManager.getTotalGamesPlayed());
    }

    private void showExitConfirmationDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_premium_confirm);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        dialog.setCancelable(false);

        Button yesButton = dialog.findViewById(R.id.yesButton);
        Button noButton = dialog.findViewById(R.id.noButton);

        yesButton.setOnClickListener(v -> {
            finish();
        });

        noButton.setOnClickListener(v -> {
            dialog.dismiss();
        });

        dialog.show();
    }
}
