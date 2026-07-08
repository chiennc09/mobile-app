package com.example.tictactoeapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tictactoeapplication.adapters.LeaderboardAdapter;
import com.example.tictactoeapplication.services.UserStatsService;

import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    private ImageView btnBack;
    private ProgressBar progressBar;
    private ScrollView scrollContent;
    private RecyclerView recyclerViewTop5;
    private TextView textCurrentPlayerRank;
    private TextView textCurrentPlayerUsername;
    private TextView textCurrentPlayerScore;
    private TextView textCurrentPlayerGamesPlayed;
    private TextView textCurrentPlayerWinRate;
    private TextView textCurrentPlayerRankName;

    private UserStatsService userStatsService;
    private LeaderboardAdapter leaderboardAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        userStatsService = new UserStatsService(this);

        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadData();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
        scrollContent = findViewById(R.id.scrollContent);
        recyclerViewTop5 = findViewById(R.id.recyclerViewTop5);
        textCurrentPlayerRank = findViewById(R.id.textCurrentPlayerRank);
        textCurrentPlayerUsername = findViewById(R.id.textCurrentPlayerUsername);
        textCurrentPlayerScore = findViewById(R.id.textCurrentPlayerScore);
        textCurrentPlayerGamesPlayed = findViewById(R.id.textCurrentPlayerGamesPlayed);
        textCurrentPlayerWinRate = findViewById(R.id.textCurrentPlayerWinRate);
        textCurrentPlayerRankName = findViewById(R.id.textCurrentPlayerRankName);
    }

    private void setupRecyclerView() {
        leaderboardAdapter = new LeaderboardAdapter();
        recyclerViewTop5.setAdapter(leaderboardAdapter);
        recyclerViewTop5.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadData() {
        showLoading(true);
        
        // Load leaderboard data
        userStatsService.getLeaderboard(new UserStatsService.LeaderboardCallback() {
            @Override
            public void onSuccess(List<UserStatsService.LeaderboardItem> leaderboard) {
                leaderboardAdapter.setLeaderboard(leaderboard);
                loadCurrentUserProfile();
            }

            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(LeaderboardActivity.this, "Lỗi tải bảng xếp hạng: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadCurrentUserProfile() {
        userStatsService.getMyProfile(new UserStatsService.UserProfileCallback() {
            @Override
            public void onSuccess(UserStatsService.UserProfile userProfile) {
                updateCurrentPlayerUI(userProfile);
                showLoading(false);
            }

            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(LeaderboardActivity.this, "Lỗi tải thông tin cá nhân: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateCurrentPlayerUI(UserStatsService.UserProfile userProfile) {
        // Sử dụng rank number từ API response
        String rankDisplay = "#" + userProfile.rankNumber;
        
        textCurrentPlayerRank.setText(rankDisplay);
        textCurrentPlayerUsername.setText(userProfile.username);
        textCurrentPlayerScore.setText(String.valueOf(userProfile.score));
        textCurrentPlayerGamesPlayed.setText(String.valueOf(userProfile.gamesPlayed));
        textCurrentPlayerWinRate.setText(userProfile.winRate + "%");
        textCurrentPlayerRankName.setText("Hạng " + userProfile.rankNumber); // Hiển thị rank number thay vì rank name
    }

    private void showLoading(boolean show) {
        if (show) {
            progressBar.setVisibility(View.VISIBLE);
            scrollContent.setVisibility(View.GONE);
        } else {
            progressBar.setVisibility(View.GONE);
            scrollContent.setVisibility(View.VISIBLE);
        }
    }
}