package com.example.tictactoeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View; // Cần thiết cho View.GONE/VISIBLE
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout; // Cần thiết cho difficultyContainer
import android.widget.RadioGroup; // Cần thiết cho chọn độ khó
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PreMatchActivity extends AppCompatActivity {
    private static final String TAG = "PreMatchActivity";

    // Intent extras (đồng bộ với các Activity/GameFragment khác)
    private static final String EXTRA_GAME_MODE = "GAME_MODE";
    private static final String EXTRA_XO_MODE = "XO_MODE";
    private static final String EXTRA_MAP_SIZE = "MAP_SIZE";
    private static final String EXTRA_MAP_NAME = "MAP_NAME";
    private static final String EXTRA_VS_COMPUTER = "VS_COMPUTER";
    private static final String EXTRA_DIFFICULTY = "DIFFICULTY";

    // Views
    private ImageView imageViewMap;
    private TextView textMapName, textMapDescription;
    private ImageButton btnPreviousMap, btnNextMap;
    private Button btnVsFriends, btnVsAI, btnStartGame;
    private Button btnBasicXO, btnGobbletsXO;
    private LinearLayout difficultyContainer; // Container chứa RadioGroup độ khó
    private RadioGroup rgDifficulty; // Nhóm Radio Button độ khó

    // Trạng thái
    private int currentMapIndex = 0;
    private String selectedGameMode = "friends"; // "friends" (mặc định) hoặc "ai"
    private String selectedGameType = "basic"; // "basic" (mặc định) hoặc "gobblet"
    private String selectedDifficulty = "medium"; // "easy", "medium", "hard" (mặc định)

    // Map data arrays (đồng bộ với MainMenuFragment)
    private final int[] mapImages = {
        R.drawable.map3x3,
        R.drawable.map6x6,
        R.drawable.map9x9,
        R.drawable.map11x11,
    };

    private final int[] mapSizes = {
        3,
        6,
        9,
        11,
    };

    private final String[] mapNames = {
        "Map 3x3 (Cơ bản)",
        "Map 6x6 (Mở rộng)",
        "Map 9x9 (Chiến thuật)",
        "Map 11x11 (Đại chiến)",
    };

    private final String[] mapDescriptions = {
        "Bản đồ nhỏ, quyết định nhanh chóng.",
        "Bản đồ vừa, đòi hỏi phối hợp linh hoạt.",
        "Bản đồ lớn, chiến thuật đa dạng.",
        "Bản đồ cực lớn, dành cho bậc thầy cờ caro.",
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pre_match);

        initViews();
        setupListeners();

        // Khởi tạo trạng thái ban đầu
        updateMapDisplay();
        updateGameModeButtons();
        updateGameTypeButtons();
        // Mặc định ẩn container độ khó và chọn Medium
        difficultyContainer.setVisibility(View.GONE);
        if (rgDifficulty != null) {
            rgDifficulty.check(R.id.rbMedium);
        }

        // Nút Back
        findViewById(R.id.btnBackToMain).setOnClickListener(v -> finish());
    }

    private void initViews() {
        // Map Selection
        imageViewMap = findViewById(R.id.imageViewMap);
        textMapName = findViewById(R.id.textMapName);
        textMapDescription = findViewById(R.id.textMapDescription);
        btnPreviousMap = findViewById(R.id.btnPreviousMap);
        btnNextMap = findViewById(R.id.btnNextMap);

        // Game Mode (Vs Friends/Vs AI)
        btnVsFriends = findViewById(R.id.btnVsFriends);
        btnVsAI = findViewById(R.id.btnVsAI);

        // Game Type (Basic/Gobblet)
        btnBasicXO = findViewById(R.id.btnBasicXO);
        btnGobbletsXO = findViewById(R.id.btnGobbletsXO);

        // AI Difficulty (MỚI)
        difficultyContainer = findViewById(R.id.difficultyContainer); // Lấy LinearLayout
        rgDifficulty = findViewById(R.id.rgDifficulty); // Lấy RadioGroup

        // Start Button
        btnStartGame = findViewById(R.id.btnStartGame);
    }

    private void setupListeners() {
        // --- Map Navigation ---
        btnPreviousMap.setOnClickListener(v -> {
            currentMapIndex = (currentMapIndex - 1 + mapImages.length) % mapImages.length;
            updateMapDisplay();
        });

        btnNextMap.setOnClickListener(v -> {
            currentMapIndex = (currentMapIndex + 1) % mapImages.length;
            updateMapDisplay();
        });

        // --- Game Mode Selection (Vs Friends / Vs AI) ---
        btnVsFriends.setOnClickListener(v -> {
            selectedGameMode = "friends";
            difficultyContainer.setVisibility(View.GONE); // Ẩn chọn độ khó
            updateGameModeButtons();
        });

        btnVsAI.setOnClickListener(v -> {
            selectedGameMode = "ai";
            difficultyContainer.setVisibility(View.VISIBLE); // Hiện chọn độ khó
            updateGameModeButtons();
        });

        // --- Game Type Selection (Basic / Gobblet) ---
        btnBasicXO.setOnClickListener(v -> {
            selectedGameType = "basic";
            updateGameTypeButtons();
        });

        btnGobbletsXO.setOnClickListener(v -> {
            selectedGameType = "gobblet";
            updateGameTypeButtons();
        });

        // --- AI Difficulty Selection ---
        rgDifficulty.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbEasy) {
                selectedDifficulty = "easy";
            } else if (checkedId == R.id.rbMedium) {
                selectedDifficulty = "medium";
            } else if (checkedId == R.id.rbHard) {
                selectedDifficulty = "hard";
            }
        });

        // --- Start Game ---
        btnStartGame.setOnClickListener(v -> startGame());
    }

    private void updateMapDisplay() {
        imageViewMap.setImageResource(mapImages[currentMapIndex]);
        textMapName.setText(mapNames[currentMapIndex]);
        textMapDescription.setText(mapDescriptions[currentMapIndex]);
    }

    private void updateGameModeButtons() {
        // Logic đổi style cho Vs Friends và Vs AI
        boolean isFriendsSelected = selectedGameMode.equals("friends");

        // Cập nhật style cho Vs Friends
        btnVsFriends.setBackgroundResource(isFriendsSelected ? R.drawable.button_primary_selector : R.drawable.button_secondary_selector);
        // LƯU Ý: R.color.button_text và R.color.primary_text cần được định nghĩa
        btnVsFriends.setTextColor(getResources().getColor(isFriendsSelected ? R.color.button_text : R.color.primary_text));

        // Cập nhật style cho Vs AI
        btnVsAI.setBackgroundResource(!isFriendsSelected ? R.drawable.button_primary_selector : R.drawable.button_secondary_selector);
        btnVsAI.setTextColor(getResources().getColor(!isFriendsSelected ? R.color.button_text : R.color.primary_text));
    }

    private void updateGameTypeButtons() {
        // Logic đổi style cho Basic XO và Gobblet XO
        boolean isBasicSelected = selectedGameType.equals("basic");

        // Cập nhật style cho Basic XO
        btnBasicXO.setBackgroundResource(isBasicSelected ? R.drawable.button_primary_selector : R.drawable.button_secondary_selector);
        btnBasicXO.setTextColor(getResources().getColor(isBasicSelected ? R.color.button_text : R.color.primary_text));

        // Cập nhật style cho Gobblets XO
        btnGobbletsXO.setBackgroundResource(!isBasicSelected ? R.drawable.button_primary_selector : R.drawable.button_secondary_selector);
        btnGobbletsXO.setTextColor(getResources().getColor(!isBasicSelected ? R.color.button_text : R.color.primary_text));
    }

    private void startGame() {
        int mapSize = mapSizes[currentMapIndex];

        // Validation: Gobblet chỉ hỗ trợ map nhỏ
        if (mapSize > 3 && "gobblet".equals(selectedGameType)) {
            Toast.makeText(this, "Chế độ Gobblet cho map lớn đang phát triển!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Chuyển về MainActivity với GameFragment thay vì gọi trực tiếp Activity game
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(EXTRA_MAP_SIZE, mapSize);
        intent.putExtra(EXTRA_XO_MODE, selectedGameType);
        intent.putExtra(EXTRA_GAME_MODE, selectedGameMode);
        intent.putExtra("navigate_to", "game_fragment");
        intent.putExtra("PARENT_ACTIVITY", "PreMatchActivity");

        boolean isVsComputer = selectedGameMode.equals("ai");
        intent.putExtra(EXTRA_VS_COMPUTER, isVsComputer);

        if (isVsComputer) {
            intent.putExtra(EXTRA_DIFFICULTY, mapDifficultyToLevel(selectedDifficulty));
        }

        startActivity(intent);
        finish(); // Đóng PreMatchActivity
    }

    private int mapDifficultyToLevel(String difficulty) {
        switch (difficulty) {
            case "easy":
                return 0;
            case "hard":
                return 2;
            case "medium":
            default:
                return 1;
        }
    }
}
