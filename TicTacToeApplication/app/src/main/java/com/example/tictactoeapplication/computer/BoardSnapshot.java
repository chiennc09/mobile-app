package com.example.tictactoeapplication.computer;

public class BoardSnapshot {
    public enum Mode { BASIC, GOBBLET }

    public final String[][] board;
    public final int[][] sizeBoard;
    public String currentPlayer;
    public final Mode mode;
    public final int[] pocketX; // [small, medium, large]
    public final int[] pocketO; // [small, medium, large]

    public BoardSnapshot(String[][] board, int[][] sizeBoard, String currentPlayer,
                         Mode mode, int[] pocketX, int[] pocketO) {
        //  tạo bản sao (deep copy) để thuật toán không làm ảnh hưởng đến game thật
        this.board = new String[board.length][];
        for (int i = 0; i < board.length; i++) {
            this.board[i] = board[i].clone();
        }

        this.sizeBoard = new int[sizeBoard.length][];
        for (int i = 0; i < sizeBoard.length; i++) {
            this.sizeBoard[i] = sizeBoard[i].clone();
        }

        this.currentPlayer = currentPlayer;
        this.mode = mode;
        this.pocketX = (pocketX != null) ? pocketX.clone() : null;
        this.pocketO = (pocketO != null) ? pocketO.clone() : null;
    }
}
