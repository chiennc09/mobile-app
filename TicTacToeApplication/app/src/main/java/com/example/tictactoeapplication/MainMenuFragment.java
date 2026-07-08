package com.example.tictactoeapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.tictactoeapplication.controller.GameFragment;
import com.example.tictactoeapplication.services.AuthService;

public class MainMenuFragment extends Fragment {

    private ImageView imageViewMap;
    private TextView textMapName, textMapDescription;
    private ImageButton btnPreviousMap, btnNextMap;
    private Button btnVsFriends, btnVsAI, btnStartGame, btnBasicXO, btnGobbletsXO;
    private LinearLayout difficultyContainer;
    private RadioGroup rgDifficulty;
    // ------------------------------------

    private String selectedXOmode = "basic"; // mặc định
    private AuthService authService;


    private int[] mapImages = {
            R.drawable.map3x3,
            R.drawable.map6x6,
            R.drawable.map9x9,
            R.drawable.map11x11
    };

    private String[] mapNames = {
            "Map 3x3",
            "Map 6x6",
            "Map 9x9",
            "Map 11x11"
    };

    private String[] mapDescriptions = {
            "Bản đồ cơ bản",
            "Bản đồ mở rộng 6x6",
            "Bản đồ lớn 9x9",
            "Bản đồ cực lớn 11x11"
    };

    private int currentMapIndex = 0;
    private String selectedGameMode = "friends";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_pre_match, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authService = new AuthService(requireContext());

        imageViewMap = view.findViewById(R.id.imageViewMap);
        textMapName = view.findViewById(R.id.textMapName);
        textMapDescription = view.findViewById(R.id.textMapDescription);
        btnPreviousMap = view.findViewById(R.id.btnPreviousMap);
        btnNextMap = view.findViewById(R.id.btnNextMap);
        btnVsFriends = view.findViewById(R.id.btnVsFriends);
        btnVsAI = view.findViewById(R.id.btnVsAI);
        btnStartGame = view.findViewById(R.id.btnStartGame);
        btnBasicXO = view.findViewById(R.id.btnBasicXO);
        btnGobbletsXO = view.findViewById(R.id.btnGobbletsXO);

        difficultyContainer = view.findViewById(R.id.difficultyContainer);
        rgDifficulty = view.findViewById(R.id.rgDifficulty);
        // -------------------------

        view.findViewById(R.id.btnBackToMain).setOnClickListener(v -> {
            if (getActivity() != null) getActivity().onBackPressed();
        });

        btnPreviousMap.setOnClickListener(v -> {
            currentMapIndex = (currentMapIndex - 1 + mapImages.length) % mapImages.length;
            updateMapDisplay();
        });

        btnNextMap.setOnClickListener(v -> {
            currentMapIndex = (currentMapIndex + 1) % mapImages.length;
            updateMapDisplay();
        });

        btnVsFriends.setOnClickListener(v -> {
            selectedGameMode = "friends";
            updateGameModeButtons();
        });

        btnVsAI.setOnClickListener(v -> {
            selectedGameMode = "ai";
            updateGameModeButtons();
        });

        btnBasicXO.setOnClickListener(v -> {
            selectedXOmode = "basic";
            updateXOmodeButtons();
        });

        btnGobbletsXO.setOnClickListener(v -> {
            selectedXOmode = "gobblet";
            updateXOmodeButtons();
        });

        btnStartGame.setOnClickListener(v -> startGame());

        // Cập nhật giao diện lần đầu
        updateMapDisplay();
        updateGameModeButtons();
        updateXOmodeButtons(); // đảm bảo nút được cập nhật
    }

    private void updateXOmodeButtons() {
        if ("basic".equals(selectedXOmode)) {
            btnBasicXO.setBackgroundResource(R.drawable.button_primary_selector);
            btnBasicXO.setTextColor(getResources().getColor(R.color.button_text));
            btnGobbletsXO.setBackgroundResource(R.drawable.button_secondary_selector);
            btnGobbletsXO.setTextColor(getResources().getColor(R.color.primary_text));
        } else {
            btnGobbletsXO.setBackgroundResource(R.drawable.button_primary_selector);
            btnGobbletsXO.setTextColor(getResources().getColor(R.color.button_text));
            btnBasicXO.setBackgroundResource(R.drawable.button_secondary_selector);
            btnBasicXO.setTextColor(getResources().getColor(R.color.primary_text));
        }
    }

    private void updateMapDisplay() {
        imageViewMap.setImageResource(mapImages[currentMapIndex]);
        textMapName.setText(mapNames[currentMapIndex]);
        textMapDescription.setText(mapDescriptions[currentMapIndex]);
    }

    private void updateGameModeButtons() {
        if ("friends".equals(selectedGameMode)) {
            btnVsFriends.setBackgroundResource(R.drawable.button_primary_selector);
            btnVsFriends.setTextColor(getResources().getColor(R.color.button_text));
            btnVsAI.setBackgroundResource(R.drawable.button_secondary_selector);
            btnVsAI.setTextColor(getResources().getColor(R.color.primary_text));
            // Ẩn lựa chọn độ khó khi chơi với bạn bè
            difficultyContainer.setVisibility(View.GONE);
        } else { // Chế độ "ai"
            btnVsFriends.setBackgroundResource(R.drawable.button_secondary_selector);
            btnVsFriends.setTextColor(getResources().getColor(R.color.primary_text));
            btnVsAI.setBackgroundResource(R.drawable.button_primary_selector);
            btnVsAI.setTextColor(getResources().getColor(R.color.button_text));
            // Hiện lựa chọn độ khó khi chơi với AI
            difficultyContainer.setVisibility(View.VISIBLE);
        }
    }

    private void startGame() {
        int mapSize = getMapSize(currentMapIndex);

        if (mapSize > 3 && "gobblet".equals(selectedXOmode)) {
            Toast.makeText(getContext(), "Chế độ Gobblet cho map lớn đang phát triển!", Toast.LENGTH_SHORT).show();
            return;
        }

        Bundle bundle = new Bundle();
        bundle.putInt("MAP_SIZE", mapSize);
        bundle.putString("XO_MODE", selectedXOmode);
        bundle.putString("GAME_MODE", selectedGameMode);

        // --- Lấy giá trị độ khó từ RadioGroup ---
        if ("ai".equals(selectedGameMode)) {
            bundle.putBoolean("VS_COMPUTER", true);

            int selectedDifficulty = 1;
            int checkedId = rgDifficulty.getCheckedRadioButtonId();

            if (checkedId == R.id.rbEasy) {
                selectedDifficulty = 0; // Dễ
            } else if (checkedId == R.id.rbMedium) {
                selectedDifficulty = 1; // Trung Bình
            } else if (checkedId == R.id.rbHard) {
                selectedDifficulty = 2; // Khó
            }

            bundle.putInt("DIFFICULTY", selectedDifficulty);
        }
        // ------------------------------------------

        GameFragment gameFragment = new GameFragment();
        gameFragment.setArguments(bundle);

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateTo(gameFragment, true);
        }
    }

    private int getMapSize(int mapIndex) {
        switch (mapIndex) {
            case 0: return 3;
            case 1: return 6;
            case 2: return 9;
            case 3: return 11;
            default: return 3;
        }
    }
}