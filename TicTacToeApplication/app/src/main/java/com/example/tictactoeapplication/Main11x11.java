package com.example.tictactoeapplication;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tictactoeapplication.utils.AuthUtils;

public class Main11x11 extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Lấy game mode từ intent
        String gameMode = getIntent().getStringExtra("GAME_MODE");
        if (gameMode == null) gameMode = "friends"; // Default to offline mode
        
        // Chỉ kiểm tra auth cho chế độ online
        if ("online".equals(gameMode)) {
            if (!AuthUtils.checkAuthAndRedirect(this, "Bạn cần đăng nhập để chơi game 11x11 online!")) {
                finish();
                return;
            }
        }
        
        setContentView(R.layout.activity_main11x11);
        // Không gắn fragment ở đây!
    }
}
