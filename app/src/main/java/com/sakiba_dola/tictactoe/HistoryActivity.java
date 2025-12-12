package com.sakiba_dola.tictactoe;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity implements HistoryAdapter.OnHistoryItemClickListener {

    private RecyclerView historyRecyclerView;
    private HistoryAdapter historyAdapter;
    private HistoryDatabaseHelper dbHelper;
    private List<MatchHistory> allMatchHistories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        historyRecyclerView = findViewById(R.id.historyRecyclerView);
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new HistoryDatabaseHelper(this);
        allMatchHistories = dbHelper.getAllMatchHistories();

        historyAdapter = new HistoryAdapter(allMatchHistories, this);
        historyRecyclerView.setAdapter(historyAdapter);

        Button allFilterButton = findViewById(R.id.allFilterButton);
        allFilterButton.setOnClickListener(v -> filterHistory("all"));

        Button playerXFilterButton = findViewById(R.id.playerXFilterButton);
        playerXFilterButton.setOnClickListener(v -> filterHistory("Player X"));

        Button playerOFilterButton = findViewById(R.id.playerOFilterButton);
        playerOFilterButton.setOnClickListener(v -> filterHistory("Player O"));

        Button pvpFilterButton = findViewById(R.id.pvpFilterButton);
        pvpFilterButton.setOnClickListener(v -> filterHistory("PvP"));

        FloatingActionButton clearHistoryButton = findViewById(R.id.clearHistoryButton);
        clearHistoryButton.setOnClickListener(v -> showClearHistoryConfirmationDialog());
    }

    @Override
    public void onItemClick(MatchHistory matchHistory) {
        Intent intent = new Intent(this, HistoryDetailsActivity.class);
        intent.putExtra("matchHistory", new Gson().toJson(matchHistory));
        startActivity(intent);
    }

    private void filterHistory(String filter) {
        List<MatchHistory> filteredList = new ArrayList<>();
        if (filter.equals("all")) {
            filteredList.addAll(allMatchHistories);
        } else {
            for (MatchHistory history : allMatchHistories) {
                if (history.getWinner().equals(filter) || history.getMode().equals(filter)) {
                    filteredList.add(history);
                }
            }
        }
        historyAdapter = new HistoryAdapter(filteredList, this);
        historyRecyclerView.setAdapter(historyAdapter);
    }

    private void showClearHistoryConfirmationDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_premium_confirm);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        TextView dialogTitle = dialog.findViewById(R.id.dialogTitle);
        TextView dialogMessage = dialog.findViewById(R.id.dialogMessage);
        Button yesButton = dialog.findViewById(R.id.yesButton);
        Button noButton = dialog.findViewById(R.id.noButton);

        dialogTitle.setText("Clear History");
        dialogMessage.setText("Are you sure you want to clear all match history?");

        yesButton.setOnClickListener(v -> {
            dbHelper.onUpgrade(dbHelper.getWritableDatabase(), 1, 2);
            allMatchHistories.clear();
            historyAdapter.notifyDataSetChanged();
            dialog.dismiss();
        });

        noButton.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}
