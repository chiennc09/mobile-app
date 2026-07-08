package com.example.tictactoeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tictactoeapplication.services.AuthService;

// Activity xử lý màn hình menu sau khi đăng nhập thành công
public class LoggedInMenuActivity extends AppCompatActivity {

    private TextView textWelcomeTitle;
    private Button btnPlayOnline;
    private Button btnPlayOffline;
    private Button btnLeaderboard;
    private ImageView btnBack;
    private ImageView btnLogout;
    private String username;
    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logged_in_menu);

        authService = new AuthService(this); // Khởi tạo AuthService

        // Lấy username từ Intent
        username = getIntent().getStringExtra("USERNAME");
        if (username == null || username.isEmpty()) {
            username = "Người Dùng"; // Fallback
        }

        initViews();
        setupClickListeners();

        // Cập nhật tiêu đề chào mừng
        textWelcomeTitle.setText("Chào mừng, " + username + "!");
    }

    private void initViews() {
        textWelcomeTitle = findViewById(R.id.textWelcomeTitle);
        btnPlayOnline = findViewById(R.id.btnPlayOnline);
        btnPlayOffline = findViewById(R.id.btnPlayOffline);
        btnLeaderboard = findViewById(R.id.btnLeaderboard);
        btnBack = findViewById(R.id.btnBack);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setupClickListeners() {
        // Nút Back
        btnBack.setOnClickListener(v -> finish());
        // Nút Logout
        btnLogout.setOnClickListener(v -> {
            authService.logout();
            Intent intent = new Intent(LoggedInMenuActivity.this, MainActivity.class);
            intent.putExtra("SHOW_WELCOME", true);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        // 1. Chơi Online (Để xử lý sau)
        btnPlayOnline.setOnClickListener(v -> {
            Intent intent = new Intent(this, PreMatchOnlineActivity.class);
            startActivity(intent);
        });

        // 2. Chơi Offline -> Chuyển đến PreMatchActivity
        btnPlayOffline.setOnClickListener(v -> {
            // SỬA: Thay thế Class.forName() bằng gọi trực tiếp PreMatchActivity.class
            Intent intent = new Intent(LoggedInMenuActivity.this, PreMatchActivity.class);
            startActivity(intent);
        });

        // 3. Bảng Xếp Hạng -> Chuyển đến LeaderboardActivity
        btnLeaderboard.setOnClickListener(v -> {
            Intent intent = new Intent(LoggedInMenuActivity.this, LeaderboardActivity.class);
            startActivity(intent);
        });
    }
}
