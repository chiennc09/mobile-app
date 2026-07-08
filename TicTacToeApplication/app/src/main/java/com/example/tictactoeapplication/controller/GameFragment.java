package com.example.tictactoeapplication.controller;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.tictactoeapplication.R;
import com.example.tictactoeapplication.PreMatchActivity;
import com.example.tictactoeapplication.LoggedInMenuActivity; // Sửa lại import đúng tên activity
import androidx.lifecycle.Observer;

public class GameFragment extends Fragment {

    private static final String ARG_MAP_SIZE = "MAP_SIZE";
    private static final String ARG_XO_MODE = "XO_MODE";
    private int mapSize = 3;
    private GameViewModel.GameMode gameMode = GameViewModel.GameMode.BASIC;
    private View[][] boardCells; // Đổi từ ImageView[][] thành View[][]
    private GameViewModel viewModel;
    private ImageView btnBackGame, btnRestart;
    private TextView playerTurnText, tvXScore, tvOScore;
    private AlertDialog resultDialog;
    // Quân X
    private ImageView xSmall, xMedium, xLarge;
    // Quân O
    private ImageView oSmall, oMedium, oLarge;
    // Đếm X
    private TextView tvXSmallCount, tvXMediumCount, tvXLargeCount;
    // Đếm O
    private TextView tvOSmallCount, tvOMediumCount, tvOLargeCount;
    private int selectedSize = -1;       // 0 = nhỏ, 1 = vừa, 2 = lớn
    private String selectedPlayer = "";  // "X" hoặc "O"


    public static GameFragment newInstance(int mapSize, String xoMode) {
        GameFragment fragment = new GameFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_MAP_SIZE, mapSize);
        args.putString(ARG_XO_MODE, xoMode);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(GameViewModel.class);

        if (getArguments() != null) {
            mapSize = getArguments().getInt(ARG_MAP_SIZE, 3);
            String xoMode = getArguments().getString(ARG_XO_MODE, "basic");

            gameMode = xoMode.equals("gobblet")
                    ? GameViewModel.GameMode.GOBBLET
                    : GameViewModel.GameMode.BASIC;

            viewModel.setGameMode(gameMode);
            boolean isVsComputer = getArguments().getBoolean("VS_COMPUTER", false);
            if(isVsComputer) {
                int difficulty = getArguments().getInt("DIFFICULTY", 1);
                viewModel.setupVsComputer(true, difficulty);
            }
            viewModel.startGame(mapSize);
        }

        int layoutId = R.layout.activity_main3x3;
        if (mapSize == 6) layoutId = R.layout.activity_main6x6;
        else if (mapSize == 9) layoutId = R.layout.activity_main9x9;
        else if (mapSize == 11) layoutId = R.layout.activity_main11x11;

