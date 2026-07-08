package com.example.tictactoeapplication.computer.support;

import com.example.tictactoeapplication.computer.AiMove;
import com.example.tictactoeapplication.computer.BoardSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Minimax + Alpha-Beta cho 3x3:
 * - BASIC: đặt quân bình thường.
 * - GOBBLET: đặt quân từ "pocket" với kích thước (0 nhỏ, 2 lớn). Chỉ cho phép đặt
 *   nếu ô trống hoặc đè lên quân đối thủ có size nhỏ hơn.
 */
public class Minimax implements AiAlgorithm {

    private final int maxDepth;

    public Minimax(int depth) {
        this.maxDepth = Math.max(1, depth);
    }

    public AiMove findBestMove(BoardSnapshot snapshot) {
        // Người gọi truyền snapshot.currentPlayer là người sắp đi.
        String me = snapshot.currentPlayer;
        int bestScore = Integer.MIN_VALUE;
        AiMove bestMove = new AiMove(-1, -1, 0);

        // Sinh toàn bộ nước đi hợp lệ cho người hiện tại
        List<AiMove> moves = generateMoves(snapshot, me);
        if (moves.isEmpty()) {
            // Không có nước, trả về “bỏ qua” (game gần như kết thúc)
            return bestMove;
        }

        // Move ordering (ưu tiên trung tâm, rồi góc, rồi cạnh)
        sortMovesHeuristically(moves);

        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        for (AiMove mv : moves) {
            BoardSnapshot next = apply(snapshot, mv, me);
            int score = minimax(next, false, me, alpha, beta, 1);
            if (score > bestScore) {
                bestScore = score;
                bestMove = mv;
            }
            alpha = Math.max(alpha, bestScore);
            if (alpha >= beta) break; // cắt tỉa
        }

        return bestMove;
    }

    private int minimax(BoardSnapshot s, boolean isMax, String me, int alpha, int beta, int depth) {
        String winner = evaluateTerminal(s);
        if (winner != null) {
            if ("DRAW".equals(winner)) return 0;               // hoà
            return winner.equals(me) ? (1000 - depth) : (depth - 1000); // thắng/ thua có ưu tiên kết thúc sớm
        }
        if (depth >= maxDepth) {
            return heuristic(s, me);
        }

        String player = isMax ? me : other(me);
        List<AiMove> moves = generateMoves(s, player);
        if (moves.isEmpty()) {
            // không còn nước: coi như hoà (vì 3x3)
            return 0;
        }

        sortMovesHeuristically(moves);

        if (isMax) {
            int best = Integer.MIN_VALUE;
            for (AiMove mv : moves) {
                BoardSnapshot next = apply(s, mv, player);
                int val = minimax(next, false, me, alpha, beta, depth + 1);
                best = Math.max(best, val);
                alpha = Math.max(alpha, best);
                if (alpha >= beta) break;
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (AiMove mv : moves) {
                BoardSnapshot next = apply(s, mv, player);
                int val = minimax(next, true, me, alpha, beta, depth + 1);
                best = Math.min(best, val);
                beta = Math.min(beta, best);
                if (alpha >= beta) break;
            }
            return best;
        }
    }

    /* ===================== GENERATE + APPLY ===================== */

    private List<AiMove> generateMoves(BoardSnapshot s, String player) {
        List<AiMove> moves = new ArrayList<>();
        String mode = String.valueOf(s.mode); // "BASIC" hoặc "GOBBLET"

        if ("BASIC".equalsIgnoreCase(mode)) {
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (s.board[r][c] == null) {
                        // size = 0 cho BASIC (không dùng)
                        moves.add(new AiMove(r, c, 0));
                    }
                }
            }
            return moves;
        }

        // GOBBLET:
        int[] pocket = isX(player) ? s.pocketX : s.pocketO;
        if (pocket == null) return moves; // an toàn

