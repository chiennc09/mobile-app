package com.example.tictactoeapplication.computer.support;

import com.example.tictactoeapplication.computer.AiMove;
import com.example.tictactoeapplication.computer.BoardSnapshot;
import java.util.ArrayList;
import java.util.List;

public class GomokuMinimax implements AiAlgorithm {

    private final int maxDepth;
    private String aiPlayer;
    private String humanPlayer;

    private static final int WIN_SCORE = 100000000;
    private static final int OPEN_FOUR = 1000000;   // Chuỗi 4 mở 2 đầu: _XXXX_
    private static final int BLOCKED_FOUR = 100000; // Chuỗi 4 bị chặn 1 đầu: OXXXX_
    private static final int OPEN_THREE = 10000;    // Chuỗi 3 mở 2 đầu: _XXX_
    private static final int BLOCKED_THREE = 1000;  // Chuỗi 3 bị chặn 1 đầu
    private static final int OPEN_TWO = 100;        // Chuỗi 2 mở 2 đầu
    private static final int BLOCKED_TWO = 10;      // Chuỗi 2 bị chặn 1 đầu

    private long startTime;
    private static final long TIME_LIMIT_MS = 5000;

    public GomokuMinimax(int depth) {
        this.maxDepth = depth;
    }

    @Override
    public AiMove findBestMove(BoardSnapshot snapshot) {
        this.startTime = System.currentTimeMillis();
        this.aiPlayer = snapshot.currentPlayer;
        this.humanPlayer = aiPlayer.equals("X") ? "O" : "X";
        List<AiMove> possibleMoves = generateMoves(snapshot);
        if (possibleMoves.isEmpty()) return null;

        //  Tìm nước đi giúp AI thắng ngay lập tức
        for (AiMove move : possibleMoves) {
            BoardSnapshot nextState = applyMove(snapshot, move);
            if (checkWin(nextState) == WIN_SCORE) {
                return move;
            }
        }

        // Phải kiểm tra tất cả các nước đi có thể của đối thủ
        BoardSnapshot opponentSnapshot = new BoardSnapshot(snapshot.board, snapshot.sizeBoard, humanPlayer, snapshot.mode, snapshot.pocketX, snapshot.pocketO);
        List<AiMove> opponentPossibleMoves = generateMoves(opponentSnapshot);

        for (AiMove opponentMove : opponentPossibleMoves) {
            BoardSnapshot opponentNextState = applyMove(opponentSnapshot, opponentMove);
            if (checkWin(opponentNextState) == -WIN_SCORE) {
                for(AiMove myMove : possibleMoves){
                    if(myMove.row == opponentMove.row && myMove.col == opponentMove.col){
                        return myMove;
                    }
                }
            }
        }

        // Nếu không có nước đi thắng/thua ngay lập tức, tiếp tục với Minimax
        AiMove bestMove = possibleMoves.get(0);
        int bestValue = Integer.MIN_VALUE;

        for (AiMove move : possibleMoves) {
            if (System.currentTimeMillis() - startTime > TIME_LIMIT_MS) {
                break; // Hết giờ
            }

            BoardSnapshot newSnapshot = applyMove(snapshot, move);
            int moveValue = minimax(newSnapshot, 0, Integer.MIN_VALUE, Integer.MAX_VALUE, false);

            if (moveValue > bestValue) {
                bestValue = moveValue;
                bestMove = move;
            }
        }
        return bestMove;
    }

