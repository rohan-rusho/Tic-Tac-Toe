package com.sakiba_dola.tictactoe;

import java.io.Serializable;

public class GameEngine implements Serializable {

    private static final int ROWS = 3;
    private static final int COLS = 3;

    private int[][] board;
    private int currentPlayer;

    public GameEngine() {
        board = new int[ROWS][COLS];
        reset();
    }

    public void reset() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                board[i][j] = 0;
            }
        }
        currentPlayer = 1; // Player X starts
    }

    public boolean makeMove(int row, int col) {
        if (row >= 0 && row < ROWS && col >= 0 && col < COLS && board[row][col] == 0) {
            board[row][col] = currentPlayer;
            currentPlayer = (currentPlayer == 1) ? 2 : 1; // Switch player
            return true;
        }
        return false;
    }

    public int checkWinner() {
        // Check rows
        for (int i = 0; i < ROWS; i++) {
            if (board[i][0] != 0 && board[i][0] == board[i][1] && board[i][1] == board[i][2]) {
                return board[i][0];
            }
        }

        // Check columns
        for (int j = 0; j < COLS; j++) {
            if (board[0][j] != 0 && board[0][j] == board[1][j] && board[1][j] == board[2][j]) {
                return board[0][j];
            }
        }

        // Check diagonals
        if (board[0][0] != 0 && board[0][0] == board[1][1] && board[1][1] == board[2][2]) {
            return board[0][0];
        }
        if (board[0][2] != 0 && board[0][2] == board[1][1] && board[1][1] == board[2][0]) {
            return board[0][2];
        }

        return 0; // No winner yet
    }

    public boolean isMovesLeft() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] == 0) {
                    return true;
                }
            }
        }
        return false;
    }

    public int[][] getBoard() {
        return board;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }
}