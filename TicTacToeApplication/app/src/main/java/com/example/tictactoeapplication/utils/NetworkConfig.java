package com.example.tictactoeapplication.utils;

public class NetworkConfig {
    // API Configuration
//    public static final String BASE_URL = "http://10.0.2.2:8080/api"; // Use 10.0.2.2 for Android emulator
    public static final String BASE_URL = "https://xo-backend-lz02.onrender.com/api";
    // public static final String BASE_URL = "http://192.168.1.x:8080/api"; // Replace with your actual IP for physical device
    
    public static final String AUTH_BASE_URL = BASE_URL + "/auth";
    public static final String LOGIN_ENDPOINT = AUTH_BASE_URL + "/login";
    public static final String REGISTER_ENDPOINT = AUTH_BASE_URL + "/register";
    
    // Timeout configurations
    public static final int CONNECTION_TIMEOUT = 10000; // 10 seconds
    public static final int READ_TIMEOUT = 15000; // 15 seconds
    
    // Request headers
    public static final String CONTENT_TYPE_JSON = "application/json";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
}