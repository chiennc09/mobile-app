package com.example.tictactoeapplication.computer;

import com.example.tictactoeapplication.computer.support.AiAlgorithm;
import com.example.tictactoeapplication.computer.support.GomokuMinimax;
import com.example.tictactoeapplication.computer.support.Minimax;

public class EasyComputer implements Computer {
    @Override
    public AiMove findBestMove(BoardSnapshot snapshot) {
        AiAlgorithm algorithm;
        if (snapshot.board.length > 3) {
            algorithm = new GomokuMinimax(1);
        } else {
            algorithm = new Minimax(1);
        }
        return algorithm.findBestMove(snapshot);
    }
}