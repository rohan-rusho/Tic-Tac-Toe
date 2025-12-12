package com.sakiba_dola.tictactoe;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class HistoryDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tictactoe.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_MATCH_HISTORY = "match_history";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_MODE = "mode";
    private static final String COLUMN_DIFFICULTY = "difficulty";
    private static final String COLUMN_WINNER = "winner";
    private static final String COLUMN_FINAL_BOARD_STATE = "final_board_state";
    private static final String COLUMN_TOTAL_MOVES = "total_moves";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_MATCH_HISTORY + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_DATE + " TEXT, " +
                    COLUMN_MODE + " TEXT, " +
                    COLUMN_DIFFICULTY + " TEXT, " +
                    COLUMN_WINNER + " TEXT, " +
                    COLUMN_FINAL_BOARD_STATE + " TEXT, " +
                    COLUMN_TOTAL_MOVES + " INTEGER" +
                    ");";

    public HistoryDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MATCH_HISTORY);
        onCreate(db);
    }

    public void addMatchHistory(MatchHistory matchHistory) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE, matchHistory.getDate());
        values.put(COLUMN_MODE, matchHistory.getMode());
        values.put(COLUMN_DIFFICULTY, matchHistory.getDifficulty());
        values.put(COLUMN_WINNER, matchHistory.getWinner());
        values.put(COLUMN_FINAL_BOARD_STATE, matchHistory.getFinalBoardState());
        values.put(COLUMN_TOTAL_MOVES, matchHistory.getTotalMoves());
        db.insert(TABLE_MATCH_HISTORY, null, values);
        db.close();
    }

    public List<MatchHistory> getAllMatchHistories() {
        List<MatchHistory> matchHistories = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_MATCH_HISTORY, null);
        if (cursor.moveToFirst()) {
            do {
                MatchHistory matchHistory = new MatchHistory(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getInt(6)
                );
                matchHistories.add(matchHistory);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return matchHistories;
    }
}