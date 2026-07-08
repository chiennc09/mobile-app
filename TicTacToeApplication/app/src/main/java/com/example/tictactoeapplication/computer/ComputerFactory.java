package com.example.tictactoeapplication.computer;

public class ComputerFactory {
    public static Computer create(int level) {
        return switch (level) {
            case 0 -> new EasyComputer();
            case 1 -> new MediumComputer();
            case 2 -> new HardComputer();
            default -> throw new IllegalStateException("Unexpected value: " + level);
        };
    }
}

