package com.sakiba_dola.tictactoe;

import android.content.Context;
import android.content.SharedPreferences;

public class StatsManager {

    private static final String PREFS_NAME = "TicTacToeStats";
    private SharedPreferences sharedPreferences;

    public StatsManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void incrementTotalGamesPlayed() {
        int totalGames = getTotalGamesPlayed() + 1;
        sharedPreferences.edit().putInt("totalGames", totalGames).apply();
    }

    public int getTotalGamesPlayed() {
        return sharedPreferences.getInt("totalGames", 0);
    }

    public void incrementPlayerXWins() {
        int wins = getPlayerXWins() + 1;
        sharedPreferences.edit().putInt("playerXWins", wins).apply();
        updateWinStreak(1);
    }

    public int getPlayerXWins() {
        return sharedPreferences.getInt("playerXWins", 0);
    }

    public void incrementPlayerOWins() {
        int wins = getPlayerOWins() + 1;
        sharedPreferences.edit().putInt("playerOWins", wins).apply();
        updateWinStreak(2);
    }

    public int getPlayerOWins() {
        return sharedPreferences.getInt("playerOWins", 0);
    }

    private void updateWinStreak(int lastWinner) {
        int currentStreak = sharedPreferences.getInt("currentStreak", 0);
        int lastWinnerPlayer = sharedPreferences.getInt("lastWinner", 0);

        if (lastWinner == lastWinnerPlayer) {
            currentStreak++;
        } else {
            currentStreak = 1;
        }

        int longestStreak = sharedPreferences.getInt("longestStreak", 0);
        if (currentStreak > longestStreak) {
            sharedPreferences.edit().putInt("longestStreak", currentStreak).apply();
        }

        sharedPreferences.edit().putInt("currentStreak", currentStreak).apply();
        sharedPreferences.edit().putInt("lastWinner", lastWinner).apply();
    }

    public int getLongestWinStreak() {
        return sharedPreferences.getInt("longestStreak", 0);
    }

    public int getHighestScore() {
        return Math.max(getPlayerXWins(), getPlayerOWins());
    }

    public void resetStats() {
        sharedPreferences.edit().clear().apply();
    }
}
