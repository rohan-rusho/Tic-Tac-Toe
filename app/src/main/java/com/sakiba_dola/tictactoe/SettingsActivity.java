package com.sakiba_dola.tictactoe;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "TicTacToePrefs";
    public static final String SOUND_ENABLED_KEY = "soundEnabled";
    public static final String ANIMATION_ENABLED_KEY = "animationEnabled";
    public static final String VIBRATE_ON_MOVE_KEY = "vibrateOnMove";
    public static final String VIBRATE_ON_WIN_KEY = "vibrateOnWin";

    private SharedPreferences settings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        settings = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Sound and Animation
        SwitchMaterial soundSwitch = findViewById(R.id.soundSwitch);
        SwitchMaterial animationSwitch = findViewById(R.id.animationSwitch);
        soundSwitch.setChecked(settings.getBoolean(SOUND_ENABLED_KEY, true));
        animationSwitch.setChecked(settings.getBoolean(ANIMATION_ENABLED_KEY, true));

        soundSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> settings.edit().putBoolean(SOUND_ENABLED_KEY, isChecked).apply());
        animationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> settings.edit().putBoolean(ANIMATION_ENABLED_KEY, isChecked).apply());

        // Vibration
        SwitchMaterial vibrateOnMoveSwitch = findViewById(R.id.vibrateOnMoveSwitch);
        SwitchMaterial vibrateOnWinSwitch = findViewById(R.id.vibrateOnWinSwitch);
        vibrateOnMoveSwitch.setChecked(settings.getBoolean(VIBRATE_ON_MOVE_KEY, true));
        vibrateOnWinSwitch.setChecked(settings.getBoolean(VIBRATE_ON_WIN_KEY, true));

        vibrateOnMoveSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> settings.edit().putBoolean(VIBRATE_ON_MOVE_KEY, isChecked).apply());
        vibrateOnWinSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> settings.edit().putBoolean(VIBRATE_ON_WIN_KEY, isChecked).apply());

        // How to Play
        CardView howToPlayCard = findViewById(R.id.howToPlayCard);
        LinearLayout howToPlayContent = findViewById(R.id.howToPlayContent);
        howToPlayCard.setOnClickListener(v -> {
            if (howToPlayContent.getVisibility() == View.GONE) {
                howToPlayContent.setVisibility(View.VISIBLE);
                Animation expand = AnimationUtils.loadAnimation(this, R.anim.expand);
                howToPlayContent.startAnimation(expand);
            } else {
                Animation collapse = AnimationUtils.loadAnimation(this, R.anim.collapse);
                howToPlayContent.startAnimation(collapse);
                howToPlayContent.setVisibility(View.GONE);
            }
        });
    }
}