    private int minimax(BoardSnapshot snapshot, int depth, int alpha, int beta, boolean isMaximizing) {
        if (System.currentTimeMillis() - startTime > TIME_LIMIT_MS) {
            return 0; // Trả về điểm trung bình nếu hết giờ
        }

        int winStatus = checkWin(snapshot);
        if (winStatus != 0) return winStatus;

        if (depth == maxDepth) {
            return evaluateBoard(snapshot);
        }

        List<AiMove> moves = generateMoves(snapshot);
        if (moves.isEmpty()) return 0;

        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (AiMove move : moves) {
                BoardSnapshot newSnapshot = applyMove(snapshot, move);
                best = Math.max(best, minimax(newSnapshot, depth + 1, alpha, beta, false));
                alpha = Math.max(alpha, best);
                if (beta <= alpha) break;
            }
            return best;
        } else { // Minimizing
            int best = Integer.MAX_VALUE;
            for (AiMove move : moves) {
                BoardSnapshot newSnapshot = applyMove(snapshot, move);
                best = Math.min(best, minimax(newSnapshot, depth + 1, alpha, beta, true));
                beta = Math.min(beta, best);
                if (beta <= alpha) break;
            }
            return best;
        }
    }


    private List<AiMove> generateMoves(BoardSnapshot snapshot) {
        List<AiMove> moves = new ArrayList<>();
        int size = snapshot.board.length;
        boolean[][] hasNeighbor = new boolean[size][size];
        int radius = 1;

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (snapshot.board[r][c] == null) {
                    if (isNeighbor(snapshot, r, c, radius)) {
                        hasNeighbor[r][c] = true;
                    }
                }
            }
        }

        boolean hasAnyMove = false;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (snapshot.board[r][c] != null) hasAnyMove = true;
                if (snapshot.board[r][c] == null && hasNeighbor[r][c]) {
                    moves.add(new AiMove(r, c, 0));
                }
            }
        }

        if (!hasAnyMove) {
            moves.add(new AiMove(size / 2, size / 2, 0));
        }
        return moves;
    }

    private boolean isNeighbor(BoardSnapshot snapshot, int r, int c, int radius) {
        int size = snapshot.board.length;
        for (int i = -radius; i <= radius; i++) {
            for (int j = -radius; j <= radius; j++) {
                if (i == 0 && j == 0) continue;
                int nr = r + i;
                int nc = c + j;
                if (nr >= 0 && nr < size && nc >= 0 && nc < size && snapshot.board[nr][nc] != null) {
                    return true;
                }
            }
        }
        return false;
    }

    private int evaluateBoard(BoardSnapshot snapshot) {
        int totalScore = 0;
        int size = snapshot.board.length;

        // Duyệt qua từng ô để tìm các chuỗi bắt đầu từ ô đó
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (snapshot.board[r][c] != null) continue;
                totalScore += evaluateDirection(snapshot, r, c, 0, 1);  // Ngang
                totalScore += evaluateDirection(snapshot, r, c, 1, 0);  // Dọc
                totalScore += evaluateDirection(snapshot, r, c, 1, 1);  // Chéo chính
                totalScore += evaluateDirection(snapshot, r, c, 1, -1); // Chéo phụ
            }
        }
        return totalScore;
    }

    /**
     * Đánh giá một đường theo một hướng cụ thể, bắt đầu từ (r, c).
     * Hàm này sẽ nhìn vào một cửa sổ 6 ô để xác định các mẫu như _XXXX_ (4 mở 2 đầu).
     */
    private int evaluateDirection(BoardSnapshot snapshot, int r, int c, int dRow, int dCol) {
        int humanCount = 0;
        int aiCount = 0;
        int openEnds = 0;
        String playerInLine = null;

        for (int i = 0; i < 5; i++) {
            int curR = r + i * dRow;
            int curC = c + i * dCol;

            if (!isValid(curR, curC, snapshot.board.length)) return 0; // Ra ngoài bàn cờ

            String cell = snapshot.board[curR][curC];
            if (cell != null) {
                if (cell.equals(aiPlayer)) {
                    if (humanCount > 0) return 0;
                    aiCount++;
                    playerInLine = aiPlayer;
                } else {
                    if (aiCount > 0) return 0;
                    humanCount++;
                    playerInLine = humanPlayer;
                }
            }
        }

        if (aiCount == 0 && humanCount == 0) return 0; // Chuỗi toàn ô trống

        // Kiểm tra 2 đầu để xác định chuỗi mở hay bị chặn
        int prevR = r - dRow;
        int prevC = c - dCol;
        if (isValid(prevR, prevC, snapshot.board.length) && snapshot.board[prevR][prevC] == null) {
            openEnds++;
        }

        // Đầu sau (vị trí 5)
        int nextR = r + 5 * dRow;
        int nextC = c + 5 * dCol;
        if (isValid(nextR, nextC, snapshot.board.length) && snapshot.board[nextR][nextC] == null) {
            openEnds++;
        }

        if (playerInLine != null) {
            if (playerInLine.equals(aiPlayer) && aiCount == 4 && openEnds == 2) {
                return WIN_SCORE / 10; // Điểm rất cao, gần bằng thắng
            }
            if (playerInLine.equals(humanPlayer) && humanCount == 4 && openEnds == 2) {
                return -WIN_SCORE / 10;
            }
        }


        if (aiCount > 0) {
            return getScore(aiCount, openEnds);
        } else if (humanCount > 0) {
            return -getScore(humanCount, openEnds);
        }

        return 0;
    }


    private int evaluateLine(BoardSnapshot snapshot, int r, int c, int dRow, int dCol) {
        int aiCount = 0;
        int humanCount = 0;

        for (int i = 0; i < 5; i++) {
            String cell = snapshot.board[r + i * dRow][c + i * dCol];
            if (cell != null) {
                if (cell.equals(aiPlayer)) aiCount++;
                else humanCount++;
            }
        }

        if (aiCount > 0 && humanCount > 0) return 0; // Chuỗi vô dụng

        int score = 0;
        if (aiCount > 0) {
            score = getScore(aiCount, countOpenEnds(snapshot, r, c, dRow, dCol, aiPlayer));
        } else if (humanCount > 0) {
            score = -getScore(humanCount, countOpenEnds(snapshot, r, c, dRow, dCol, humanPlayer));
        }
        return score;
    }

    private int getScore(int count, int openEnds) {
        if (count >= 5) return WIN_SCORE;
        if (openEnds == 0 && count < 4) return 0;

        switch (count) {
            case 4:
                return openEnds == 2 ? OPEN_FOUR : BLOCKED_FOUR;
            case 3:
                return openEnds == 2 ? OPEN_THREE : BLOCKED_THREE;
            case 2:
                return openEnds == 2 ? OPEN_TWO : BLOCKED_TWO;
            default:
                return 0;
        }
    }

    private boolean isValid(int r, int c, int size) {
        return r >= 0 && r < size && c >= 0 && c < size;
    }

    private int countOpenEnds(BoardSnapshot snapshot, int r, int c, int dRow, int dCol, String player) {
        int openEnds = 0;
        int size = snapshot.board.length;

        // Kiểm tra đầu trước
        int prevR = r - dRow;
        int prevC = c - dCol;
        if (prevR >= 0 && prevR < size && prevC >= 0 && prevC < size && snapshot.board[prevR][prevC] == null) {
            openEnds++;
        }

        // Kiểm tra đầu sau
        int nextR = r + 5 * dRow;
        int nextC = c + 5 * dCol;
        if (nextR >= 0 && nextR < size && nextC >= 0 && nextC < size && snapshot.board[nextR][nextC] == null) {
            openEnds++;
        }
        return openEnds;
    }

    private int checkWin(BoardSnapshot snapshot) {
        int size = snapshot.board.length;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                String player = snapshot.board[r][c];
                if (player == null) continue;

                // Kiểm tra 4 hướng từ ô (r, c)
                int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
                for (int[] dir : directions) {
                    int count = 1;
                    boolean openEnd1 = false;
                    boolean openEnd2 = false;

                    // Đếm về phía trước
                    for (int i = 1; i < 5; i++) {
                        int nextR = r + i * dir[0];
                        int nextC = c + i * dir[1];
                        if (isValid(nextR, nextC, size) && player.equals(snapshot.board[nextR][nextC])) {
                            count++;
                        } else {
                            // Kiểm tra xem đầu này có mở không
                            if (isValid(nextR, nextC, size) && snapshot.board[nextR][nextC] == null) {
                                openEnd1 = true;
                            }
                            break;
                        }
                    }

                    // Đếm về phía sau
                    for (int i = 1; i < 5; i++) {
                        int prevR = r - i * dir[0];
                        int prevC = c - i * dir[1];
                        if (isValid(prevR, prevC, size) && player.equals(snapshot.board[prevR][prevC])) {
                            count++;
                        } else {
                            // Kiểm tra xem đầu này có mở không
                            if (isValid(prevR, prevC, size) && snapshot.board[prevR][prevC] == null) {
                                openEnd2 = true;
                            }
                            break;
                        }
                    }

                    boolean isWin = false;
                    // Áp dụng luật thắng
                    if (count >= 5) {
                        isWin = true; // Thắng với 5 quân
                    }
                    if (count == 4 && openEnd1 && openEnd2) {
                        isWin = true; // Thắng với 4 quân nếu cả 2 đầu đều mở
                    }

                    if (isWin) {
                        return player.equals(aiPlayer) ? WIN_SCORE : -WIN_SCORE;
                    }
                }
            }
        }
        return 0; // Không ai thắng
    }

    private boolean isWinningMove(BoardSnapshot snapshot, AiMove move) {
        return false;
    }

    private BoardSnapshot applyMove(BoardSnapshot snapshot, AiMove move) {
        BoardSnapshot newSnapshot = new BoardSnapshot(snapshot.board, snapshot.sizeBoard, snapshot.currentPlayer, snapshot.mode, snapshot.pocketX, snapshot.pocketO);
        newSnapshot.board[move.row][move.col] = newSnapshot.currentPlayer;
        newSnapshot.sizeBoard[move.row][move.col] = move.size;
        newSnapshot.currentPlayer = newSnapshot.currentPlayer.equals("X") ? "O" : "X";
        return newSnapshot;
    }
}