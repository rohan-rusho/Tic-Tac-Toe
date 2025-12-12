package com.sakiba_dola.tictactoe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<MatchHistory> matchHistories;
    private OnHistoryItemClickListener listener;

    public interface OnHistoryItemClickListener {
        void onItemClick(MatchHistory matchHistory);
    }

    public HistoryAdapter(List<MatchHistory> matchHistories, OnHistoryItemClickListener listener) {
        this.matchHistories = matchHistories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        MatchHistory currentMatch = matchHistories.get(position);

        if (currentMatch.getWinner().equals("Draw")) {
            holder.winnerTextView.setText("It's a Draw!");
        } else {
            holder.winnerTextView.setText(currentMatch.getWinner() + " Wins!");
        }

        if (currentMatch.getMode().equals("PvP")) {
            holder.player2Icon.setImageResource(R.drawable.ic_player_o);
        } else {
            holder.player2Icon.setImageResource(R.drawable.ic_bot);
        }

        if (currentMatch.getDifficulty().equals("N/A")) {
            holder.difficultyTextView.setVisibility(View.GONE);
        } else {
            holder.difficultyTextView.setVisibility(View.VISIBLE);
            holder.difficultyTextView.setText(currentMatch.getDifficulty());
        }

        holder.dateTextView.setText(currentMatch.getDate());
        holder.itemView.setOnClickListener(v -> listener.onItemClick(currentMatch));
    }

    @Override
    public int getItemCount() {
        return matchHistories.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        ImageView player1Icon, player2Icon;
        TextView winnerTextView, difficultyTextView, dateTextView;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            player1Icon = itemView.findViewById(R.id.player1Icon);
            player2Icon = itemView.findViewById(R.id.player2Icon);
            winnerTextView = itemView.findViewById(R.id.winnerTextView);
            difficultyTextView = itemView.findViewById(R.id.difficultyTextView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
        }
    }
}