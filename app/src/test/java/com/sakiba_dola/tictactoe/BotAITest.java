package com.sakiba_dola.tictactoe;

import org.junit.Test;

import static org.junit.Assert.*;

public class BotAITest {

    @Test
    public void testMinimax() {
        BotAI botAI = new BotAI(BotAI.Difficulty.HARD);
        int[][] board = {
                {1, 2, 1},
                {0, 2, 0},
                {0, 1, 0}
        };
        int[] move = botAI.makeMove(board);
        // Bot should block player 1 from winning
        assertArrayEquals(new int[]{2, 0}, move);
    }
}