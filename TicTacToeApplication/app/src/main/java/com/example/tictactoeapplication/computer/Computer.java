package com.example.tictactoeapplication.computer;


public interface Computer {
    AiMove findBestMove(BoardSnapshot snapshot);
}