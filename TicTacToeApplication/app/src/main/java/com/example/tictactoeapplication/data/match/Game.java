package com.example.tictactoeapplication.data.match;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private final String playerA;
    private final String playerB;
    private final List<Move> moves;
    private final Move[][] squares;
    private boolean isGameOver;
    private String winner;
    private final int mapSize;

    public Game(String playerA, String playerB, int mapSize) {
        this.playerA = playerA;
        this.playerB = playerB;
        this.mapSize = mapSize;
        this.moves = new ArrayList<>();
        this.isGameOver = false;
        this.squares = new Move[mapSize][mapSize];
        for (int i = 0; i < mapSize; i++) {
            for (int j = 0; j < mapSize; j++) {
                squares[i][j] = null;
            }
        }
    }

    public void endGame(String winner) {
        if (!this.isGameOver) {
            this.isGameOver = true;
            this.winner = winner;
        }
    }

    public String getCurrentPlayer() {
        return (this.moves.size() % 2 == 0) ? playerA : playerB;
    }

    public boolean move(Move m) {
        if (!correctMove(m)) return false;
        moves.add(m);
        squares[m.getRow()][m.getCol()] = m;
        return true;
    }

    private boolean correctMove(Move move) {
        // Chỉ cho đi khi đúng người và ô trống
        if (!move.getUsername().equals(getCurrentPlayer())) return false;
        int row = move.getRow(), col = move.getCol();
        return squares[row][col] == null;
    }

    public String getWinner() {
        String winner;
        if (mapSize == 3) {
            winner = checkRow();
            if (winner == null) winner = checkCol();
            if (winner == null) winner = checkCross();
            if (winner != null) return winner;
        } else {
            winner = checkFiveInRow();
            if (winner != null) return winner;
        }

        boolean isFull = true;
        for (int i = 0; i < mapSize; i++) {
            for (int j = 0; j < mapSize; j++) {
                if (squares[i][j] == null) {
                    isFull = false;
                    break;
                }
            }
        }
        if (isFull) return "N/A"; // hòa

        return null;
    }

    // Kiểm tra 5 quân liên tiếp cùng tên theo hàng, cột, chéo
    private String checkFiveInRow() {
        int need = 5;
        // Kiểm tra hàng
        for (int i = 0; i < mapSize; i++) {
            for (int j = 0; j <= mapSize - need; j++) {
                String token = getToken(i, j);
                if (token == null) continue;
                boolean allSame = true;
                for (int k = 1; k < need; k++) {
                    if (!token.equals(getToken(i, j + k))) {
                        allSame = false;
                        break;
                    }
                }
                if (allSame) return token;
            }
        }
        // Kiểm tra cột
        for (int j = 0; j < mapSize; j++) {
            for (int i = 0; i <= mapSize - need; i++) {
                String token = getToken(i, j);
                if (token == null) continue;
                boolean allSame = true;
                for (int k = 1; k < need; k++) {
                    if (!token.equals(getToken(i + k, j))) {
                        allSame = false;
                        break;
                    }
                }
                if (allSame) return token;
            }
        }
        // Kiểm tra chéo chính
        for (int i = 0; i <= mapSize - need; i++) {
            for (int j = 0; j <= mapSize - need; j++) {
                String token = getToken(i, j);
                if (token == null) continue;
                boolean allSame = true;
                for (int k = 1; k < need; k++) {
                    if (!token.equals(getToken(i + k, j + k))) {
                        allSame = false;
                        break;
                    }
                }
                if (allSame) return token;
            }
        }
        // Kiểm tra chéo phụ
        for (int i = 0; i <= mapSize - need; i++) {
            for (int j = need - 1; j < mapSize; j++) {
                String token = getToken(i, j);
                if (token == null) continue;
                boolean allSame = true;
                for (int k = 1; k < need; k++) {
                    if (!token.equals(getToken(i + k, j - k))) {
                        allSame = false;
                        break;
                    }
                }
                if (allSame) return token;
            }
        }
        return null;
    }

    private String getToken(int i, int j) {
        return squares[i][j] != null ? squares[i][j].getUsername() : null;
    }

    private String checkRow() {
        for (int i = 0; i < mapSize; i++) {
            String token = squares[i][0] != null ? squares[i][0].getUsername() : null;
            if (token == null) continue;
            boolean allSame = true;
            for (int j = 1; j < mapSize; j++) {
                if (squares[i][j] == null || !squares[i][j].getUsername().equals(token)) {
                    allSame = false;
                    break;
                }
            }
            if (allSame) return token;
        }
        return null;
    }

    private String checkCol() {
        for (int j = 0; j < mapSize; j++) {
            String token = squares[0][j] != null ? squares[0][j].getUsername() : null;
            if (token == null) continue;
            boolean allSame = true;
            for (int i = 1; i < mapSize; i++) {
                if (squares[i][j] == null || !squares[i][j].getUsername().equals(token)) {
                    allSame = false;
                    break;
                }
            }
            if (allSame) return token;
        }
        return null;
    }

    private String checkCross() {
        // đường chéo chính
        String token = squares[0][0] != null ? squares[0][0].getUsername() : null;
        if (token != null) {
            boolean allSame = true;
            for (int i = 1; i < mapSize; i++) {
                if (squares[i][i] == null || !squares[i][i].getUsername().equals(token)) {
                    allSame = false;
                    break;
                }
            }
            if (allSame) return token;
        }

        // đường chéo phụ
        token = squares[0][mapSize - 1] != null ? squares[0][mapSize - 1].getUsername() : null;
        if (token != null) {
            boolean allSame = true;
            for (int i = 1; i < mapSize; i++) {
                if (squares[i][mapSize - 1 - i] == null || !squares[i][mapSize - 1 - i].getUsername().equals(token)) {
                    allSame = false;
                    break;
                }
            }
            if (allSame) return token;
        }

        return null;
    }

    public Move[][] getSquares() { return squares; }
    public boolean isGameOver() { return isGameOver; }
    public String getWinnerName() { return winner; }

    // Thêm vào cuối class Game:
    public String getPlayerA() { return playerA; }
    public String getPlayerB() { return playerB; }
    public int getStep() { return moves.size(); }
    public java.util.List<Move> getMoves() { return moves; }

/** Trả về người hiện tại dựa vào moves.size() (đã có ở bạn, giữ nguyên) */
// public String getCurrentPlayer() { ... }

    /** Tiện ích xác định thắng ngay sau khi đặt tại (row,col) nếu bạn muốn dùng */
    public boolean checkWinner(int row, int col) {
        return getWinner() != null;
    }


}
