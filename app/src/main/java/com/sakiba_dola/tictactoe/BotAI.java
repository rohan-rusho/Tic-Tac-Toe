package com.sakiba_dola.tictactoe;

import java.util.Random;

public class BotAI {

    private static final int ROWS = 3;
    private static final int COLS = 3;

    public enum Difficulty {
        EASY,
        MEDIUM,
        HARD
    }

    private Difficulty difficulty;

    public BotAI(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int[] makeMove(int[][] board) {
        switch (difficulty) {
            case EASY:
                return makeEasyMove(board);
            case MEDIUM:
                return makeMediumMove(board);
            case HARD:
                return findBestMove(board);
            default:
                return makeEasyMove(board);
        }
    }

    private int[] makeEasyMove(int[][] board) {
        Random random = new Random();
        int row, col;
        do {
            row = random.nextInt(ROWS);
            col = random.nextInt(COLS);
        } while (board[row][col] != 0);
        return new int[]{row, col};
    }

    private int[] makeMediumMove(int[][] board) {
        // 1. Try to win
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] == 0) {
                    board[i][j] = 2; // Bot is player 2
                    if (evaluate(board) == 10) {
                        board[i][j] = 0; // Revert change
                        return new int[]{i, j};
                    }
                    board[i][j] = 0; // Revert change
                }
            }
        }

        // 2. Block opponent from winning
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] == 0) {
                    board[i][j] = 1; // Opponent is player 1
                     if (evaluate(board) == -10) {
                        board[i][j] = 0; // Revert change
                        return new int[]{i, j};
                    }
                    board[i][j] = 0; // Revert change
                }
            }
        }

        // 3. Fallback to easy move
        return makeEasyMove(board);
    }

    private int evaluate(int[][] board) {
        // Checking for Rows for X or O victory.
        for (int row = 0; row < 3; row++) {
            if (board[row][0] == board[row][1] && board[row][1] == board[row][2]) {
                if (board[row][0] == 2)
                    return +10;
                else if (board[row][0] == 1)
                    return -10;
            }
        }

        // Checking for Columns for X or O victory.
        for (int col = 0; col < 3; col++) {
            if (board[0][col] == board[1][col] && board[1][col] == board[2][col]) {
                if (board[0][col] == 2)
                    return +10;
                else if (board[0][col] == 1)
                    return -10;
            }
        }

        // Checking for Diagonals for X or O victory.
        if (board[0][0] == board[1][1] && board[1][1] == board[2][2]) {
            if (board[0][0] == 2)
                return +10;
            else if (board[0][0] == 1)
                return -10;
        }

        if (board[0][2] == board[1][1] && board[1][1] == board[2][0]) {
            if (board[0][2] == 2)
                return +10;
            else if (board[0][2] == 1)
                return -10;
        }

        // Else if none of them have won then return 0
        return 0;
    }

    private boolean isMovesLeft(int[][] board) {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (board[i][j] == 0)
                    return true;
        return false;
    }

    private int minimax(int[][] board, int depth, boolean isMax, int alpha, int beta) {
        int score = evaluate(board);

        if (score == 10)
            return score;

        if (score == -10)
            return score;

        if (!isMovesLeft(board))
            return 0;

        if (isMax) {
            int best = -1000;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (board[i][j] == 0) {
                        board[i][j] = 2;
                        best = Math.max(best, minimax(board, depth + 1, !isMax, alpha, beta));
                        board[i][j] = 0;
                        alpha = Math.max(alpha, best);
                        if (beta <= alpha)
                            break;
                    }
                }
            }
            return best;
        } else {
            int best = 1000;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (board[i][j] == 0) {
                        board[i][j] = 1;
                        best = Math.min(best, minimax(board, depth + 1, !isMax, alpha, beta));
                        board[i][j] = 0;
                        beta = Math.min(beta, best);
                        if (beta <= alpha)
                            break;
                    }
                }
            }
            return best;
        }
    }

    private int[] findBestMove(int[][] board) {
        int bestVal = -1000;
        int[] bestMove = new int[]{-1, -1};

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == 0) {
                    board[i][j] = 2;
                    int moveVal = minimax(board, 0, false, -1000, 1000);
                    board[i][j] = 0;
                    if (moveVal > bestVal) {
                        bestMove[0] = i;
                        bestMove[1] = j;
                        bestVal = moveVal;
                    }
                }
            }
        }
        return bestMove;
    }
}