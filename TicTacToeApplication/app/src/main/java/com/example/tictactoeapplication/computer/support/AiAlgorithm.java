package com.example.tictactoeapplication.computer.support;

import com.example.tictactoeapplication.computer.AiMove;
import com.example.tictactoeapplication.computer.BoardSnapshot;

/**
 * Interface chung cho tất cả các thuật toán tìm kiếm nước đi của AI.
 * Giúp tách biệt logic thuật toán khỏi các lớp Computer (Easy, Medium, Hard).
 */
public interface AiAlgorithm {
    AiMove findBestMove(BoardSnapshot snapshot);
}