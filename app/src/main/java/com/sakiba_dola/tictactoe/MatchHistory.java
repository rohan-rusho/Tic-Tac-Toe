package com.sakiba_dola.tictactoe;

public class MatchHistory {
    private int id;
    private String date;
    private String mode;
    private String difficulty;
    private String winner;
    private String finalBoardState;
    private int totalMoves;

    public MatchHistory(int id, String date, String mode, String difficulty, String winner, String finalBoardState, int totalMoves) {
        this.id = id;
        this.date = date;
        this.mode = mode;
        this.difficulty = difficulty;
        this.winner = winner;
        this.finalBoardState = finalBoardState;
        this.totalMoves = totalMoves;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getWinner() {
        return winner;
    }

    public void setWinner(String winner) {
        this.winner = winner;
    }

    public String getFinalBoardState() {
        return finalBoardState;
    }

    public void setFinalBoardState(String finalBoardState) {
        this.finalBoardState = finalBoardState;
    }

    public int getTotalMoves() {
        return totalMoves;
    }

    public void setTotalMoves(int totalMoves) {
        this.totalMoves = totalMoves;
    }
}