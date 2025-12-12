package com.sakiba_dola.tictactoe;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private GameEngine gameEngine;
    private BotAI botAI;
    private StatsManager statsManager;
    private boolean isTwoPlayer;
    private boolean isGameActive = true;
    private int totalMoves = 0;

    private TextView turnTextView;
    private ImageView playerIcon;
    private Button[][] boardButtons = new Button[3][3];

    private HistoryDatabaseHelper dbHelper;
    private SharedPreferences settings;
    private boolean soundEnabled, animationEnabled, vibrateOnMove, vibrateOnWin;
    private MediaPlayer clickSound, winSound, loseSound, drawSound;
    private Vibrator vibrator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        turnTextView = findViewById(R.id.turnTextView);
        playerIcon = findViewById(R.id.playerIcon);
        dbHelper = new HistoryDatabaseHelper(this);
        statsManager = new StatsManager(this);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        settings = getSharedPreferences(SettingsActivity.PREFS_NAME, MODE_PRIVATE);
        soundEnabled = settings.getBoolean(SettingsActivity.SOUND_ENABLED_KEY, true);
        animationEnabled = settings.getBoolean(SettingsActivity.ANIMATION_ENABLED_KEY, true);
        vibrateOnMove = settings.getBoolean(SettingsActivity.VIBRATE_ON_MOVE_KEY, true);
        vibrateOnWin = settings.getBoolean(SettingsActivity.VIBRATE_ON_WIN_KEY, true);

        if (soundEnabled) {
            clickSound = MediaPlayer.create(this, R.raw.click);
            winSound = MediaPlayer.create(this, R.raw.win);
            loseSound = MediaPlayer.create(this, R.raw.lose);
            drawSound = MediaPlayer.create(this, R.raw.draw);
        }

        isTwoPlayer = getIntent().getBooleanExtra("isTwoPlayer", false);
        String difficultyStr = getIntent().getStringExtra("difficulty");

        gameEngine = new GameEngine();
        if (!isTwoPlayer) {
            BotAI.Difficulty difficulty = BotAI.Difficulty.EASY;
            if (difficultyStr != null) {
                difficulty = BotAI.Difficulty.valueOf(difficultyStr);
            }
            botAI = new BotAI(difficulty);
        }

        initializeBoard();
        updateTurnTextView();

        FloatingActionButton restartButton = findViewById(R.id.restartButton);
        restartButton.setOnClickListener(v -> showRestartConfirmationDialog());

        FloatingActionButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        FloatingActionButton hintButton = findViewById(R.id.hintButton);
        hintButton.setOnClickListener(v -> showHint());

        if (animationEnabled) {
            GridLayout gameBoard = findViewById(R.id.gameBoard);
            Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
            gameBoard.startAnimation(slideUp);
        }
    }

    private void initializeBoard() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                String buttonID = "cell_" + i + j;
                int resID = getResources().getIdentifier(buttonID, "id", getPackageName());
                boardButtons[i][j] = findViewById(resID);
                final int row = i;
                final int col = j;
                boardButtons[i][j].setOnClickListener(v -> onCellClick(row, col));
            }
        }
    }

    private void onCellClick(int row, int col) {
        if (!isGameActive || gameEngine.getBoard()[row][col] != 0) {
            vibrate(50);
            return;
        }

        if (gameEngine.makeMove(row, col)) {
            vibrate(40);
            if (soundEnabled) clickSound.start();
            if (animationEnabled) {
                Animation bounce = AnimationUtils.loadAnimation(this, R.anim.cell_bounce);
                boardButtons[row][col].startAnimation(bounce);
                showMoveFeedback();
            }

            totalMoves++;
            updateBoard();
            int winner = gameEngine.checkWinner();
            if (winner != 0) {
                endGame(winner);
            } else if (!gameEngine.isMovesLeft()) {
                endGame(0);
            } else {
                updateTurnTextView();
                if (!isTwoPlayer && gameEngine.getCurrentPlayer() == 2) {
                    handleBotMove();
                }
            }
        }
    }

    private void handleBotMove() {
        isGameActive = false;
        turnTextView.setText("Bot is thinking...");

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            int[] botMove = botAI.makeMove(gameEngine.getBoard());
            gameEngine.makeMove(botMove[0], botMove[1]);
            vibrate(40);
            if (animationEnabled) {
                Animation bounce = AnimationUtils.loadAnimation(this, R.anim.cell_bounce);
                boardButtons[botMove[0]][botMove[1]].startAnimation(bounce);
            }

            totalMoves++;
            updateBoard();
            int winner = gameEngine.checkWinner();
            if (winner != 0) {
                endGame(winner);
            } else if (!gameEngine.isMovesLeft()) {
                endGame(0);
            } else {
                isGameActive = true;
                updateTurnTextView();
            }
        }, 500);
    }

    private void updateBoard() {
        int[][] board = gameEngine.getBoard();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == 1) {
                    boardButtons[i][j].setBackgroundResource(R.drawable.cell_x_background);
                    boardButtons[i][j].setText("X");
                    boardButtons[i][j].setTextColor(Color.WHITE);
                } else if (board[i][j] == 2) {
                    boardButtons[i][j].setBackgroundResource(R.drawable.cell_o_background);
                    boardButtons[i][j].setText("O");
                    boardButtons[i][j].setTextColor(Color.WHITE);
                } else {
                    boardButtons[i][j].setBackgroundResource(R.drawable.cell_background);
                    boardButtons[i][j].setText("");
                }
            }
        }
    }

    private void updateTurnTextView() {
        if (gameEngine.getCurrentPlayer() == 1) {
            turnTextView.setText("Player X's Turn");
            playerIcon.setImageResource(R.drawable.ic_player_x);
        } else {
            turnTextView.setText(isTwoPlayer ? "Player O's Turn" : "Bot's Turn");
            playerIcon.setImageResource(R.drawable.ic_player_o);
        }
    }

    private void endGame(int winner) {
        isGameActive = false;
        statsManager.incrementTotalGamesPlayed();
        vibrate(100);
        String winnerStr;
        if (winner == 1) {
            winnerStr = "Player X";
            statsManager.incrementPlayerXWins();
            if (soundEnabled) winSound.start();
        } else if (winner == 2) {
            winnerStr = isTwoPlayer ? "Player O" : "Bot";
            if (isTwoPlayer) {
                statsManager.incrementPlayerOWins();
                if (soundEnabled) winSound.start();
            } else {
                if (soundEnabled) loseSound.start();
            }
        } else {
            winnerStr = "Draw";
            if (soundEnabled) drawSound.start();
        }

        if (animationEnabled) {
            animateWin(winner);
        }
        saveMatchHistory(winnerStr);

        new Handler().postDelayed(() -> showEndGameDialog(winnerStr), 1000);
    }

    private void animateWin(int winner) {
        if (winner == 0) return;
        Animation glow = AnimationUtils.loadAnimation(this, R.anim.glow_win);
        int[][] board = gameEngine.getBoard();

        for (int i = 0; i < 3; i++) {
            if (board[i][0] == winner && board[i][1] == winner && board[i][2] == winner) {
                boardButtons[i][0].startAnimation(glow);
                boardButtons[i][1].startAnimation(glow);
                boardButtons[i][2].startAnimation(glow);
                return;
            }
        }

        for (int j = 0; j < 3; j++) {
            if (board[0][j] == winner && board[1][j] == winner && board[2][j] == winner) {
                boardButtons[0][j].startAnimation(glow);
                boardButtons[1][j].startAnimation(glow);
                boardButtons[2][j].startAnimation(glow);
                return;
            }
        }

        if (board[0][0] == winner && board[1][1] == winner && board[2][2] == winner) {
            boardButtons[0][0].startAnimation(glow);
            boardButtons[1][1].startAnimation(glow);
            boardButtons[2][2].startAnimation(glow);
        } else if (board[0][2] == winner && board[1][1] == winner && board[2][0] == winner) {
            boardButtons[0][2].startAnimation(glow);
            boardButtons[1][1].startAnimation(glow);
            boardButtons[2][0].startAnimation(glow);
        }
    }

    private void resetGame() {
        gameEngine.reset();
        for (Button[] row : boardButtons) {
            for (Button cell : row) {
                cell.clearAnimation();
            }
        }
        updateBoard();
        isGameActive = true;
        totalMoves = 0;
        updateTurnTextView();
    }

    private void saveMatchHistory(String winner) {
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        String mode = isTwoPlayer ? "PvP" : "PvBot";
        String difficulty = isTwoPlayer ? "N/A" : botAI.getDifficulty().name();
        String boardState = new Gson().toJson(gameEngine.getBoard());

        MatchHistory history = new MatchHistory(0, date, mode, difficulty, winner, boardState, totalMoves);
        dbHelper.addMatchHistory(history);
    }

    private void showMoveFeedback() {
        String[] feedbackMessages = {"✨ Good Move!", "🧠 Smart Block!", "💡 Could be better…", "🔥 Perfect Strategy!"};
        String message = feedbackMessages[new Random().nextInt(feedbackMessages.length)];

        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.layout_move_feedback, null);

        TextView text = layout.findViewById(R.id.feedback_text);
        text.setText(message);

        Toast toast = new Toast(getApplicationContext());
        toast.setGravity(Gravity.BOTTOM, 0, 200);
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setView(layout);
        toast.show();
    }

    private void showHint() {
        if (isGameActive && !isTwoPlayer) {
            int[] bestMove = botAI.makeMove(gameEngine.getBoard());
            boardButtons[bestMove[0]][bestMove[1]].setBackgroundColor(Color.parseColor("#A6FFD54F"));
            new Handler().postDelayed(() -> updateBoard(), 1000);
        }
    }

    private void showEndGameDialog(String winner) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_game_over);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        dialog.setCancelable(false);

        ImageView gameOverIcon = dialog.findViewById(R.id.gameOverIcon);
        TextView gameOverTitle = dialog.findViewById(R.id.gameOverTitle);
        TextView gameOverMessage = dialog.findViewById(R.id.gameOverMessage);
        Button mainMenuButton = dialog.findViewById(R.id.mainMenuButton);
        Button playAgainButton = dialog.findViewById(R.id.playAgainButton);

        if (winner.equals("Draw")) {
            gameOverIcon.setImageResource(R.drawable.ic_handshake);
            gameOverTitle.setText("It's a Draw!");
            gameOverMessage.setText("Well played by both sides.");
        } else if (winner.equals("Player X") || (isTwoPlayer && winner.equals("Player O"))) {
            gameOverIcon.setImageResource(R.drawable.ic_trophy);
            gameOverTitle.setText(winner + " Wins!");
            gameOverMessage.setText("Congratulations!");
        } else {
            gameOverIcon.setImageResource(R.drawable.ic_sad_face);
            gameOverTitle.setText("You Lose!");
            gameOverMessage.setText("Better luck next time!");
        }

        mainMenuButton.setOnClickListener(v -> {
            finish();
            dialog.dismiss();
        });
        playAgainButton.setOnClickListener(v -> {
            resetGame();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showRestartConfirmationDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_premium_confirm);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        TextView dialogTitle = dialog.findViewById(R.id.dialogTitle);
        TextView dialogMessage = dialog.findViewById(R.id.dialogMessage);
        Button yesButton = dialog.findViewById(R.id.yesButton);
        Button noButton = dialog.findViewById(R.id.noButton);

        dialogTitle.setText("Restart Game");
        dialogMessage.setText("Are you sure you want to restart?");

        yesButton.setOnClickListener(v -> {
            resetGame();
            dialog.dismiss();
        });
        noButton.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void vibrate(long milliseconds) {
        if (vibrator != null && vibrator.hasVibrator()) {
            if ((milliseconds == 40 && vibrateOnMove) || (milliseconds > 40 && vibrateOnWin)) {
                vibrator.vibrate(milliseconds);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (clickSound != null) clickSound.release();
        if (winSound != null) winSound.release();
        if (loseSound != null) loseSound.release();
        if (drawSound != null) drawSound.release();
    }
}