        for (int size = 0; size < 3; size++) {
            if (pocket[size] <= 0) continue;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (s.board[r][c] == null) {
                        moves.add(new AiMove(r, c, size));
                    } else if (!s.board[r][c].equals(player)
                            && s.sizeBoard[r][c] < size) {
                        // cho phép đè lên QUÂN ĐỐI THỦ có size nhỏ hơn
                        moves.add(new AiMove(r, c, size));
                    }
                }
            }
        }
        return moves;
    }

    private BoardSnapshot apply(BoardSnapshot s, AiMove mv, String player) {
        BoardSnapshot t = new BoardSnapshot(
                s.board, s.sizeBoard, player, s.mode, s.pocketX, s.pocketO
        );

        // Đặt nước đi
        if ("BASIC".equalsIgnoreCase(String.valueOf(t.mode))) {
            t.board[mv.row][mv.col] = player;
            t.sizeBoard[mv.row][mv.col] = 0;
        } else {
            // GOBBLET: dùng từ pocket
            int[] pocket = isX(player) ? t.pocketX : t.pocketO;
            if (pocket[mv.size] <= 0) {
                // không hợp lệ – nhưng generateMoves đã lọc, nên bình thường không vào đây
                return t;
            }
            // Nếu ô có quân đối thủ nhỏ hơn → đè
            t.board[mv.row][mv.col] = player;
            t.sizeBoard[mv.row][mv.col] = mv.size;
            pocket[mv.size] -= 1;
        }

        // đổi lượt
        t.currentPlayer = other(player);
        return t;
    }

    /* ===================== TERMINAL / HEURISTIC ===================== */

    /**
     * Trả về:
     *  - "X" hoặc "O" nếu có người thắng.
     *  - "DRAW" nếu hoà (bàn full trong BASIC / không còn nước hợp lệ cho cả 2 bên trong GOBBLET).
     *  - null nếu game chưa kết thúc.
     */
    private String evaluateTerminal(BoardSnapshot s) {
        String w = winnerOnTop(s.board);
        if (w != null) return w;

        // BASIC: nếu không còn ô trống → hoà
        if ("BASIC".equalsIgnoreCase(String.valueOf(s.mode))) {
            boolean hasEmpty = false;
            for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) {
                if (s.board[r][c] == null) { hasEmpty = true; break; }
            }
            return hasEmpty ? null : "DRAW";
        }

        // GOBBLET: nếu cả X và O đều hết nước → hoà
        if (generateMoves(s, "X").isEmpty() && generateMoves(s, "O").isEmpty()) {
            return "DRAW";
        }
        return null;
    }

    /**
     * Heuristic đơn giản, an toàn và nhanh cho 3x3:
     * +10 mỗi line mình có 2 và ô còn lại trống; +3 cho line có 1 quân của mình và 2 trống.
     * -10/-3 tương tự cho đối thủ. Cho Gobblet, giá trị size sẽ bias nhẹ (quân lớn có ưu thế).
     */
    private int heuristic(BoardSnapshot s, String me) {
        String[][] b = s.board;
        int[][] sz = s.sizeBoard;

        int score = 0;
        // 8 dòng kiểm tra: 3 hàng, 3 cột, 2 chéo
        String[][] linesIdx = {
                { "0,0","0,1","0,2" },
                { "1,0","1,1","1,2" },
                { "2,0","2,1","2,2" },
                { "0,0","1,0","2,0" },
                { "0,1","1,1","2,1" },
                { "0,2","1,2","2,2" },
                { "0,0","1,1","2,2" },
                { "0,2","1,1","2,0" }
        };

        for (String[] line : linesIdx) {
            int meCnt = 0, oppCnt = 0, emptyCnt = 0;
            int meSizeSum = 0, oppSizeSum = 0;

            for (String id : line) {
                String[] rc = id.split(",");
                int r = Integer.parseInt(rc[0]);
                int c = Integer.parseInt(rc[1]);
                String cell = b[r][c];
                if (cell == null) {
                    emptyCnt++;
                } else if (cell.equals(me)) {
                    meCnt++;
                    meSizeSum += sz[r][c];
                } else {
                    oppCnt++;
                    oppSizeSum += sz[r][c];
                }
            }

            if (meCnt > 0 && oppCnt == 0) {
                if (meCnt == 2 && emptyCnt == 1) score += 10 + meSizeSum;
                else if (meCnt == 1 && emptyCnt == 2) score += 3 + meSizeSum;
            } else if (oppCnt > 0 && meCnt == 0) {
                if (oppCnt == 2 && emptyCnt == 1) score -= (10 + oppSizeSum);
                else if (oppCnt == 1 && emptyCnt == 2) score -= (3 + oppSizeSum);
            }
        }

        // Ưu tiên trung tâm nhẹ
        if (b[1][1] != null) {
            if (b[1][1].equals(me)) score += 2 + s.sizeBoard[1][1];
            else score -= 2 + s.sizeBoard[1][1];
        }

        return score;
    }

    /* ===================== HELPERS ===================== */

    private void sortMovesHeuristically(List<AiMove> moves) {
        // Ưu tiên (1) trung tâm (2) góc (3) cạnh; với Gobblet ưu tiên size lớn hơn
        Comparator<AiMove> cmp = (a, b) -> {
            int pa = posPriority(a.row, a.col);
            int pb = posPriority(b.row, b.col);
            if (pa != pb) return Integer.compare(pa, pb);
            return Integer.compare(b.size, a.size); // size lớn trước
        };
        Collections.sort(moves, cmp);
    }

    private int posPriority(int r, int c) {
        // 0: center, 1: corner, 2: edge
        if (r == 1 && c == 1) return 0;
        if ((r == 0 || r == 2) && (c == 0 || c == 2)) return 1;
        return 2;
    }

    private boolean isX(String p) { return "X".equals(p); }
    private String other(String p) { return "X".equals(p) ? "O" : "X"; }

    private String winnerOnTop(String[][] board) {
        // Hàng
        for (int r = 0; r < 3; r++) {
            if (board[r][0] != null && board[r][0].equals(board[r][1]) && board[r][0].equals(board[r][2]))
                return board[r][0];
        }
        // Cột
        for (int c = 0; c < 3; c++) {
            if (board[0][c] != null && board[0][c].equals(board[1][c]) && board[0][c].equals(board[2][c]))
                return board[0][c];
        }
        // Chéo
        if (board[0][0] != null && board[0][0].equals(board[1][1]) && board[0][0].equals(board[2][2]))
            return board[0][0];
        if (board[0][2] != null && board[0][2].equals(board[1][1]) && board[0][2].equals(board[2][0]))
            return board[0][2];
        return null;
    }
}
