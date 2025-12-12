package com.sakiba_dola.tictactoe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;

public class HistoryDetailsActivity extends AppCompatActivity {

    private TextView modeTextView;
    private TextView difficultyTextView;
    private TextView winnerTextView;
    private ImageView winnerIcon;
    private GridLayout replayBoard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_details);
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);

        modeTextView = findViewById(R.id.modeTextView);
        difficultyTextView = findViewById(R.id.difficultyTextView);
        winnerTextView = findViewById(R.id.winnerTextView);
        winnerIcon = findViewById(R.id.winnerIcon);
        replayBoard = findViewById(R.id.replayBoard);
        Button replayButton = findViewById(R.id.replayButton);

        String matchHistoryJson = getIntent().getStringExtra("matchHistory");
        if (matchHistoryJson != null) {
            MatchHistory matchHistory = new Gson().fromJson(matchHistoryJson, MatchHistory.class);
            displayMatchDetails(matchHistory);
            replayButton.setOnClickListener(v -> {
                Intent intent = new Intent(HistoryDetailsActivity.this, GameActivity.class);
                intent.putExtra("isTwoPlayer", matchHistory.getMode().equals("PvP"));
                if (!matchHistory.getMode().equals("PvP")) {
                    intent.putExtra("difficulty", matchHistory.getDifficulty());
                }
                startActivity(intent);
                finish();
            });
        }
    }

    private void displayMatchDetails(MatchHistory matchHistory) {
        if (matchHistory.getWinner().equals("Draw")) {
            winnerTextView.setText("It's a Draw!");
            winnerIcon.setVisibility(View.GONE);
        } else {
            winnerTextView.setText(matchHistory.getWinner() + " Wins!");
            winnerIcon.setVisibility(View.VISIBLE);
        }

        modeTextView.setText("Mode: " + matchHistory.getMode());

        if (matchHistory.getDifficulty().equals("N/A")) {
            difficultyTextView.setVisibility(View.GONE);
        } else {
            difficultyTextView.setVisibility(View.VISIBLE);
            difficultyTextView.setText(matchHistory.getDifficulty());
        }

        int[][] boardState = new Gson().fromJson(matchHistory.getFinalBoardState(), int[][].class);
        replayBoard.removeAllViews();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                TextView cell = new TextView(this);
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 100;
                params.height = 100;
                params.setMargins(4, 4, 4, 4);
                cell.setLayoutParams(params);
                cell.setTextSize(24f);
                cell.setGravity(android.view.Gravity.CENTER);
                cell.setBackgroundResource(R.drawable.cell_background);

                if (boardState[i][j] == 1) {
                    cell.setText("X");
                    cell.setTextColor(getResources().getColor(R.color.colorPlayerX));
                } else if (boardState[i][j] == 2) {
                    cell.setText("O");
                    cell.setTextColor(getResources().getColor(R.color.colorPlayerO));
                }
                replayBoard.addView(cell);
            }
        }
    }
}