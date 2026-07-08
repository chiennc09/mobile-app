package com.example.tictactoeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.tictactoeapplication.utils.AuthUtils;

public class PreMatchOnlineActivity extends AppCompatActivity {

    private LinearLayout layoutMap3x3, layoutMap6x6, layoutMap9x9;
    private Button btnStartOnlineGame;
    private TextView tvSelectedOptions;
    private ImageView btnBack;

    private String selectedMapSize = "3x3"; // Default
    private String selectedGameType = "basic"; // Fixed basic

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // CRITICAL: Check authentication before proceeding
        if (!AuthUtils.checkAuthAndRedirect(this, "Bạn cần đăng nhập để chơi online!")) {
            finish(); // Close this activity if not authenticated
            return;
        }

        setContentView(R.layout.activity_pre_match_online);

        initViews();
        setupListeners();
        updateSelectedOptions();
    }

    private void initViews() {
        layoutMap3x3 = findViewById(R.id.layoutMap3x3);
        layoutMap6x6 = findViewById(R.id.layoutMap6x6);
        layoutMap9x9 = findViewById(R.id.layoutMap9x9);
        btnStartOnlineGame = findViewById(R.id.btnStartOnlineGame);
        tvSelectedOptions = findViewById(R.id.tvSelectedOptions);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        // Cho phép chọn map 3x3, 6x6, 9x9
        layoutMap3x3.setOnClickListener(v -> {
            selectedMapSize = "3x3";
            updateSelectedOptions();
        });

        layoutMap6x6.setOnClickListener(v -> {
            selectedMapSize = "6x6";
            updateSelectedOptions();
        });

        layoutMap9x9.setOnClickListener(v -> {
            selectedMapSize = "9x9";
            updateSelectedOptions();
        });

        btnStartOnlineGame.setOnClickListener(v -> startOnlineGame());
    }

    private void updateSelectedOptions() {
        tvSelectedOptions.setText("Đã chọn: Map " + selectedMapSize + " - Basic XO");
    }

    private void startOnlineGame() {
        // Chuyển sang OnlineGameActivity
        Intent intent = new Intent(this, OnlineGameActivity.class);

        int mapSize = 3; // Default
        if ("6x6".equals(selectedMapSize)) {
            mapSize = 6;
        } else if ("9x9".equals(selectedMapSize)) {
            mapSize = 9;
        }

        intent.putExtra("MAP_SIZE", mapSize);
        intent.putExtra("GAME_TYPE", selectedGameType);
        startActivity(intent);
    }
}