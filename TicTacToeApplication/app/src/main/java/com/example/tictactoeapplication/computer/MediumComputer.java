package com.example.tictactoeapplication.computer;

import com.example.tictactoeapplication.computer.support.AiAlgorithm;
import com.example.tictactoeapplication.computer.support.GomokuMinimax;
import com.example.tictactoeapplication.computer.support.Minimax;
import java.util.Random;

public class MediumComputer implements Computer {
    private final Random rnd = new Random();
    @Override
    public AiMove findBestMove(BoardSnapshot snapshot) {
        AiAlgorithm algorithm;
        if (snapshot.board.length > 3) {
            algorithm = new GomokuMinimax(2);
        } else {
            int depth = rnd.nextBoolean() ? 2 : 3;
            algorithm = new Minimax(depth);
        }
        return algorithm.findBestMove(snapshot);
    }
}