package com.example.tictactoeapplication.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tictactoeapplication.R;
import com.example.tictactoeapplication.services.UserStatsService;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {

    private List<UserStatsService.LeaderboardItem> leaderboardItems = new ArrayList<>();

    public void setLeaderboard(List<UserStatsService.LeaderboardItem> items) {
        this.leaderboardItems = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_leaderboard, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserStatsService.LeaderboardItem item = leaderboardItems.get(position);
        
        // Set rank
        holder.textRank.setText("#" + item.rank);
        
        // Set username
        holder.textUsername.setText(item.username);
        
        // Set score
        holder.textScore.setText(String.valueOf(item.score));
        
        // Set rank name
        holder.textRankName.setText(item.rankName);
        
        // Show crown for top 3
        if (item.rank <= 3) {
            holder.imageCrown.setVisibility(View.VISIBLE);
            // Use existing win icon for all crowns
            holder.imageCrown.setImageResource(R.drawable.ic_win);
        } else {
            holder.imageCrown.setVisibility(View.GONE);
        }
        
        // Apply different styling for top ranks using existing colors
        if (item.rank == 1) {
            // Gold styling for 1st place using accent_yellow
            holder.textRank.setTextColor(holder.itemView.getContext().getColor(R.color.accent_yellow));
            holder.textUsername.setTextColor(holder.itemView.getContext().getColor(R.color.accent_yellow));
        } else if (item.rank == 2) {
            // Silver styling for 2nd place using secondary_text
            holder.textRank.setTextColor(holder.itemView.getContext().getColor(R.color.secondary_text));
            holder.textUsername.setTextColor(holder.itemView.getContext().getColor(R.color.secondary_text));
        } else if (item.rank == 3) {
            // Bronze styling for 3rd place using accent_orange
            holder.textRank.setTextColor(holder.itemView.getContext().getColor(R.color.accent_orange));
            holder.textUsername.setTextColor(holder.itemView.getContext().getColor(R.color.accent_orange));
        } else {
            // Default styling
            holder.textRank.setTextColor(holder.itemView.getContext().getColor(R.color.primary_text));
            holder.textUsername.setTextColor(holder.itemView.getContext().getColor(R.color.primary_text));
        }
    }

    @Override
    public int getItemCount() {
        return leaderboardItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textRank;
        TextView textUsername;
        TextView textScore;
        TextView textRankName;
        ImageView imageCrown;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textRank = itemView.findViewById(R.id.textRank);
            textUsername = itemView.findViewById(R.id.textUsername);
            textScore = itemView.findViewById(R.id.textScore);
            textRankName = itemView.findViewById(R.id.textRankName);
            imageCrown = itemView.findViewById(R.id.imageCrown);
        }
    }
}