        return inflater.inflate(layoutId, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        boardCells = new View[mapSize][mapSize]; // Đổi từ ImageView thành View

        // Sửa ánh xạ playerTurnText cho đúng layout
        if (mapSize == 3) {
            playerTurnText = view.findViewById(R.id.turn);
        } else {
            playerTurnText = view.findViewById(R.id.playerTurnText);
        }
        btnBackGame = view.findViewById(R.id.btnBackGame);
        btnRestart = view.findViewById(R.id.btnRestart);
        tvXScore = view.findViewById(R.id.tvUserScore);
        tvOScore = view.findViewById(R.id.tvRobotScore);

        for (int i = 0; i < mapSize; i++) {
            for (int j = 0; j < mapSize; j++) {
                String cellId = "cell_" + i + "_" + j;
                int resId = getResources().getIdentifier(cellId, "id", requireActivity().getPackageName());
                boardCells[i][j] = view.findViewById(resId);
                final int row = i, col = j;
                boardCells[i][j].setOnClickListener(v -> onSquareClicked(row, col));
            }
        }

        btnRestart.setOnClickListener(v -> handleGameEnd("none"));
        btnBackGame.setOnClickListener(v -> {
            // Kiểm tra xem có đến từ PreMatchActivity không
            String parentActivity = null;
            if (getArguments() != null) {
                parentActivity = getArguments().getString("PARENT_ACTIVITY");
            }

            if ("PreMatchActivity".equals(parentActivity)) {
                // Quay về PreMatchActivity
                Intent intent = new Intent(getActivity(), PreMatchActivity.class);
                startActivity(intent);
                getActivity().finish();
            } else {
                // Quay về fragment trước đó (logic cũ)
                if (getActivity() != null) getActivity().getSupportFragmentManager().popBackStack();
            }
        });

        // Nếu là GOBBLET → ánh xạ chọn quân
        if (gameMode == GameViewModel.GameMode.GOBBLET) {
            xSmall = view.findViewById(R.id.x_small);
            xMedium = view.findViewById(R.id.x_medium);
            xLarge = view.findViewById(R.id.x_large);
            oSmall = view.findViewById(R.id.o_small);
            oMedium = view.findViewById(R.id.o_medium);
            oLarge = view.findViewById(R.id.o_large);

            // Lắng nghe chọn quân X
            xSmall.setOnClickListener(v -> {
                selectedPlayer = "X";
                selectedSize = 0;
                highlightSelected(xSmall);
            });
            xMedium.setOnClickListener(v -> {
                selectedPlayer = "X";
                selectedSize = 1;
                highlightSelected(xMedium);
            });
            xLarge.setOnClickListener(v -> {
                selectedPlayer = "X";
                selectedSize = 2;
                highlightSelected(xLarge);
            });

            // Lắng nghe chọn quân O
            oSmall.setOnClickListener(v -> {
                selectedPlayer = "O";
                selectedSize = 0;
                highlightSelected(oSmall);
            });
            oMedium.setOnClickListener(v -> {
                selectedPlayer = "O";
                selectedSize = 1;
                highlightSelected(oMedium);
            });
            oLarge.setOnClickListener(v -> {
                selectedPlayer = "O";
                selectedSize = 2;
                highlightSelected(oLarge);
            });

            //X
            tvXSmallCount = view.findViewById(R.id.tvXSmallCount);
            tvXMediumCount = view.findViewById(R.id.tvXMediumCount);
            tvXLargeCount = view.findViewById(R.id.tvXLargeCount);

            //O
            tvOSmallCount = view.findViewById(R.id.tvOSmallCount);
            tvOMediumCount = view.findViewById(R.id.tvOMediumCount);
            tvOLargeCount = view.findViewById(R.id.tvOLargeCount);
        }

        // Ẩn layout pocket nếu là Basic
        View pocketContainer = view.findViewById(R.id.remainingLayout);
        if (gameMode == GameViewModel.GameMode.BASIC && pocketContainer != null) {
            pocketContainer.setVisibility(View.GONE);
        } else if (pocketContainer != null) {
            pocketContainer.setVisibility(View.VISIBLE);
        }
        startNewGame();
        viewModel.getBoardTick().observe(getViewLifecycleOwner(), new Observer<Integer>() {
            @Override public void onChanged(Integer t) { updateUI(); }
        });

    }

    private void startNewGame() {
        viewModel.startGame(mapSize);
        for (int i = 0; i < mapSize; i++)
            for (int j = 0; j < mapSize; j++)
                clearCellDisplay(boardCells[i][j]); // Sử dụng helper method thay vì setImageDrawable()
        updateUI();
    }

