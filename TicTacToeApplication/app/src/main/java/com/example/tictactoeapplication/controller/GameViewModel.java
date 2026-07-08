package com.example.tictactoeapplication.controller;

import androidx.lifecycle.ViewModel;
import com.example.tictactoeapplication.data.match.Pocket;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.LiveData;

public class GameViewModel extends ViewModel {

    public enum GameMode {
        BASIC,
        GOBBLET
    }
    private GameMode gameMode = GameMode.BASIC;

    public void setGameMode(GameMode mode) {
        this.gameMode = mode;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public GameState game;
    private int xScore = 0;
    private int oScore = 0;
    public boolean isGameOver = false;

    // Bắt đầu một game mới
    public void startGame(int mapSize) {
        this.game = new GameState(mapSize, gameMode);
        this.isGameOver = false;
    }

    public boolean vsComputer = false;
    private int computerLevel = 2; // 0=Easy, 1=Medium, 2=Hard
    private String computerName = "O"; // Máy sẽ đi quân O
    private boolean aiInProgress = false;

    private final MutableLiveData<Integer> boardTick = new MutableLiveData<>(0);
    public LiveData<Integer> getBoardTick() { return boardTick; }

    public void setupVsComputer(boolean enable, int level) {
        this.vsComputer = enable;
        this.computerLevel = Math.max(0, Math.min(level, 2));
    }

    // Thực hiện một nước đi
    public boolean performMove(int row, int col, int size) {
        if (isGameOver) return false;
        //ngăn người dùng bấm linh tinh nhưng vẫn cho phép AI đi.
        if (aiInProgress && !game.getCurrentPlayer().equals(computerName)) {
//            Toast.makeText(null, "Vui lòng chờ máy tính đi...", Toast.LENGTH_SHORT).show();
            return false;
        }

        boolean success = game.makeMove(row, col, size);
        if (success) {
            if (game.checkWinner(row, col)) {
                isGameOver = true;
            } else {
                if (gameMode == GameMode.GOBBLET) {
                    if (game.areBothPocketsEmpty()) {
                        game.setWinner("N/A");
                        isGameOver = true;
                    }
                } else if (gameMode == GameMode.BASIC) {
                    if (game.isBoardFull()) {
                        game.setWinner("N/A");
                        isGameOver = true;
                    }
                }
            }
        }
        if (success && !isGameOver) {
            maybeComputerMove();
        }
        if (success) {
            Integer t = boardTick.getValue() == null ? 0 : boardTick.getValue();
            boardTick.setValue(t + 1);
        }
        return success;
    }

    private void maybeComputerMove() {
        if (!vsComputer || isGameOver || aiInProgress) return;
        if (!game.getCurrentPlayer().equals(computerName)) return;

        aiInProgress = true;
        try {
            com.example.tictactoeapplication.computer.Computer computer =
                    com.example.tictactoeapplication.computer.ComputerFactory.create(computerLevel);

            com.example.tictactoeapplication.computer.BoardSnapshot.Mode mode =
                    (gameMode == GameMode.GOBBLET)
                            ? com.example.tictactoeapplication.computer.BoardSnapshot.Mode.GOBBLET
                            : com.example.tictactoeapplication.computer.BoardSnapshot.Mode.BASIC;

            int[] pX = null, pO = null;
            if (gameMode == GameMode.GOBBLET) {
                pX = new int[] {
                        game.pocketX.getNumberOfSize(0),
                        game.pocketX.getNumberOfSize(1),
                        game.pocketX.getNumberOfSize(2)
                };
                pO = new int[] {
                        game.pocketO.getNumberOfSize(0),
                        game.pocketO.getNumberOfSize(1),
                        game.pocketO.getNumberOfSize(2)
                };
            }

            com.example.tictactoeapplication.computer.BoardSnapshot snapshot =
                    new com.example.tictactoeapplication.computer.BoardSnapshot(
                            game.getSquares(),
                            game.getSizeBoard(),
                            game.getCurrentPlayer(),
                            mode,
                            pX,
                            pO
                    );

            // Chạy AI trên một luồng khác để không treo UI
            new Thread(() -> {
                com.example.tictactoeapplication.computer.AiMove best =
                        computer.findBestMove(snapshot);

                // Quay lại luồng chính để thực hiện nước đi
                if (best != null) {
                    // Dùng post để đảm bảo chạy trên luồng UI
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                        performMove(best.row, best.col, best.size);
                        aiInProgress = false; // Đặt lại sau khi AI đi xong
                    });
                } else {
                    aiInProgress = false;
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
            aiInProgress = false;
        }
    }



    public int getXScore() {
        return xScore;
    }

    public int getOScore() {
        return oScore;
    }

    public void increaseXScore() {
        xScore++;
    }

    public void increaseOScore() {
        oScore++;
    }

    public void resetGameData() {
        // Reset trạng thái game, điểm số, người chơi
        isGameOver = false;
        xScore = 0;
        oScore = 0;
        if (game != null) {
            startGame(game.getMapSize()); // Khởi tạo lại bàn cờ
        }
    }

    // -------------------------
    // Lớp GameState quản lý logic bàn cờ
    // -------------------------
    public static class GameState {
        private final int size;
        private final String[][] board;
        private String currentPlayer;
        private String winner = "";

        private final int[][] sizeBoard;     // -1 = trống, 0 = nhỏ, 1 = vừa, 2 = lớn
        final Pocket pocketX = new Pocket();
        final Pocket pocketO = new Pocket();
        private final GameMode mode;


        public GameState(int size, GameMode mode) {
            this.size = size;
            this.mode = mode;
            this.board = new String[size][size];
            this.currentPlayer = "X"; // X đi trước
            this.sizeBoard = new int[size][size];
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    this.sizeBoard[i][j] = -1;
                }
            }
        }

        // ===============================
        // BASIC XO: chỉ đặt quân vào ô trống
        // ===============================
        private boolean makeBasicMove(int row, int col) {
            if (board[row][col] != null) return false;
            board[row][col] = currentPlayer;
            sizeBoard[row][col] = 0; // không cần size, luôn là 0
            currentPlayer = currentPlayer.equals("X") ? "O" : "X";
            return true;
        }

        // ===============================
        // GOBBLET XO: cho phép đè quân nhỏ
        // ===============================
        private boolean makeGobbletMove(int row, int col, int size) {
            if (row < 0 || col < 0 || row >= this.size || col >= this.size) return false;

            Pocket pocket = currentPlayer.equals("X") ? pocketX : pocketO;
            if (pocket.getNumberOfSize(size) == 0) return false;

            if (board[row][col] == null) {
                pocket.useSize(size);
                board[row][col] = currentPlayer;
                sizeBoard[row][col] = size;
                currentPlayer = currentPlayer.equals("X") ? "O" : "X";
                return true;
            } else {
                String topOwner = board[row][col];
                int topSize = sizeBoard[row][col];

                if (currentPlayer.equals(topOwner)) return false;
                if (size <= topSize) return false;

                pocket.useSize(size);
                board[row][col] = currentPlayer;
                sizeBoard[row][col] = size;
                currentPlayer = currentPlayer.equals("X") ? "O" : "X";
                return true;
            }
        }

        // API chung gọi theo mode
        // ===============================
        public boolean makeMove(int row, int col, int size) {
            if (mode == GameMode.BASIC) {
                return makeBasicMove(row, col);
            } else {
                return makeGobbletMove(row, col, size);
            }
        }

        //kiểm tra hết quân
        public boolean areBothPocketsEmpty() {
            return pocketX.isEmpty() && pocketO.isEmpty();
        }

        public boolean checkWinner(int row, int col) {
            String lastPlayer = board[row][col];
            if (lastPlayer == null) return false;

            if (size == 3) {
                // Logic cũ cho map 3x3, giữ nguyên
                for (int i = 0; i < 3; i++) {
                    if (lastPlayer.equals(board[row][i])) { if (i == 2) { this.winner = lastPlayer; return true; } } else break;
                }
                for (int i = 0; i < 3; i++) {
                    if (lastPlayer.equals(board[i][col])) { if (i == 2) { this.winner = lastPlayer; return true; } } else break;
                }
                if (row == col) {
                    for (int i = 0; i < 3; i++) {
                        if (lastPlayer.equals(board[i][i])) { if (i == 2) { this.winner = lastPlayer; return true; } } else break;
                    }
                }
                if (row + col == 2) {
                    for (int i = 0; i < 3; i++) {
                        if (lastPlayer.equals(board[i][2 - i])) { if (i == 2) { this.winner = lastPlayer; return true; } } else break;
                    }
                }
                return false;

            } else {
                // LOGIC MỚI CHO MAP LỚN
                if (checkWinConditionLargeMap(row, col, lastPlayer)) {
                    this.winner = lastPlayer;
                    return true;
                }
                return false;
            }
        }

        // THAY THẾ HÀM checkFiveInRow CŨ BẰNG HÀM NÀY
        private boolean checkWinConditionLargeMap(int row, int col, String player) {
            // Kiểm tra 4 hướng: ngang, dọc, chéo chính, chéo phụ
            int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
            for (int[] dir : directions) {
                int count = 1;
                boolean openEnd1 = false;
                boolean openEnd2 = false;

                // Đếm về phía trước
                for (int i = 1; i < 5; i++) {
                    int r = row + i * dir[0];
                    int c = col + i * dir[1];
                    if (r >= 0 && r < size && c >= 0 && c < size && player.equals(board[r][c])) {
                        count++;
                    } else {
                        // Kiểm tra đầu chặn
                        if (r >= 0 && r < size && c >= 0 && c < size && board[r][c] == null) {
                            openEnd1 = true;
                        }
                        break;
                    }
                }

                // Đếm về phía sau
                for (int i = 1; i < 5; i++) {
                    int r = row - i * dir[0];
                    int c = col - i * dir[1];
                    if (r >= 0 && r < size && c >= 0 && c < size && player.equals(board[r][c])) {
                        count++;
                    } else {
                        // Kiểm tra đầu chặn
                        if (r >= 0 && r < size && c >= 0 && c < size && board[r][c] == null) {
                            openEnd2 = true;
                        }
                        break;
                    }
                }

                // Áp dụng luật thắng
                if (count >= 5) return true; // Thắng với 5 quân (bị chặn hay không đều được)
                if (count == 4 && openEnd1 && openEnd2) return true; // Thắng với 4 quân nếu cả 2 đầu đều mở
            }
            return false;
        }

        public boolean isBoardFull() {
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    if (board[i][j] == null) return false;
                }
            }
            return true;
        }

        public String[][] getSquares() {
            return board;
        }

        public int[][] getSizeBoard() {
            return sizeBoard;
        }

        public String getWinner() {
            return winner.isEmpty() ? "N/A" : winner;
        }

        public void setWinner(String winner) {
            this.winner = winner;
        }

        public String getCurrentPlayer() {
            return currentPlayer;
        }

        public int getMapSize() {
            return size;
        }
    }
}
