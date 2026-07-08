package com.example.tictactoeapplication.computer;

import com.example.tictactoeapplication.computer.support.AiAlgorithm;
import com.example.tictactoeapplication.computer.support.GomokuMinimax;
import com.example.tictactoeapplication.computer.support.Minimax;

public class HardComputer implements Computer {
    @Override
    public AiMove findBestMove(BoardSnapshot snapshot) {
        AiAlgorithm algorithm;
        if (snapshot.board.length > 3) {
            algorithm = new GomokuMinimax(3);
        } else {
            // Chế độ 3x3 (Basic hoặc Gobblet)
            int depth = (snapshot.mode == BoardSnapshot.Mode.BASIC) ? 9 : 4;
            algorithm = new Minimax(depth);
        }
        return algorithm.findBestMove(snapshot);
    }
}