    //Hàm đặt quân khi bấm ô trong map
    private void onSquareClicked(int row, int col) {
        if (viewModel.isGameOver) return;

        if (gameMode == GameViewModel.GameMode.BASIC) {
            // Basic XO: chỉ cần đúng lượt, size mặc định = 0
            boolean success = viewModel.performMove(row, col, 0);
            if (!success) {
                Toast.makeText(getContext(), "Ô này đã có quân rồi!", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Gobblet XO: phải chọn quân
            if (selectedSize == -1 || selectedPlayer.isEmpty()) {
                Toast.makeText(getContext(), "Hãy chọn quân trước!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!selectedPlayer.equals(viewModel.game.getCurrentPlayer())) {
                Toast.makeText(getContext(), "Không phải lượt của " + selectedPlayer, Toast.LENGTH_SHORT).show();
                return;
            }
            boolean success = viewModel.performMove(row, col, selectedSize);
            if (!success) {
                Toast.makeText(getContext(), "Nước đi không hợp lệ!", Toast.LENGTH_SHORT).show();
            }
            selectedSize = -1;
            selectedPlayer = "";
        }

        updateUI();
    }

    private void updateUI() {
        String[][] squares = viewModel.game.getSquares();
        int[][] sizes = viewModel.game.getSizeBoard();

        for (int i = 0; i < mapSize; i++) {
            for (int j = 0; j < mapSize; j++) {
                String value = squares[i][j]; // lấy từ viewModel
                if (value == null) {
                    clearCellDisplay(boardCells[i][j]); // ô trống
                } else {
                    int size = sizes[i][j];
                    if (gameMode == GameViewModel.GameMode.BASIC) {
                        // Basic XO: chỉ có 1 loại X hoặc O
                        if (value.equals("X"))
                            setCellDisplay(boardCells[i][j], R.drawable.x_small, "X");
                        else setCellDisplay(boardCells[i][j], R.drawable.o_small, "O");
                    } else {
                        // Gobblet XO: theo size
                        if (value.equals("X")) {
                            if (size == 0) setCellDisplay(boardCells[i][j], R.drawable.x_small, "X");
                            else if (size == 1)
                                setCellDisplay(boardCells[i][j], R.drawable.x_medium, "X");
                            else if (size == 2)
                                setCellDisplay(boardCells[i][j], R.drawable.x_large, "X");
                        } else if (value.equals("O")) {
                            if (size == 0) setCellDisplay(boardCells[i][j], R.drawable.o_small, "O");
                            else if (size == 1)
                                setCellDisplay(boardCells[i][j], R.drawable.o_medium, "O");
                            else if (size == 2)
                                setCellDisplay(boardCells[i][j], R.drawable.o_large, "O");
                        }
                    }
                }
            }
        }

        // Chỉ update số quân còn lại khi là Gobblet
        if (gameMode == GameViewModel.GameMode.GOBBLET) {
            tvXSmallCount.setText(String.valueOf(viewModel.game.pocketX.getNumberOfSize(0)));
            tvXMediumCount.setText(String.valueOf(viewModel.game.pocketX.getNumberOfSize(1)));
            tvXLargeCount.setText(String.valueOf(viewModel.game.pocketX.getNumberOfSize(2)));

            tvOSmallCount.setText(String.valueOf(viewModel.game.pocketO.getNumberOfSize(0)));
            tvOMediumCount.setText(String.valueOf(viewModel.game.pocketO.getNumberOfSize(1)));
            tvOLargeCount.setText(String.valueOf(viewModel.game.pocketO.getNumberOfSize(2)));

            // ví dụ disable quân khi hết
            if (viewModel.game.pocketX.getNumberOfSize(0) == 0) xSmall.setAlpha(0.3f);
            if (viewModel.game.pocketX.getNumberOfSize(1) == 0) xMedium.setAlpha(0.3f);
            if (viewModel.game.pocketX.getNumberOfSize(2) == 0) xLarge.setAlpha(0.3f);

            if (viewModel.game.pocketO.getNumberOfSize(0) == 0) oSmall.setAlpha(0.3f);
            if (viewModel.game.pocketO.getNumberOfSize(1) == 0) oMedium.setAlpha(0.3f);
            if (viewModel.game.pocketO.getNumberOfSize(2) == 0) oLarge.setAlpha(0.3f);
        }

        if (viewModel.isGameOver) {
            String winner = viewModel.game.getWinner();
            if (winner.equals("N/A")) {
                showResultDialog("Hòa!", R.drawable.ic_draw);
            } else if (winner.equals("X")) {
                showResultDialog("Player 1 thắng!", R.drawable.ic_win);
            } else if (winner.equals("O")) {
                showResultDialog("Player 2 thắng!", R.drawable.ic_win);
            } else {
                showResultDialog(winner + " thắng!", R.drawable.ic_win);
            }
            setBoardEnabled(false);
        } else {
            playerTurnText.setText("Lượt của: " + viewModel.game.getCurrentPlayer());
            setBoardEnabled(true);
        }
        if (tvXScore != null) tvXScore.setText("Score : " + viewModel.getXScore());
        if (tvOScore != null) tvOScore.setText("Score : " + viewModel.getOScore());

    }

    private void showResultDialog(String resultText, int iconRes) {
        if (resultDialog != null && resultDialog.isShowing()) return;

        View dialogView = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_game_result, null);
        TextView tvResult = dialogView.findViewById(R.id.tvResult);
        ImageView ivResult = dialogView.findViewById(R.id.ivResult);
        ImageView btnRestartDialog = dialogView.findViewById(R.id.btnRestartDialog);
        ImageView btnHomeDialog = dialogView.findViewById(R.id.btnHomeDialog); // ánh xạ nút Home

        tvResult.setText(resultText);
        ivResult.setImageResource(iconRes);

        btnRestartDialog.setOnClickListener(v -> {
            if (resultDialog != null) resultDialog.dismiss();

            if (!resultText.contains("Hòa")) {
                if (resultText.contains("Player 1") || resultText.equals("X thắng!")) {
                    handleGameEnd("X");
                } else if (resultText.contains("Player 2") || resultText.equals("O thắng!")) {
                    handleGameEnd("O");
                }
            } else {
                startNewGame(); // Hòa thì chỉ reset bàn
            }
        });

        btnHomeDialog.setOnClickListener(v -> {
            if (resultDialog != null) resultDialog.dismiss();
            // Reset dữ liệu trận đấu
            viewModel.resetGameData();
            // Chuyển về LoggedInMenuActivity
            Intent intent = new Intent(getActivity(), LoggedInMenuActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            if (getActivity() != null) getActivity().finish();
        });

        resultDialog = new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();
        resultDialog.show();

        if (resultDialog.getWindow() != null) {
            resultDialog.getWindow()
                    .setBackgroundDrawableResource(android.R.color.transparent);
        }
    }



    private void setBoardEnabled(boolean isEnabled) {
        for (int i = 0; i < mapSize; i++)
            for (int j = 0; j < mapSize; j++)
                boardCells[i][j].setEnabled(isEnabled);
    }

    //Highlight quân cờ được chọn
    private void highlightSelected(ImageView selected) {
        resetAlphaIfAvailable(xSmall, viewModel.game.pocketX.getNumberOfSize(0));
        resetAlphaIfAvailable(xMedium, viewModel.game.pocketX.getNumberOfSize(1));
        resetAlphaIfAvailable(xLarge, viewModel.game.pocketX.getNumberOfSize(2));
        resetAlphaIfAvailable(oSmall, viewModel.game.pocketO.getNumberOfSize(0));
        resetAlphaIfAvailable(oMedium, viewModel.game.pocketO.getNumberOfSize(1));
        resetAlphaIfAvailable(oLarge, viewModel.game.pocketO.getNumberOfSize(2));

        // highlight quân được chọn
        selected.setAlpha(0.5f);
    }

    private void resetAlphaIfAvailable(ImageView view, int count) {
        if (count > 0) {
            view.setAlpha(1f);
        } else {
            view.setAlpha(0.3f); // hết quân thì mờ hẳn
        }
    }

    //Hảm xử lý endgame
    private void handleGameEnd(String winner) {
        if (winner.equals("X")) {
            viewModel.increaseXScore();
        } else if (winner.equals("O")) {
            viewModel.increaseOScore();
        }
        startNewGame();
    }

    // Helper method để set display cho cả ImageView và TextView
    private void setCellDisplay(View cell, int resourceId, String text) {
        if (cell instanceof ImageView) {
            ((ImageView) cell).setImageResource(resourceId);
        } else if (cell instanceof TextView) {
            ((TextView) cell).setText(text);
        }
    }

    private void clearCellDisplay(View cell) {
        if (cell instanceof ImageView) {
            ((ImageView) cell).setImageDrawable(null);
        } else if (cell instanceof TextView) {
            ((TextView) cell).setText("");
        }
    }

}
