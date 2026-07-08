package com.example.tictactoeapplication.data.account;

/**
 * Lớp ComputerProfile đại diện cho hồ sơ của máy tính trong trò chơi.
 * Kế thừa từ lớp Profile với các giá trị mặc định.
 */
public class ComputerProfile extends Profile {

    public ComputerProfile() {
        super("__^^__", "__^_^__", 0, 0, 0, 0, 0);
    }
}