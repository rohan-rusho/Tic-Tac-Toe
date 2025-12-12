package com.sakiba_dola.tictactoe;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class HistoryDatabaseHelperTest {

    private HistoryDatabaseHelper dbHelper;

    @Before
    public void setUp() {
        dbHelper = new HistoryDatabaseHelper(InstrumentationRegistry.getInstrumentation().getTargetContext());
        dbHelper.onUpgrade(dbHelper.getWritableDatabase(), 1, 2); // Clear the table
    }

    @After
    public void tearDown() {
        dbHelper.close();
    }

    @Test
    public void testAddAndGetMatchHistory() {
        MatchHistory matchHistory = new MatchHistory(0, "2024-05-21", "PvP", "N/A", "Player X", "[[1,2,0],[1,2,0],[1,0,0]]", 5);
        dbHelper.addMatchHistory(matchHistory);

        List<MatchHistory> histories = dbHelper.getAllMatchHistories();
        assertEquals(1, histories.size());

        MatchHistory retrievedHistory = histories.get(0);
        assertEquals("2024-05-21", retrievedHistory.getDate());
        assertEquals("PvP", retrievedHistory.getMode());
        assertEquals("Player X", retrievedHistory.getWinner());
    }
}