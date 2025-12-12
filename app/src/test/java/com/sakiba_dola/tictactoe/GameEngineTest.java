package com.sakiba_dola.tictactoe;

import org.junit.Test;

import static org.junit.Assert.*;

public class GameEngineTest {

    @Test
    public void testMakeMove() {
        GameEngine gameEngine = new GameEngine();
        assertTrue(gameEngine.makeMove(0, 0));
        assertFalse(gameEngine.makeMove(0, 0)); // Already occupied
    }

    @Test
    public void testCheckWinner() {
        GameEngine gameEngine = new GameEngine();
        // Player X wins
        gameEngine.makeMove(0, 0); // X
        gameEngine.makeMove(1, 0); // O
        gameEngine.makeMove(0, 1); // X
        gameEngine.makeMove(1, 1); // O
        gameEngine.makeMove(0, 2); // X
        assertEquals(1, gameEngine.checkWinner());
    }

    @Test
    public void testIsMovesLeft() {
        GameEngine gameEngine = new GameEngine();
        assertTrue(gameEngine.isMovesLeft());
        // Fill the board
        for(int i = 0; i < 3; i++) {
            for(int j = 0; j < 3; j++) {
                gameEngine.makeMove(i, j);
            }
        }
        assertFalse(gameEngine.isMovesLeft());
    }
}